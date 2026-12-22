package web.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import persistance.entity.StoriaVeicolo;
import persistance.entity.Veicolo;
import service.IngressoService;
import service.VeicoloService;

import java.util.List;

@Path("/veicoli")
public class VisualizzaVeicoloResource {

    private final Template veicoloDettaglio;
    private final VeicoloService veicoloService;
    private final IngressoService ingressoService;

    public VisualizzaVeicoloResource(
            @Location("veicolo.qute.html") Template veicoloDettaglio,
            VeicoloService veicoloService,
            IngressoService ingressoService
    ) {
        this.veicoloDettaglio = veicoloDettaglio;
        this.veicoloService = veicoloService;
        this.ingressoService = ingressoService;
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.TEXT_HTML)
    public Response showVeicolo(@PathParam("id") Integer id) {
        Veicolo veicolo = veicoloService.getById(id);
        List<StoriaVeicolo> storico = ingressoService.getStoricoByVeicoloId(id);

        return Response.ok(veicoloDettaglio
                .data("veicolo", veicolo)
                .data("storico", storico)).build();
    }
}