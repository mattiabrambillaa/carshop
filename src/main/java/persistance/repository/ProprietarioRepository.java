package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Proprietario;

import java.util.List;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepositoryBase<Proprietario, Integer> {

    public List<Object[]> findAllOrdinati() {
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
                .createNativeQuery(sql, Object[].class)
                .getResultList();
    }

    public List<Object[]> findByCodiceFiscale(String codiceFiscale) {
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

        return getEntityManager()
                .createNativeQuery(sql, Object[].class)
                .setParameter("codiceFiscale", codiceFiscale)
                .getResultList();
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