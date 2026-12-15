package persistance.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "veicoli")
public class Veicolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "targa", nullable = false, columnDefinition = "TEXT")
    private String targa;

    @ManyToOne
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Proprietario proprietario;

    @Column(name = "marca", nullable = false, columnDefinition = "TEXT")
    private String marca;

    @Column(name = "modello", nullable = false, columnDefinition = "TEXT")
    private String modello;

    @Column(name = "anno_immatricolazione")
    private Integer annoImmatricolazione;

    @Column(name = "numero_telaio", columnDefinition = "TEXT")
    private String numeroTelaio;

    @Column(name = "alimentazione", columnDefinition = "TEXT")
    private String alimentazione;

    @Column(name = "chilometraggio")
    private Integer chilometraggio;

    @Column(name = "descrizione_problema", columnDefinition = "TEXT")
    private String descrizioneProblema;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato_attuale", nullable = false)
    private StatoLavorazione statoAttuale = StatoLavorazione.ARRIVATO;

    @Column(name = "data_ingresso", nullable = false)
    private OffsetDateTime dataIngresso;

    @Column(name = "data_inizio_lavorazione")
    private OffsetDateTime dataInizioLavorazione;

    @Column(name = "data_fine_lavorazione")
    private OffsetDateTime dataFineLavorazione;

    @Column(name = "data_consegna")
    private OffsetDateTime dataConsegna;

    @OneToMany(mappedBy = "veicolo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("dataCambio ASC, id ASC")
    private List<StoriaVeicolo> storia = new ArrayList<>();

    public Veicolo() {
    }

    public Veicolo(Integer id, String targa, Proprietario proprietario, String marca, String modello, Integer annoImmatricolazione, String numeroTelaio, String alimentazione, Integer chilometraggio, String descrizioneProblema, StatoLavorazione statoAttuale, OffsetDateTime dataIngresso, OffsetDateTime dataInizioLavorazione, OffsetDateTime dataFineLavorazione, OffsetDateTime dataConsegna, List<StoriaVeicolo> storia) {
        this.id = id;
        this.targa = targa;
        this.proprietario = proprietario;
        this.marca = marca;
        this.modello = modello;
        this.annoImmatricolazione = annoImmatricolazione;
        this.numeroTelaio = numeroTelaio;
        this.alimentazione = alimentazione;
        this.chilometraggio = chilometraggio;
        this.descrizioneProblema = descrizioneProblema;
        this.statoAttuale = statoAttuale;
        this.dataIngresso = dataIngresso;
        this.dataInizioLavorazione = dataInizioLavorazione;
        this.dataFineLavorazione = dataFineLavorazione;
        this.dataConsegna = dataConsegna;
        this.storia = storia;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTarga() { return targa; }
    public void setTarga(String targa) { this.targa = targa; }

    public Proprietario getProprietario() { return proprietario; }
    public void setProprietario(Proprietario proprietario) { this.proprietario = proprietario; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModello() { return modello; }
    public void setModello(String modello) { this.modello = modello; }

    public Integer getAnnoImmatricolazione() { return annoImmatricolazione; }
    public void setAnnoImmatricolazione(Integer annoImmatricolazione) { this.annoImmatricolazione = annoImmatricolazione; }

    public String getNumeroTelaio() { return numeroTelaio; }
    public void setNumeroTelaio(String numeroTelaio) { this.numeroTelaio = numeroTelaio; }

    public String getAlimentazione() { return alimentazione; }
    public void setAlimentazione(String alimentazione) { this.alimentazione = alimentazione; }

    public Integer getChilometraggio() { return chilometraggio; }
    public void setChilometraggio(Integer chilometraggio) { this.chilometraggio = chilometraggio; }

    public String getDescrizioneProblema() { return descrizioneProblema; }
    public void setDescrizioneProblema(String descrizioneProblema) { this.descrizioneProblema = descrizioneProblema; }

    public StatoLavorazione getStatoAttuale() { return statoAttuale; }
    public void setStatoAttuale(StatoLavorazione statoAttuale) { this.statoAttuale = statoAttuale; }

    public OffsetDateTime getDataIngresso() { return dataIngresso; }
    public void setDataIngresso(OffsetDateTime dataIngresso) { this.dataIngresso = dataIngresso; }

    public OffsetDateTime getDataInizioLavorazione() { return dataInizioLavorazione; }
    public void setDataInizioLavorazione(OffsetDateTime dataInizioLavorazione) { this.dataInizioLavorazione = dataInizioLavorazione; }

    public OffsetDateTime getDataFineLavorazione() { return dataFineLavorazione; }
    public void setDataFineLavorazione(OffsetDateTime dataFineLavorazione) { this.dataFineLavorazione = dataFineLavorazione; }

    public OffsetDateTime getDataConsegna() { return dataConsegna; }
    public void setDataConsegna(OffsetDateTime dataConsegna) { this.dataConsegna = dataConsegna; }

    public List<StoriaVeicolo> getStoria() { return storia; }
    public void setStoria(List<StoriaVeicolo> storia) { this.storia = storia; }
}