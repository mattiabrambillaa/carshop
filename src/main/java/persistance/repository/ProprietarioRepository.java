package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Proprietario;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepositoryBase<Proprietario, Integer> {

    @SuppressWarnings("unchecked")
    public List<Proprietario> findAllOrdinati() {
        String sql = """
        SELECT
            id,
            nome,
            cognome,
            codice_fiscale,
            telefono,
            email,
            indirizzo,
            creato_il
        FROM proprietari
        ORDER BY cognome ASC, nome ASC
        """;

        return getEntityManager()
                .createNativeQuery(sql, Proprietario.class)
                .getResultList();
    }

    public Optional<Proprietario> findByCodiceFiscale(String codiceFiscale) {
        String sql = """
        SELECT
            id,
            nome,
            cognome,
            codice_fiscale,
            telefono,
            email,
            indirizzo,
            creato_il
        FROM proprietari
        WHERE UPPER(codice_fiscale) = UPPER(:codiceFiscale)
        """;

        List<Proprietario> risultati = getEntityManager()
                .createNativeQuery(sql, Proprietario.class)
                .setParameter("codiceFiscale", codiceFiscale)
                .getResultList();

        return risultati.stream().findFirst();
    }

    public Long countProprietari() {
        String sql = """
        SELECT COUNT(*)
        FROM proprietari
        """;

        Long risultato = getEntityManager()
                .createNativeQuery(sql, Long.class)
                .getSingleResultOrNull();

        return risultato == null ? 0L : risultato;
    }
}