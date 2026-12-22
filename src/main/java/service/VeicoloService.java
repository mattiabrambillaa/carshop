package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import persistance.entity.StatoLavorazione;
import persistance.entity.Veicolo;
import persistance.repository.VeicoloRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@ApplicationScoped
public class VeicoloService {

    private final VeicoloRepository veicoloRepository;
    private final ProprietarioService proprietarioService;

    public VeicoloService(VeicoloRepository veicoloRepository, ProprietarioService proprietarioService) {
        this.veicoloRepository = veicoloRepository;
        this.proprietarioService = proprietarioService;
    }

    public Veicolo getById(Integer id) {
        return veicoloRepository.findById(id);
    }

    // veicoli presenti adesso (tolgo anche i rifiutati)
    public List<Veicolo> getPresentiInOfficina() {
        List<Veicolo> veicoli = veicoloRepository.findVeicoliInOfficina();
        veicoli.removeIf(v -> v.getStatoAttuale() == StatoLavorazione.RIFIUTATO);
        return veicoli;
    }

    // tutte le volte che una targa è entrata in officina
    public List<Veicolo> getStoricoByTarga(String targa) {
        return veicoloRepository.list("UPPER(targa) = UPPER(?1) ORDER BY dataIngresso DESC", targa.strip());
    }

    // veicoli che erano in officina in un certo giorno
    public List<Veicolo> getByGiorno(LocalDate giorno) {
        OffsetDateTime inizio = giorno.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
        OffsetDateTime fine = inizio.plusDays(1);
        return veicoloRepository.list("dataIngresso < ?1 AND (dataConsegna IS NULL OR dataConsegna >= ?2) AND statoAttuale <> ?3",
                fine, inizio, StatoLavorazione.RIFIUTATO);
    }

    // salva un nuovo ingresso, se qualcosa non va ritorna il messaggio di errore
    @Transactional
    public String create(Integer proprietarioId, String targa, String marca, String modello,
                         Integer annoImmatricolazione, String numeroTelaio, String alimentazione,
                         Integer chilometraggio, String descrizioneProblema) {
        if (proprietarioId == null) {
            return "Il proprietario è obbligatorio";
        }
        if (targa == null || targa.isBlank()) {
            return "La targa è obbligatoria";
        }
        if (marca == null || marca.isBlank() || modello == null || modello.isBlank()) {
            return "Marca e modello sono obbligatori";
        }
        for (Veicolo presente : getPresentiInOfficina()) {
            if (presente.getTarga().equalsIgnoreCase(targa.strip())) {
                return "Il veicolo è già in officina";
            }
        }

        Veicolo veicolo = new Veicolo();
        veicolo.setProprietario(proprietarioService.getById(proprietarioId));
        veicolo.setTarga(targa.strip().toUpperCase());
        veicolo.setMarca(marca);
        veicolo.setModello(modello);
        veicolo.setAnnoImmatricolazione(annoImmatricolazione);
        veicolo.setNumeroTelaio(numeroTelaio);
        veicolo.setAlimentazione(alimentazione);
        veicolo.setChilometraggio(chilometraggio);
        veicolo.setDescrizioneProblema(descrizioneProblema);
        veicolo.setStatoAttuale(StatoLavorazione.ARRIVATO);
        veicolo.setDataIngresso(OffsetDateTime.now());
        veicoloRepository.persist(veicolo);

        return null;
    }
}
