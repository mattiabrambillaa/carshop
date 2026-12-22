package web.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import service.VeicoloService;

@Path("/storico")
public class VisualizzaStoricoResource {

    private final Template storico;
    private final VeicoloService veicoloService;

    public VisualizzaStoricoResource(@Location("storico.qute.html") Template storico, VeicoloService veicoloService) {
        this.storico = storico;
        this.veicoloService = veicoloService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showStorico(@QueryParam("targa") String targa) {
        if (targa == null) {
            targa = "";
        }
        return Response.ok(storico
                .data("targa", targa)
                .data("veicoli", veicoloService.getStoricoByTarga(targa))).build();
    }
}
