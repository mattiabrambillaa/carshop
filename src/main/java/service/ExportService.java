package service;

import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Veicolo;

@ApplicationScoped
public class ExportService {

    private final VeicoloService veicoloService;

    public ExportService(VeicoloService veicoloService) {
        this.veicoloService = veicoloService;
    }

    // crea il file da aprire con excel, una riga per ogni veicolo
    public String esportaPresenti() {
        String testo = "\uFEFF"; // serve a excel per leggere gli accenti
        testo += "TARGA;MARCA;MODELLO;PROPRIETARIO;TELEFONO;STATO;DATA INGRESSO\n";

        for (Veicolo v : veicoloService.getPresentiInOfficina()) {
            testo += v.getTarga() + ";";
            testo += v.getMarca() + ";";
            testo += v.getModello() + ";";
            testo += v.getProprietario().getNome() + " " + v.getProprietario().getCognome() + ";";
            testo += v.getProprietario().getTelefono() + ";";
            testo += v.getStatoAttuale() + ";";
            testo += v.getDataIngresso().toLocalDate() + "\n";
        }
        return testo;
    }
}
