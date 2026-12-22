package web.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import service.IngressoService;
import service.ProprietarioService;
import service.VeicoloService;

@Path("/")
public class VisualizzaHomeResource {

    private final Template home;
    private final ProprietarioService proprietarioService;
    private final VeicoloService veicoloService;
    private final IngressoService ingressoService;

    public VisualizzaHomeResource(
            @Location("home.qute.html") Template home,
            ProprietarioService proprietarioService,
            VeicoloService veicoloService,
            IngressoService ingressoService
    ) {
        this.home = home;
        this.proprietarioService = proprietarioService;
        this.veicoloService = veicoloService;
        this.ingressoService = ingressoService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showHome() {
        return Response.ok(home
                .data("totaleProprietari", proprietarioService.count())
                .data("presentiInOfficina", veicoloService.getPresentiInOfficina().size())
                .data("totaleStorico", ingressoService.countStorico())).build();
    }
}