package web.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import persistance.entity.StatoLavorazione;
import persistance.entity.Veicolo;
import service.IngressoService;
import service.VeicoloService;

import java.net.URI;

@Path("/veicoli/{id}/modifica-ingresso")
public class ModificaIngressoResource {

    private final Template modificaIngresso;
    private final VeicoloService veicoloService;
    private final IngressoService ingressoService;

    public ModificaIngressoResource(
            @Location("modifica-ingresso.qute.html") Template modificaIngresso,
            VeicoloService veicoloService,
            IngressoService ingressoService
    ) {
        this.modificaIngresso = modificaIngresso;
        this.veicoloService = veicoloService;
        this.ingressoService = ingressoService;
    }

    private Response renderForm(Integer id, String errore) {
        Veicolo veicolo = veicoloService.getById(id);
        return Response.ok(modificaIngresso
                .data("veicolo", veicolo)
                .data("stati", StatoLavorazione.values())
                .data("errore", errore)).build();
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response showForm(@PathParam("id") Integer id) {
        return renderForm(id, null);
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response aggiornaStato(@PathParam("id") Integer id, @FormParam("nuovoStato") StatoLavorazione nuovoStato) {
        String errore = ingressoService.cambiaStato(id, nuovoStato);
        if (errore != null) {
            return renderForm(id, errore);
        }
        return Response.seeOther(URI.create("/veicoli/" + id)).build();
    }
}
