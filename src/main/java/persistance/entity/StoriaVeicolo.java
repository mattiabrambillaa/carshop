package persistance.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "storia_veicolo")
public class StoriaVeicolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "veicolo_id", nullable = false)
    private Veicolo veicolo;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato_precedente")
    private StatoLavorazione statoPrecedente;

    @Enumerated(EnumType.STRING)
    @Column(name = "nuovo_stato", nullable = false)
    private StatoLavorazione nuovoStato;

    @Column(name = "data_cambio", nullable = false)
    private OffsetDateTime dataCambio;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    public StoriaVeicolo() {
    }

    public StoriaVeicolo(Integer id, Veicolo veicolo, StatoLavorazione statoPrecedente, StatoLavorazione nuovoStato, OffsetDateTime dataCambio, String note) {
        this.id = id;
        this.veicolo = veicolo;
        this.statoPrecedente = statoPrecedente;
        this.nuovoStato = nuovoStato;
        this.dataCambio = dataCambio;
        this.note = note;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Veicolo getVeicolo() { return veicolo; }
    public void setVeicolo(Veicolo veicolo) { this.veicolo = veicolo; }

    public StatoLavorazione getStatoPrecedente() { return statoPrecedente; }
    public void setStatoPrecedente(StatoLavorazione statoPrecedente) { this.statoPrecedente = statoPrecedente; }

    public StatoLavorazione getNuovoStato() { return nuovoStato; }
    public void setNuovoStato(StatoLavorazione nuovoStato) { this.nuovoStato = nuovoStato; }

    public OffsetDateTime getDataCambio() { return dataCambio; }
    public void setDataCambio(OffsetDateTime dataCambio) { this.dataCambio = dataCambio; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}