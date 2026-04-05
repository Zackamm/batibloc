package application;

import java.io.Serializable;

public class VueSauvegardee implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    private boolean supprimee;

    private boolean rognee;
    private double rognageX;
    private double rognageY;
    private double rognageLargeur;
    private double rognageHauteur;

    private String echelleTexte;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public boolean isSupprimee() {
        return supprimee;
    }

    public void setSupprimee(boolean supprimee) {
        this.supprimee = supprimee;
    }

    public boolean isRognee() {
        return rognee;
    }

    public void setRognee(boolean rognee) {
        this.rognee = rognee;
    }

    public double getRognageX() {
        return rognageX;
    }

    public void setRognageX(double rognageX) {
        this.rognageX = rognageX;
    }

    public double getRognageY() {
        return rognageY;
    }

    public void setRognageY(double rognageY) {
        this.rognageY = rognageY;
    }

    public double getRognageLargeur() {
        return rognageLargeur;
    }

    public void setRognageLargeur(double rognageLargeur) {
        this.rognageLargeur = rognageLargeur;
    }

    public double getRognageHauteur() {
        return rognageHauteur;
    }

    public void setRognageHauteur(double rognageHauteur) {
        this.rognageHauteur = rognageHauteur;
    }

    public String getEchelleTexte() {
        return echelleTexte;
    }

    public void setEchelleTexte(String echelleTexte) {
        this.echelleTexte = echelleTexte;
    }
}