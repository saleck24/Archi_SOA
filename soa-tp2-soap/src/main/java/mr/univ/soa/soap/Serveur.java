package mr.univ.soa.soap;

import jakarta.xml.ws.Endpoint;

public class Serveur {
    public static void main(String[] args) throws Exception {
        String url = "http://127.0.0.1:8081/ws/effectifs";
        Endpoint endpoint = Endpoint.publish(url, new EffectifsService());
        Runtime.getRuntime().addShutdownHook(new Thread(endpoint::stop));
        System.out.println("WSDL : " + url + "?wsdl");
        new java.util.concurrent.CountDownLatch(1).await();
    }
}
