package infrastructure;

import domaine.Batiment;
import domaine.PlanPDF;

public class BatimentFactory {
    public Batiment creerDepuis(PlanPDF plan) {
        return new Batiment("B1", "Batiment", plan);
    }
}