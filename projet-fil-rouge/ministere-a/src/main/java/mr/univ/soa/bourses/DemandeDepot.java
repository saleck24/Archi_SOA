package mr.univ.soa.bourses;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class DemandeDepot {
    private static final Map<String, DemandeBourse> STOCKAGE = new ConcurrentHashMap<>();
    private static final AtomicInteger COMPTEUR = new AtomicInteger(1);

    public String prochainId() {
        return String.format("DOS-%03d", COMPTEUR.getAndIncrement());
    }

    public void enregistrer(DemandeBourse demande) {
        STOCKAGE.put(demande.id, demande);
    }

    public Collection<DemandeBourse> lister() {
        return STOCKAGE.values();
    }

    public DemandeBourse trouver(String id) {
        return STOCKAGE.get(id);
    }
}
