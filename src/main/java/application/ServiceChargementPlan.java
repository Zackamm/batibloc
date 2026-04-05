package application;

import domaine.Batiment;
import domaine.PlanPDF;
import infrastructure.BatimentFactory;
import infrastructure.PDFLoader;

public class ServiceChargementPlan {
    private final PDFLoader pdfLoader = new PDFLoader();
    private final BatimentFactory factory = new BatimentFactory();

    public Batiment chargerBatimentDepuisPDF(String chemin) {
        PlanPDF plan = chargerPlanPDF(chemin);
        return factory.creerDepuis(plan);
    }

    public PlanPDF chargerPlanPDF(String chemin) {
        return pdfLoader.charger(chemin);
    }
}