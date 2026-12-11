package mr.univ.soa.client;

import mr.univ.soa.client.gen.EffectifsException;
import mr.univ.soa.client.gen.EffectifsPortType;
import mr.univ.soa.client.gen.EffectifsService;

public class ClientMinistere {
    public static void main(String[] args) throws Exception {
        EffectifsService service = new EffectifsService();
        EffectifsPortType port = service.getEffectifsPort();

        // T6 : cas nominal
        int resultat = port.effectif("L3-INFO", "2026-2027");
        if (resultat != 142) {
            throw new IllegalStateException("Test T6 KO : attendu 142, recu " + resultat);
        }
        System.out.println("T6 OK : " + resultat);

        // T7 : faute metier ERR-404 pour L3-CHIMIE, 2026-2027
        try {
            port.effectif("L3-CHIMIE", "2026-2027");
            throw new IllegalStateException("Test T7 KO : aucune faute levee");
        } catch (EffectifsException e) {
            String code = e.getFaultInfo().getCode();
            if (!"ERR-404".equals(code)) {
                throw new IllegalStateException("Test T7 KO : attendu ERR-404, recu " + code);
            }
            System.out.println("T7 OK : faute interceptee avec code " + code + " (" + e.getMessage() + ")");
        }
    }
}
