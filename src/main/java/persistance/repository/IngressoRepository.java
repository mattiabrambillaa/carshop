package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.StoriaVeicolo;
import persistance.entity.Veicolo;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class IngressoRepository implements PanacheRepositoryBase<StoriaVeicolo, Integer> {

    public List<StoriaVeicolo> findStoricoByVeicoloId(Integer veicoloId) {
        String hql = "SELECT s FROM StoriaVeicolo s WHERE s.veicolo.id = :veicoloId ORDER BY s.dataCambio ASC, s.id ASC";
        return find(hql, Map.of("veicoloId", veicoloId)).list();
    }

    public List<Veicolo> findIngressiRecenti() {
        String hql = "SELECT v FROM Veicolo v ORDER BY v.dataIngresso DESC";
        return getEntityManager()
                .createQuery(hql, Veicolo.class)
                .getResultList();
    }

    public Optional<StoriaVeicolo> findUltimoCambioByVeicoloId(Integer veicoloId) {
        String hql = "SELECT s FROM StoriaVeicolo s WHERE s.veicolo.id = :veicoloId ORDER BY s.dataCambio DESC, s.id DESC";
        return find(hql, Map.of("veicoloId", veicoloId)).firstResultOptional();
    }

    public Long countCambiameniStato(Integer veicoloId) {
        return count("veicolo.id", veicoloId);
    }
}