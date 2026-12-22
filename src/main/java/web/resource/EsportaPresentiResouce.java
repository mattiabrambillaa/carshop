package web.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import service.ExportService;

@Path("/export/presenti.csv")
public class EsportaPresentiResouce {

    private final ExportService exportService;

    public EsportaPresentiResouce(ExportService exportService) {
        this.exportService = exportService;
    }

    @GET
    @Produces("text/csv")
    public Response esporta() {
        return Response.ok(exportService.esportaPresenti())
                .header("Content-Disposition", "attachment; filename=veicoli-presenti.csv")
                .build();
    }
}
