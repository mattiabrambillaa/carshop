package web.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import service.VeicoloService;

@Path("/presenti")
public class VisualizzaPresentiResource {

    private final Template presenti;
    private final VeicoloService veicoloService;

    public VisualizzaPresentiResource(@Location("presenti.qute.html") Template presenti, VeicoloService veicoloService) {
        this.presenti = presenti;
        this.veicoloService = veicoloService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showPresenti() {
        return Response.ok(presenti.data("veicoli", veicoloService.getPresentiInOfficina())).build();
    }
}
