package application;

import domaine.Batiment;
import domaine.Echelle;
import domaine.Rectangle;
import domaine.VueMetier;
import dto.EstimationDTO;
import dto.ResultatVueDTO;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.LinkedHashMap;

public class ServiceChargementProjet {

    private final ServiceChargementPlan serviceChargementPlan = new ServiceChargementPlan();

    public ResultatChargementProjet charger(String cheminSauvegarde) throws Exception {
        ProjetSauvegarde sauvegarde;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(cheminSauvegarde))) {
            Object objet = in.readObject();
            if (!(objet instanceof ProjetSauvegarde)) {
                throw new IllegalStateException("Le fichier de sauvegarde est invalide.");
            }
            sauvegarde = (ProjetSauvegarde) objet;
        }

        if (sauvegarde.getCheminPdf() == null || sauvegarde.getCheminPdf().isBlank()) {
            throw new IllegalStateException("Le chemin du PDF source est absent dans la sauvegarde.");
        }

        File pdf = new File(sauvegarde.getCheminPdf());
        if (!pdf.exists()) {
            throw new IllegalStateException("Le PDF source n'existe plus : " + sauvegarde.getCheminPdf());
        }

        Batiment batiment = serviceChargementPlan.chargerBatimentDepuisPDF(sauvegarde.getCheminPdf());

        if (batiment == null || batiment.getPlan() == null) {
            throw new IllegalStateException("Impossible de recharger le PDF source.");
        }

        for (VueSauvegardee vueSauvegardee : sauvegarde.getVues()) {
            VueMetier vue = batiment.getPlan().trouverVueParId(vueSauvegardee.getId());
            if (vue == null) {
                continue;
            }

            vue.setNom(vueSauvegardee.getNom());

            if (vueSauvegardee.isSupprimee()) {
                vue.supprimer();
            } else {
                vue.restaurer();
            }

            if (vueSauvegardee.getEchelleTexte() != null && !vueSauvegardee.getEchelleTexte().isBlank()) {
                vue.setEchelle(Echelle.fromString(vueSauvegardee.getEchelleTexte()));
            } else {
                vue.setEchelle(null);
            }

            vue.annulerRognage();
            if (vueSauvegardee.isRognee()) {
                Rectangle rectangle = new Rectangle(
                        vueSauvegardee.getRognageX(),
                        vueSauvegardee.getRognageY(),
                        vueSauvegardee.getRognageLargeur(),
                        vueSauvegardee.getRognageHauteur()
                );
                vue.appliquerRognage(rectangle);
            }
        }

        EstimationDTO derniereEstimation = sauvegarde.getDerniereEstimation();
        LinkedHashMap<String, ResultatVueDTO> simulationsParVue =
                sauvegarde.getSimulationsParVue() == null
                        ? new LinkedHashMap<>()
                        : new LinkedHashMap<>(sauvegarde.getSimulationsParVue());

        return new ResultatChargementProjet(
                batiment,
                sauvegarde.getIdVueSelectionnee(),
                derniereEstimation,
                simulationsParVue
        );
    }
}