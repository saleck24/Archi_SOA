package mr.univ.soa.soap;

import jakarta.jws.WebService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.xml.ws.BindingType;
import jakarta.xml.ws.soap.SOAPBinding;

@WebService(name = "EffectifsPortType",
            serviceName = "EffectifsService",
            portName = "EffectifsPort",
            targetNamespace = "urn:universite:effectifs")
@BindingType(SOAPBinding.SOAP12HTTP_BINDING)
public class EffectifsService {
    private final EffectifsDepot depot = new EffectifsDepot();

    @WebMethod(action = "urn:universite:effectifs:effectif")
    @WebResult(name = "nombreInscrits", targetNamespace = "")
    public int effectif(
            @WebParam(name = "filiere", targetNamespace = "") String filiere,
            @WebParam(name = "annee", targetNamespace = "") String annee)
            throws EffectifsException {
        if (filiere == null || !filiere.matches("[LM][1-3]-[A-Z]{2,6}")
                || annee == null || !annee.matches("20[0-9]{2}-20[0-9]{2}")) {
            throw new EffectifsException("Parametres invalides",
                    new EffectifsFaultInfo("ERR-400"));
        }
        int debut = Integer.parseInt(annee.substring(0, 4));
        int fin = Integer.parseInt(annee.substring(5));
        if (fin != debut + 1) {
            throw new EffectifsException("Annee incoherente",
                    new EffectifsFaultInfo("ERR-400"));
        }
        Integer total = depot.compter(filiere, annee);
        if (total == null) {
            throw new EffectifsException("Effectifs non disponibles",
                    new EffectifsFaultInfo("ERR-404"));
        }
        return total;
    }
}
