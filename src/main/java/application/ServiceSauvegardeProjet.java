package application;

import domaine.Batiment;
import domaine.PlanPDF;
import domaine.Rectangle;
import domaine.VueMetier;
import dto.EstimationDTO;
import dto.ResultatVueDTO;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.LinkedHashMap;

public class ServiceSauvegardeProjet {

    public void sauvegarder(
            Batiment batiment,
            String idVueSelectionnee,
            String cheminFichier,
            EstimationDTO derniereEstimation,
            LinkedHashMap<String, ResultatVueDTO> simulationsParVue
    ) throws IOException {
        if (batiment == null || batiment.getPlan() == null) {
            throw new IllegalStateException("Aucun projet chargé à sauvegarder.");
        }

        PlanPDF plan = batiment.getPlan();
        if (plan.getCheminFichier() == null || plan.getCheminFichier().isBlank()) {
            throw new IllegalStateException("Le chemin du PDF source est introuvable.");
        }

        ProjetSauvegarde sauvegarde = new ProjetSauvegarde();
        sauvegarde.setCheminPdf(plan.getCheminFichier());
        sauvegarde.setIdVueSelectionnee(idVueSelectionnee);
        sauvegarde.setDerniereEstimation(derniereEstimation);
        sauvegarde.setSimulationsParVue(
                simulationsParVue == null ? new LinkedHashMap<>() : new LinkedHashMap<>(simulationsParVue)
        );

        for (VueMetier vue : plan.getVues()) {
            VueSauvegardee vueSauvegardee = new VueSauvegardee();
            vueSauvegardee.setId(vue.getId());
            vueSauvegardee.setNom(vue.getNom());
            vueSauvegardee.setSupprimee(vue.isSupprimee());
            vueSauvegardee.setEchelleTexte(vue.aUneEchelle() ? vue.getEchelle().toString() : "");

            Rectangle rognage = vue.getZoneRognage();
            if (rognage != null && rognage.estValide()) {
                vueSauvegardee.setRognee(true);
                vueSauvegardee.setRognageX(rognage.getX());
                vueSauvegardee.setRognageY(rognage.getY());
                vueSauvegardee.setRognageLargeur(rognage.getLargeur());
                vueSauvegardee.setRognageHauteur(rognage.getHauteur());
            } else {
                vueSauvegardee.setRognee(false);
            }

            sauvegarde.getVues().add(vueSauvegardee);
        }

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(cheminFichier))) {
            out.writeObject(sauvegarde);
        }
    }
}