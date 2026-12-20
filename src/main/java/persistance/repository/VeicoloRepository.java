package persistance.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.StatoLavorazione;
import persistance.entity.Veicolo;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class VeicoloRepository implements PanacheRepositoryBase<Veicolo, Integer> {

    public List<Veicolo> findVeicoliInOfficina() {
        String hql = "SELECT v FROM Veicolo v WHERE v.statoAttuale <> :stato ORDER BY v.dataIngresso DESC";
        return find(hql, Map.of("stato", StatoLavorazione.RITIRATO)).list();
    }

    public List<Veicolo> findByStato(StatoLavorazione stato) {
        String hql = "SELECT v FROM Veicolo v WHERE v.statoAttuale = :stato ORDER BY v.dataIngresso DESC";
        return find(hql, Map.of("stato", stato)).list();
    }

    public Optional<Veicolo> findByTarga(String targa) {
        String hql = "SELECT v FROM Veicolo v WHERE UPPER(v.targa) = UPPER(:targa) ORDER BY v.id DESC";
        return find(hql, Map.of("targa", targa)).firstResultOptional();
    }

    public Long countVeicoliInOfficina() {
        String hql = "SELECT v FROM Veicolo v WHERE v.statoAttuale <> :stato";
        return find(hql, Map.of("stato", StatoLavorazione.RITIRATO)).count();
    }

    public Long countByStato(StatoLavorazione stato) {
        return count("statoAttuale", stato);
    }

    public long aggiornaStato(Integer veicoloId, StatoLavorazione nuovoStato) {
        return update("statoAttuale = :stato WHERE id = :id",
                Map.of("stato", nuovoStato, "id", veicoloId));
    }
}