package persistance.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "proprietari")
public class Proprietario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome", nullable = false, columnDefinition = "TEXT")
    private String nome;

    @Column(name = "cognome", nullable = false, columnDefinition = "TEXT")
    private String cognome;

    @Column(name = "codice_fiscale", nullable = false, unique = true, columnDefinition = "TEXT")
    private String codiceFiscale;

    @Column(name = "telefono", nullable = false, columnDefinition = "TEXT")
    private String telefono;

    @Column(name = "email", columnDefinition = "TEXT")
    private String email;

    @Column(name = "indirizzo", columnDefinition = "TEXT")
    private String indirizzo;

    @Column(name = "creato_il", nullable = false)
    private OffsetDateTime creatoIl;

    @OneToMany(mappedBy = "proprietario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Veicolo> veicoli = new ArrayList<>();

    public Proprietario() {
    }

    public Proprietario(Integer id, String nome, String cognome, String codiceFiscale, String telefono, String email, String indirizzo, OffsetDateTime creatoIl, List<Veicolo> veicoli) {
        this.id = id;
        this.nome = nome;
        this.cognome = cognome;
        this.codiceFiscale = codiceFiscale;
        this.telefono = telefono;
        this.email = email;
        this.indirizzo = indirizzo;
        this.creatoIl = creatoIl;
        this.veicoli = veicoli;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCognome() { return cognome; }
    public void setCognome(String cognome) { this.cognome = cognome; }

    public String getCodiceFiscale() { return codiceFiscale; }
    public void setCodiceFiscale(String codiceFiscale) { this.codiceFiscale = codiceFiscale; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIndirizzo() { return indirizzo; }
    public void setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }

    public OffsetDateTime getCreatoIl() { return creatoIl; }
    public void setCreatoIl(OffsetDateTime creatoIl) { this.creatoIl = creatoIl; }

    public List<Veicolo> getVeicoli() { return veicoli; }
    public void setVeicoli(List<Veicolo> veicoli) { this.veicoli = veicoli; }
}