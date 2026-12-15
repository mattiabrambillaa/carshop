--SCHEMA

DROP TABLE IF EXISTS storia_veicolo CASCADE;
DROP TABLE IF EXISTS veicoli CASCADE;
DROP TABLE IF EXISTS proprietari CASCADE;
DROP TYPE IF EXISTS stato_lavorazione CASCADE;

CREATE TYPE stato_lavorazione AS ENUM (
    'ARRIVATO',
    'ACCETTATO',
    'RIFIUTATO',
    'IN_LAVORAZIONE',
    'PRONTO',
    'RITIRATO'
);

CREATE TABLE proprietari (
                             id BIGSERIAL PRIMARY KEY,
                             nome VARCHAR(100) NOT NULL,
                             cognome VARCHAR(100) NOT NULL,
                             codice_fiscale VARCHAR(16) NOT NULL UNIQUE,
                             telefono VARCHAR(25) NOT NULL,
                             email VARCHAR(150),
                             indirizzo VARCHAR(255),
                             creato_il TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE veicoli (
                         id BIGSERIAL PRIMARY KEY,
                         targa VARCHAR(15) NOT NULL,
                         proprietario_id BIGINT NOT NULL REFERENCES proprietari(id) ON DELETE RESTRICT,

                         marca VARCHAR(80) NOT NULL,
                         modello VARCHAR(80) NOT NULL,
                         anno_immatricolazione INTEGER CHECK (anno_immatricolazione >= 1900 AND anno_immatricolazione <= EXTRACT(YEAR FROM CURRENT_DATE) + 1),
                         numero_telaio VARCHAR(50),
                         alimentazione VARCHAR(40),
                         chilometraggio INTEGER CHECK (chilometraggio >= 0),
                         descrizione_problema TEXT,

                         stato_attuale stato_lavorazione NOT NULL DEFAULT 'ARRIVATO',
                         data_ingresso TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         data_inizio_lavorazione TIMESTAMP WITH TIME ZONE,
                         data_fine_lavorazione TIMESTAMP WITH TIME ZONE,
                         data_consegna TIMESTAMP WITH TIME ZONE,

                         CONSTRAINT chk_inizio_dopo_ingresso
                             CHECK (data_inizio_lavorazione IS NULL OR data_inizio_lavorazione >= data_ingresso),
                         CONSTRAINT chk_fine_dopo_inizio
                             CHECK (data_fine_lavorazione IS NULL OR (data_inizio_lavorazione IS NOT NULL AND data_fine_lavorazione >= data_inizio_lavorazione)),
                         CONSTRAINT chk_consegna_dopo_fine
                             CHECK (data_consegna IS NULL OR (data_fine_lavorazione IS NOT NULL AND data_consegna >= data_fine_lavorazione)),

                         CONSTRAINT chk_stato_date_coerenti CHECK (
                             (stato_attuale = 'ARRIVATO'       AND data_inizio_lavorazione IS NULL AND data_fine_lavorazione IS NULL AND data_consegna IS NULL) OR
                             (stato_attuale = 'ACCETTATO'      AND data_inizio_lavorazione IS NULL AND data_fine_lavorazione IS NULL AND data_consegna IS NULL) OR
                             (stato_attuale = 'RIFIUTATO'      AND data_inizio_lavorazione IS NULL AND data_fine_lavorazione IS NULL AND data_consegna IS NULL) OR
                             (stato_attuale = 'IN_LAVORAZIONE' AND data_inizio_lavorazione IS NOT NULL AND data_fine_lavorazione IS NULL AND data_consegna IS NULL) OR
                             (stato_attuale = 'PRONTO'         AND data_inizio_lavorazione IS NOT NULL AND data_fine_lavorazione IS NOT NULL AND data_consegna IS NULL) OR
                             (stato_attuale = 'RITIRATO'       AND data_inizio_lavorazione IS NOT NULL AND data_fine_lavorazione IS NOT NULL AND data_consegna IS NOT NULL)
                             )
);

CREATE UNIQUE INDEX idx_veicolo_attivo_unico
    ON veicoli (UPPER(targa))
    WHERE stato_attuale NOT IN ('RITIRATO', 'RIFIUTATO');

CREATE INDEX idx_veicoli_stato_attuale ON veicoli (stato_attuale);
CREATE INDEX idx_veicoli_data_ingresso ON veicoli (data_ingresso);

CREATE TABLE storia_veicolo (
                                id BIGSERIAL PRIMARY KEY,
                                veicolo_id BIGINT NOT NULL REFERENCES veicoli(id) ON DELETE CASCADE,
                                stato_precedente stato_lavorazione,
                                nuovo_stato stato_lavorazione NOT NULL,
                                data_cambio TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                note TEXT
);

CREATE INDEX idx_storia_veicolo_id ON storia_veicolo (veicolo_id, data_cambio ASC);
CREATE INDEX idx_storia_nuovo_stato_data ON storia_veicolo (nuovo_stato, data_cambio);

CREATE OR REPLACE FUNCTION fn_gestisci_ciclo_veicolo()
RETURNS TRIGGER AS $$
BEGIN
    NEW.targa := UPPER(TRIM(NEW.targa));

    IF TG_OP = 'INSERT' THEN
        IF NEW.stato_attuale <> 'ARRIVATO' THEN
            RAISE EXCEPTION 'Un nuovo veicolo deve essere registrato con stato iniziale ARRIVATO (ricevuto: %)', NEW.stato_attuale;
END IF;
        NEW.data_ingresso := COALESCE(NEW.data_ingresso, CURRENT_TIMESTAMP);
        NEW.data_inizio_lavorazione := NULL;
        NEW.data_fine_lavorazione := NULL;
        NEW.data_consegna := NULL;
RETURN NEW;
END IF;

    IF TG_OP = 'UPDATE' AND NEW.stato_attuale IS DISTINCT FROM OLD.stato_attuale THEN
        CASE OLD.stato_attuale
            WHEN 'ARRIVATO' THEN
                IF NEW.stato_attuale NOT IN ('ACCETTATO', 'RIFIUTATO') THEN
                    RAISE EXCEPTION 'Transizione non valida: da ARRIVATO si può passare solo ad ACCETTATO o RIFIUTATO';
END IF;

WHEN 'ACCETTATO' THEN
                IF NEW.stato_attuale <> 'IN_LAVORAZIONE' THEN
                    RAISE EXCEPTION 'Transizione non valida: da ACCETTATO si può passare solo a IN_LAVORAZIONE';
END IF;
                NEW.data_inizio_lavorazione := COALESCE(NEW.data_inizio_lavorazione, CURRENT_TIMESTAMP);

WHEN 'IN_LAVORAZIONE' THEN
                IF NEW.stato_attuale <> 'PRONTO' THEN
                    RAISE EXCEPTION 'Transizione non valida: da IN_LAVORAZIONE si può passare solo a PRONTO';
END IF;
                NEW.data_fine_lavorazione := COALESCE(NEW.data_fine_lavorazione, CURRENT_TIMESTAMP);

WHEN 'PRONTO' THEN
                IF NEW.stato_attuale <> 'RITIRATO' THEN
                    RAISE EXCEPTION 'Transizione non valida: da PRONTO si può passare solo a RITIRATO';
END IF;
                NEW.data_consegna := COALESCE(NEW.data_consegna, CURRENT_TIMESTAMP);

WHEN 'RIFIUTATO', 'RITIRATO' THEN
                RAISE EXCEPTION 'Transizione non valida: lo stato % è terminale e non può essere modificato', OLD.stato_attuale;
END CASE;
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_valida_veicolo
    BEFORE INSERT OR UPDATE ON veicoli
                         FOR EACH ROW
                         EXECUTE FUNCTION fn_gestisci_ciclo_veicolo();

CREATE OR REPLACE FUNCTION fn_registra_storia_veicolo()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO storia_veicolo (veicolo_id, stato_precedente, nuovo_stato, data_cambio, note)
        VALUES (NEW.id, NULL, NEW.stato_attuale, NEW.data_ingresso, 'Ingresso veicolo in officina');
    ELSIF TG_OP = 'UPDATE' AND NEW.stato_attuale IS DISTINCT FROM OLD.stato_attuale THEN
        INSERT INTO storia_veicolo (veicolo_id, stato_precedente, nuovo_stato, data_cambio, note)
        VALUES (
            NEW.id,
            OLD.stato_attuale,
            NEW.stato_attuale,
            COALESCE(
                CASE NEW.stato_attuale
                    WHEN 'IN_LAVORAZIONE' THEN NEW.data_inizio_lavorazione
                    WHEN 'PRONTO' THEN NEW.data_fine_lavorazione
                    WHEN 'RITIRATO' THEN NEW.data_consegna
                    ELSE CURRENT_TIMESTAMP
                END,
                CURRENT_TIMESTAMP
            ),
            'Cambio stato da ' || OLD.stato_attuale || ' a ' || NEW.stato_attuale
        );
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_log_storia_veicolo
    AFTER INSERT OR UPDATE ON veicoli
                        FOR EACH ROW
                        EXECUTE FUNCTION fn_registra_storia_veicolo();

CREATE OR REPLACE VIEW v_veicoli_in_officina AS
SELECT
    v.id AS veicolo_id,
    v.targa,
    p.id AS proprietario_id,
    p.nome AS proprietario_nome,
    p.cognome AS proprietario_cognome,
    p.codice_fiscale AS proprietario_cf,
    p.telefono AS proprietario_telefono,
    p.email AS proprietario_email,
    v.marca,
    v.modello,
    v.anno_immatricolazione,
    v.numero_telaio,
    v.alimentazione,
    v.chilometraggio,
    v.descrizione_problema,
    v.stato_attuale,
    v.data_ingresso,
    v.data_inizio_lavorazione,
    v.data_fine_lavorazione,
    v.data_consegna
FROM veicoli v
         JOIN proprietari p ON p.id = v.proprietario_id
WHERE v.stato_attuale IN ('ARRIVATO', 'ACCETTATO', 'IN_LAVORAZIONE', 'PRONTO');

--DATI PROVA

INSERT INTO proprietari (nome, cognome, codice_fiscale, telefono, email, indirizzo) VALUES
                                                                                        ('Marco', 'Rossi', 'RSSMRC85M01F205X', '+39 333 1122334', 'marco.rossi@test.it', 'Via Roma 12, Busto Arsizio'),
                                                                                        ('Laura', 'Bianchi', 'BNCLRA90A41L219K', '+39 347 9988776', 'laura.bianchi@test.it', 'Corso Torino 45, Gallarate'),
                                                                                        ('Giulia', 'Verdi', 'VRDGLI78C55B300P', '+39 320 5544332', 'giulia.verdi@test.it', 'Via Garibaldi 8, Legnano'),
                                                                                        ('Luca', 'Neri', 'NRELCA82D10F205Z', '+39 339 7766554', 'luca.neri@test.it', 'Viale Europa 101, Varese'),
                                                                                        ('Elena', 'Conti', 'CNTLNE93E48H501R', '+39 348 2233445', 'elena.conti@test.it', 'Via Dante 19, Saronno');

INSERT INTO veicoli (targa, proprietario_id, marca, modello, anno_immatricolazione, numero_telaio, alimentazione, chilometraggio, descrizione_problema, data_ingresso)
VALUES ('GA111AA', 1, 'Fiat', 'Panda', 2021, 'ZFA31200001111111', 'Benzina', 42000, 'Controllo rumore sospensioni anteriori', '2026-12-15 09:00:00+01');

INSERT INTO veicoli (targa, proprietario_id, marca, modello, anno_immatricolazione, numero_telaio, alimentazione, chilometraggio, descrizione_problema, data_ingresso)
VALUES ('GB222BB', 2, 'Volkswagen', 'Golf', 2020, 'WVWZZZ1KZ02222222', 'Diesel', 78500, 'Tagliando completo e sostituzione filtro gasolio', '2026-12-14 10:15:00+01');
UPDATE veicoli SET stato_attuale = 'ACCETTATO' WHERE targa = 'GB222BB';

INSERT INTO veicoli (targa, proprietario_id, marca, modello, anno_immatricolazione, numero_telaio, alimentazione, chilometraggio, descrizione_problema, data_ingresso)
VALUES ('GC333CC', 3, 'Peugeot', '208', 2016, 'VF3CCHMZ003333333', 'Benzina', 134000, 'Revisione cambio manuale', '2026-12-10 11:00:00+01');
UPDATE veicoli SET stato_attuale = 'RIFIUTATO' WHERE targa = 'GC333CC';

INSERT INTO veicoli (targa, proprietario_id, marca, modello, anno_immatricolazione, numero_telaio, alimentazione, chilometraggio, descrizione_problema, data_ingresso)
VALUES ('GD444DD', 4, 'Toyota', 'Yaris Hybrid', 2022, 'VNKKG3D3004444444', 'Ibrida', 35100, 'Sostituzione dischi e pastiglie freni anteriori', '2026-12-12 08:40:00+01');
UPDATE veicoli SET stato_attuale = 'ACCETTATO' WHERE targa = 'GD444DD';
UPDATE veicoli SET stato_attuale = 'IN_LAVORAZIONE', data_inizio_lavorazione = '2026-12-14 14:00:00+01' WHERE targa = 'GD444DD';

INSERT INTO veicoli (targa, proprietario_id, marca, modello, anno_immatricolazione, numero_telaio, alimentazione, chilometraggio, descrizione_problema, data_ingresso)
VALUES ('GE555EE', 5, 'Audi', 'A3', 2019, 'WAUZZZ8V105555555', 'Diesel', 91200, 'Sostituzione kit distribuzione e pompa acqua', '2026-12-09 09:30:00+01');
UPDATE veicoli SET stato_attuale = 'ACCETTATO' WHERE targa = 'GE555EE';
UPDATE veicoli SET stato_attuale = 'IN_LAVORAZIONE', data_inizio_lavorazione = '2026-12-10 08:30:00+01' WHERE targa = 'GE555EE';
UPDATE veicoli SET stato_attuale = 'PRONTO', data_fine_lavorazione = '2026-12-13 17:15:00+01' WHERE targa = 'GE555EE';

INSERT INTO veicoli (targa, proprietario_id, marca, modello, anno_immatricolazione, numero_telaio, alimentazione, chilometraggio, descrizione_problema, data_ingresso)
VALUES ('GF666FF', 1, 'Ford', 'Focus', 2018, 'WF0XXGXX006666666', 'Benzina', 86400, 'Sostituzione batteria, candele e spazzole tergicristallo', '2026-12-01 08:15:00+01');
UPDATE veicoli SET stato_attuale = 'ACCETTATO' WHERE targa = 'GF666FF';
UPDATE veicoli SET stato_attuale = 'IN_LAVORAZIONE', data_inizio_lavorazione = '2026-12-02 09:00:00+01' WHERE targa = 'GF666FF';
UPDATE veicoli SET stato_attuale = 'PRONTO', data_fine_lavorazione = '2026-12-04 16:00:00+01' WHERE targa = 'GF666FF';
UPDATE veicoli SET stato_attuale = 'RITIRATO', data_consegna = '2026-12-06 10:30:00+01' WHERE targa = 'GF666FF';
```[cite: 2]