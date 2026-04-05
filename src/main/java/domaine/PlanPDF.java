package domaine;

import java.util.ArrayList;
import java.util.List;

public class PlanPDF {
    private String cheminFichier;
    private double largeurPouces;
    private double hauteurPouces;
    private final List<VueMetier> vues;

    public PlanPDF(String cheminFichier) {
        this.cheminFichier = cheminFichier;
        this.vues = new ArrayList<>();
    }

    public void charger() {
        // Le vrai chargement détaillé sera fait par PDFLoader.
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public double getLargeurPouces() {
        return largeurPouces;
    }

    public double getHauteurPouces() {
        return hauteurPouces;
    }

    public void setLargeurPouces(double largeurPouces) {
        this.largeurPouces = largeurPouces;
    }

    public void setHauteurPouces(double hauteurPouces) {
        this.hauteurPouces = hauteurPouces;
    }

    public void ajouterVue(VueMetier vue) {
        if (vue != null) {
            vues.add(vue);
        }
    }

    public List<VueMetier> getVues() {
        return new ArrayList<>(vues);
    }

    public List<VueMetier> getVuesActives() {
        List<VueMetier> actives = new ArrayList<>();
        for (VueMetier vue : vues) {
            if (!vue.isSupprimee()) {
                actives.add(vue);
            }
        }
        return actives;
    }

    public VueMetier trouverVueParId(String idVue) {
        if (idVue == null) {
            return null;
        }

        for (VueMetier vue : vues) {
            if (idVue.equals(vue.getId())) {
                return vue;
            }
        }
        return null;
    }

    public VueMetier getPremiereVueActive() {
        for (VueMetier vue : vues) {
            if (!vue.isSupprimee()) {
                return vue;
            }
        }
        return null;
    }

    public boolean supprimerVue(String idVue) {
        VueMetier vue = trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee()) {
            return false;
        }
        vue.supprimer();
        return true;
    }

    public int supprimerVues(List<String> idsVues) {
        if (idsVues == null || idsVues.isEmpty()) {
            return 0;
        }

        int compteur = 0;
        for (String id : idsVues) {
            if (supprimerVue(id)) {
                compteur++;
            }
        }
        return compteur;
    }

    public boolean rognerVue(String idVue, Rectangle rectangle) {
        VueMetier vue = trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee() || rectangle == null || !rectangle.estValide()) {
            return false;
        }

        vue.appliquerRognage(rectangle);
        return true;
    }

    public boolean annulerRognageVue(String idVue) {
        VueMetier vue = trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee()) {
            return false;
        }

        vue.annulerRognage();
        return true;
    }

    public boolean definirEchelleVue(String idVue, Echelle echelle) {
        VueMetier vue = trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee() || echelle == null) {
            return false;
        }

        vue.setEchelle(echelle);
        return true;
    }

    public Echelle obtenirEchelleVue(String idVue) {
        VueMetier vue = trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee()) {
            return null;
        }
        return vue.getEchelle();
    }

    public boolean renommerVue(String idVue, String nouveauNom) {
        VueMetier vue = trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee() || nouveauNom == null || nouveauNom.isBlank()) {
            return false;
        }

        vue.setNom(nouveauNom.trim());
        return true;
    }
}