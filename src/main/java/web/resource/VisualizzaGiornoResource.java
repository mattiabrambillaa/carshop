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

import java.time.LocalDate;

@Path("/giorno")
public class VisualizzaGiornoResource {

    private final Template giornoTemplate;
    private final VeicoloService veicoloService;

    public VisualizzaGiornoResource(@Location("giorno.qute.html") Template giornoTemplate, VeicoloService veicoloService) {
        this.giornoTemplate = giornoTemplate;
        this.veicoloService = veicoloService;
    }

    // se non scelgo una data uso quella di oggi
    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showGiorno(@QueryParam("data") String data) {
        LocalDate giorno = LocalDate.now();
        if (data != null && !data.isBlank()) {
            giorno = LocalDate.parse(data);
        }
        return Response.ok(giornoTemplate
                .data("giorno", giorno)
                .data("veicoli", veicoloService.getByGiorno(giorno))).build();
    }
}
