package mr.univ.soa.bourses;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class BourseService {
    private final DemandeDepot depot = new DemandeDepot();
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private final String urlB = System.getenv().getOrDefault("MINISTERE_B_URL", "http://127.0.0.1:8081");
    private final String urlC = System.getenv().getOrDefault("MINISTERE_C_URL", "http://127.0.0.1:8082");

    public DemandeBourse traiterDemande(String refEtudiant, String refSociale) throws Exception {
        String id = depot.prochainId();

        // 1. Consulter Ministere B (Affaires sociales)
        HttpRequest reqB = HttpRequest.newBuilder()
                .uri(URI.create(urlB + "/api/v1/eligibilites/" + refSociale))
                .timeout(Duration.ofSeconds(3))
                .GET()
                .build();

        HttpResponse<String> respB = http.send(reqB, HttpResponse.BodyHandlers.ofString());
        if (respB.statusCode() == 404) {
            DemandeBourse refuse = new DemandeBourse(id, refEtudiant, refSociale, "REFUSEE", 0, null, "Reference sociale inconnue chez B");
            depot.enregistrer(refuse);
            return refuse;
        }
        if (respB.statusCode() != 200) {
            throw new IllegalStateException("Erreur distante B : HTTP " + respB.statusCode());
        }

        JsonNode jsonB = mapper.readTree(respB.body());
        boolean eligible = jsonB.path("eligible").asBoolean(false);
        if (!eligible) {
            DemandeBourse refuse = new DemandeBourse(id, refEtudiant, refSociale, "REFUSEE", 0, null, "Categorie non admissible chez B");
            depot.enregistrer(refuse);
            return refuse;
        }

        // 2. Solliciter Ministere C (Finances) si eligible
        int montant = 5000;
        String corpsC = String.format("{\"refDossier\":\"%s\",\"montantMRU\":%d}", id, montant);
        HttpRequest reqC = HttpRequest.newBuilder()
                .uri(URI.create(urlC + "/api/v1/engagements"))
                .timeout(Duration.ofSeconds(3))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpsC))
                .build();

        HttpResponse<String> respC = http.send(reqC, HttpResponse.BodyHandlers.ofString());
        if (respC.statusCode() != 201) {
            throw new IllegalStateException("Erreur distante C : HTTP " + respC.statusCode());
        }

        JsonNode jsonC = mapper.readTree(respC.body());
        String refEng = jsonC.path("id").asText();

        DemandeBourse acceptee = new DemandeBourse(id, refEtudiant, refSociale, "ACCEPTEE", montant, refEng, null);
        depot.enregistrer(acceptee);
        return acceptee;
    }

    public DemandeDepot getDepot() {
        return depot;
    }
}
