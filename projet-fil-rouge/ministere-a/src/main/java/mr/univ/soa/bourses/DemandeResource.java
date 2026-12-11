package mr.univ.soa.bourses;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.Map;

@Path("/api/v1/demandes-bourses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DemandeResource {
    private static final BourseService SERVICE = new BourseService();

    @GET
    public Response lister() {
        return Response.ok(SERVICE.getDepot().lister()).build();
    }

    @GET
    @Path("/{id}")
    public Response consulter(@PathParam("id") String id) {
        DemandeBourse d = SERVICE.getDepot().trouver(id);
        if (d == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("erreur", "Dossier introuvable", "id", id))
                    .build();
        }
        return Response.ok(d).build();
    }

    @POST
    public Response creer(Map<String, Object> body) {
        if (body == null || body.get("refEtudiant") == null || body.get("refSociale") == null
                || body.get("refEtudiant").toString().isBlank()
                || body.get("refSociale").toString().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("erreur", "refEtudiant et refSociale sont obligatoires"))
                    .build();
        }
        try {
            DemandeBourse d = SERVICE.traiterDemande(
                    body.get("refEtudiant").toString(),
                    body.get("refSociale").toString()
            );
            return Response.created(URI.create("/api/v1/demandes-bourses/" + d.id))
                    .entity(d)
                    .build();
        } catch (Exception e) {
            String detail = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity(Map.of("erreur", "Service distant indisponible", "detail", detail))
                    .build();
        }
    }
}
