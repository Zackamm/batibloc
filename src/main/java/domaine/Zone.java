package domaine;

public abstract class Zone {

    private final String id;
    private String nom;
    private boolean selectionnee;
    private int ordreProfondeur;
    private Forme forme;

    public Zone(String id, String nom, int ordreProfondeur, Forme forme) {
        this.id = id;
        this.nom = (nom == null || nom.isBlank()) ? id : nom.trim();
        this.ordreProfondeur = ordreProfondeur;
        this.forme = forme;
        this.selectionnee = false;
    }

    public boolean contient(double x, double y) {
        return forme != null && forme.contient(x, y);
    }

    public void selectionner() {
        this.selectionnee = true;
    }

    public void deselectionner() {
        this.selectionnee = false;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public boolean isSelectionnee() {
        return selectionnee;
    }

    public int getOrdreProfondeur() {
        return ordreProfondeur;
    }

    public Forme getForme() {
        return forme;
    }

    public void setNom(String nom) {
        if (nom != null && !nom.isBlank()) {
            this.nom = nom.trim();
        }
    }

    public void setOrdreProfondeur(int ordreProfondeur) {
        this.ordreProfondeur = ordreProfondeur;
    }

    public void setForme(Forme forme) {
        this.forme = forme;
    }

    @Override
    public String toString() {
        String nomAffiche = (nom == null || nom.isBlank()) ? id : nom;
        return nomAffiche + " (" + id + ")" + (selectionnee ? " [sélectionnée]" : "");
    }
}