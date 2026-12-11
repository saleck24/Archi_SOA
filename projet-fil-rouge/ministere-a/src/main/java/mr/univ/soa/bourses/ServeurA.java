package mr.univ.soa.bourses;

import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

public class ServeurA {
    public static void main(String[] args) throws Exception {
        String baseUri = "http://127.0.0.1:8080/";
        ResourceConfig config = new ResourceConfig(DemandeResource.class);
        var server = GrizzlyHttpServerFactory.createHttpServer(URI.create(baseUri), config);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        System.out.println("Ministere A (Enseignement superieur) demarre sur " + baseUri);
        new java.util.concurrent.CountDownLatch(1).await();
    }
}
