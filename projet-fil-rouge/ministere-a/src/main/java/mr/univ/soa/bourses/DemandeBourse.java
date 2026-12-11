package mr.univ.soa.bourses;

public class DemandeBourse {
    public String id;
    public String refEtudiant;
    public String refSociale;
    public String statut;
    public int montantMRU;
    public String refEngagement;
    public String motif;

    public DemandeBourse() {}

    public DemandeBourse(String id, String refEtudiant, String refSociale, String statut,
                         int montantMRU, String refEngagement, String motif) {
        this.id = id;
        this.refEtudiant = refEtudiant;
        this.refSociale = refSociale;
        this.statut = statut;
        this.montantMRU = montantMRU;
        this.refEngagement = refEngagement;
        this.motif = motif;
    }
}
