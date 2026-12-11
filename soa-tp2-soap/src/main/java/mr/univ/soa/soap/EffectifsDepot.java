package mr.univ.soa.soap;

import java.util.Map;

public class EffectifsDepot {
    private final Map<String, Integer> effectifs = Map.of(
        "L3-INFO:2026-2027", 142,
        "M1-IA:2026-2027", 58,
        "L3-MATH:2026-2027", 95
    );

    public Integer compter(String filiere, String annee) {
        return effectifs.get(filiere + ":" + annee);
    }
}
