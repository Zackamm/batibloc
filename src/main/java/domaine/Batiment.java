package domaine;

public class Batiment {
    private String id;
    private String nom;
    private PlanPDF plan;
    private Facade facade;

    public Batiment(String id, String nom, PlanPDF plan) {
        this.id = id;
        this.nom = nom;
        this.plan = plan;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public PlanPDF getPlan() {
        return plan;
    }

    public Facade getFacade() {
        return facade;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPlan(PlanPDF plan) {
        this.plan = plan;
    }

    public void setFacade(Facade facade) {
        this.facade = facade;
    }

    @Override
    public String toString() {
        return "Batiment{id='" + id + "', nom='" + nom + "'}";
    }
}