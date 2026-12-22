package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import persistance.entity.StatoLavorazione;
import persistance.entity.StoriaVeicolo;
import persistance.entity.Veicolo;
import persistance.repository.IngressoRepository;

import java.util.List;

@ApplicationScoped
public class IngressoService {

    private final IngressoRepository ingressoRepository;
    private final VeicoloService veicoloService;

    public IngressoService(IngressoRepository ingressoRepository, VeicoloService veicoloService) {
        this.ingressoRepository = ingressoRepository;
        this.veicoloService = veicoloService;
    }

    public List<StoriaVeicolo> getStoricoByVeicoloId(Integer veicoloId) {
        return ingressoRepository.findStoricoByVeicoloId(veicoloId);
    }

    public Long countStorico() {
        return ingressoRepository.count();
    }

    // cambia lo stato, le date e lo storico li scrive il trigger del db
    @Transactional
    public String cambiaStato(Integer veicoloId, StatoLavorazione nuovoStato) {
        Veicolo veicolo = veicoloService.getById(veicoloId);
        if (!passaggioValido(veicolo.getStatoAttuale(), nuovoStato)) {
            return "Non si può passare da " + veicolo.getStatoAttuale() + " a " + nuovoStato;
        }
        veicolo.setStatoAttuale(nuovoStato);
        return null;
    }

    // controlla se il cambio di stato è permesso
    private boolean passaggioValido(StatoLavorazione vecchio, StatoLavorazione nuovo) {
        if (vecchio == StatoLavorazione.ARRIVATO) {
            return nuovo == StatoLavorazione.ACCETTATO || nuovo == StatoLavorazione.RIFIUTATO;
        }
        if (vecchio == StatoLavorazione.ACCETTATO) {
            return nuovo == StatoLavorazione.IN_LAVORAZIONE;
        }
        if (vecchio == StatoLavorazione.IN_LAVORAZIONE) {
            return nuovo == StatoLavorazione.PRONTO;
        }
        if (vecchio == StatoLavorazione.PRONTO) {
            return nuovo == StatoLavorazione.RITIRATO;
        }
        return false;
    }
}
