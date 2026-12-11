package mr.univ.soa.soap;

import jakarta.xml.ws.WebFault;

@WebFault(name = "EffectifsFault",
          targetNamespace = "urn:universite:effectifs",
          faultBean = "mr.univ.soa.soap.EffectifsFaultInfo")
public class EffectifsException extends Exception {
    private final EffectifsFaultInfo info;

    public EffectifsException(String message, EffectifsFaultInfo info) {
        super(message);
        this.info = info;
    }

    public EffectifsException(String message, EffectifsFaultInfo info, Throwable cause) {
        super(message, cause);
        this.info = info;
    }

    public EffectifsFaultInfo getFaultInfo() {
        return info;
    }
}
