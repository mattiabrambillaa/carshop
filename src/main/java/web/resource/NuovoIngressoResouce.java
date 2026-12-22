package web.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import persistance.entity.Proprietario;
import service.ProprietarioService;
import service.VeicoloService;

import java.net.URI;
import java.util.List;

@Path("/nuovo-ingresso")
public class NuovoIngressoResouce {

    private final Template nuovoIngresso;
    private final ProprietarioService proprietarioService;
    private final VeicoloService veicoloService;

    public NuovoIngressoResouce(
            @Location("nuovo-ingresso.qute.html") Template nuovoIngresso,
            ProprietarioService proprietarioService,
            VeicoloService veicoloService
    ) {
        this.nuovoIngresso = nuovoIngresso;
        this.proprietarioService = proprietarioService;
        this.veicoloService = veicoloService;
    }

    private Response renderForm(String errore) {
        List<Proprietario> proprietari = proprietarioService.getAll();
        return Response.ok(nuovoIngresso
                .data("proprietari", proprietari)
                .data("errore", errore)).build();
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showForm() {
        return renderForm(null);
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response creaIngresso(
            @FormParam("proprietarioId") Integer proprietarioId,
            @FormParam("targa") String targa,
            @FormParam("marca") String marca,
            @FormParam("modello") String modello,
            @FormParam("annoImmatricolazione") Integer annoImmatricolazione,
            @FormParam("numeroTelaio") String numeroTelaio,
            @FormParam("alimentazione") String alimentazione,
            @FormParam("chilometraggio") Integer chilometraggio,
            @FormParam("descrizioneProblema") String descrizioneProblema
    ) {
        String errore = veicoloService.create(proprietarioId, targa, marca, modello, annoImmatricolazione,
                numeroTelaio, alimentazione, chilometraggio, descrizioneProblema);
        if (errore != null) {
            return renderForm(errore);
        }
        return Response.seeOther(URI.create("/presenti")).build();
    }
}
