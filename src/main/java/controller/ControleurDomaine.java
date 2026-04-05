package controller;

import application.ServiceProjetApplication;
import domaine.PlacementBloc;
import dto.EstimationDTO;
import dto.ResultatSimulationProjetDTO;
import dto.VueDTO;
import dto.ZoneDTO;

import java.util.List;

public class ControleurDomaine {

    private final ServiceProjetApplication service = new ServiceProjetApplication();

    public void chargerProjet(String cheminPDF) {
        service.chargerProjet(cheminPDF);
    }

    public void chargerProjetSauvegarde(String chemin) throws Exception {
        service.chargerProjetSauvegarde(chemin);
    }

    public void sauvegarderProjet(String chemin) throws Exception {
        service.sauvegarderProjet(chemin);
    }

    public void exporterVueCouranteEnPNG(String chemin) throws Exception {
        service.exporterVueCouranteEnPNG(chemin);
    }

    public void exporterProjetCompletEnPNG(String chemin) throws Exception {
        service.exporterProjetCompletEnPNG(chemin);
    }

    public List<PlacementBloc> obtenirPlacementsVueCourante() {
        return service.obtenirPlacementsVueCourante();
    }

    public void choisirVue(String idVue) {
        service.choisirVue(idVue);
    }

    public List<VueDTO> obtenirVuesActives() {
        return service.obtenirVuesActives();
    }

    public VueDTO obtenirVueCourante() {
        return service.obtenirVueCourante();
    }

    public ZoneDTO obtenirZoneSelectionnee() {
        return service.obtenirZoneSelectionnee();
    }

    public EstimationDTO obtenirDerniereEstimation() {
        return service.obtenirDerniereEstimation();
    }

    public void cliquerDansPlan(double x, double y) {
        service.cliquerDansPlan(x, y);
    }

    public ZoneDTO selectionnerZone(double x, double y) {
        service.cliquerDansPlan(x, y);
        return service.obtenirZoneSelectionnee();
    }

    public EstimationDTO demanderEstimation() {
        return service.demanderEstimation();
    }

    public ResultatSimulationProjetDTO obtenirResultatSimulationProjet() {
        return service.obtenirResultatSimulationProjet();
    }

    public boolean aDesSimulationsProjet() {
        return service.aDesSimulationsProjet();
    }

    public boolean supprimerVue(String idVue) {
        return service.supprimerVue(idVue);
    }

    public boolean rognerVueCourante(double x, double y, double largeur, double hauteur) {
        return service.rognerVueCourante(x, y, largeur, hauteur);
    }

    public boolean annulerRognageVueCourante() {
        return service.annulerRognageVueCourante();
    }

    public boolean definirEchelleVueCourante(String texteEchelle) {
        return service.definirEchelleVueCourante(texteEchelle);
    }

    public boolean renommerVueCourante(String nouveauNom) {
        return service.renommerVueCourante(nouveauNom);
    }

    public boolean creerZoneDepuisMode(String mode, double x, double y, double largeur, double hauteur) {
        return service.creerZoneDepuisMode(mode, x, y, largeur, hauteur);
    }

    public boolean supprimerZoneSelectionnee() {
        return service.supprimerZoneSelectionnee();
    }

    public boolean renommerZoneSelectionnee(String nouveauNom) {
        return service.renommerZoneSelectionnee(nouveauNom);
    }

    public boolean redimensionnerZoneSelectionnee(double largeur, double hauteur) {
        return service.redimensionnerZoneSelectionnee(largeur, hauteur);
    }

    public boolean deplacerZoneSelectionnee(double deltaX, double deltaY) {
        return service.deplacerZoneSelectionnee(deltaX, deltaY);
    }

    public boolean modifierZoneSelectionnee(String nouveauNom, double x, double y, double largeur, double hauteur) {
        return service.modifierZoneSelectionnee(nouveauNom, x, y, largeur, hauteur);
    }

    public boolean modifierZoneRectangleSelectionnee(String nom, double x, double y, double longueur, double largeur) {
        return service.modifierZoneRectangleSelectionnee(nom, x, y, longueur, largeur);
    }

    public boolean modifierZoneTriangleSelectionnee(String nom, double x, double y, double base, double hauteur) {
        return service.modifierZoneTriangleSelectionnee(nom, x, y, base, hauteur);
    }

    public boolean modifierZoneTriangleTronqueSelectionnee(String nom, double x, double y, double grandeBase, double petiteBase, double hauteur) {
        return service.modifierZoneTriangleTronqueSelectionnee(nom, x, y, grandeBase, petiteBase, hauteur);
    }

    public boolean definirParametresSimulationBloc(double largeurBloc, double hauteurBloc, double prixBloc) {
        return service.definirParametresSimulationBloc(largeurBloc, hauteurBloc, prixBloc);
    }

    public double getLargeurBlocSimulation() {
        return service.getLargeurBlocSimulation();
    }

    public double getHauteurBlocSimulation() {
        return service.getHauteurBlocSimulation();
    }

    public double getPrixBlocSimulation() {
        return service.getPrixBlocSimulation();
    }

    public boolean annulerDerniereAction() {
        return service.annulerDerniereAction();
    }

    public boolean retablirDerniereAction() {
        return service.retablirDerniereAction();
    }

    public boolean peutAnnuler() {
        return service.peutAnnuler();
    }

    public boolean peutRetablir() {
        return service.peutRetablir();
    }

    public boolean aUnProjetCharge() {
        return service.aUnProjetCharge();
    }

    public String getNomProjet() {
        return service.getNomProjet();
    }

    public String getIdVueCourante() {
        return service.getIdVueCourante();
    }

    public String obtenirNomVueCourante() {
        return service.obtenirNomVueCourante();
    }

    public String obtenirEchelleVueCouranteTexte() {
        return service.obtenirEchelleVueCouranteTexte();
    }

    public String getDescriptionVueCourante() {
        return service.getDescriptionVueCourante();
    }

    public String getDescriptionZoneSelectionnee() {
        return service.getDescriptionZoneSelectionnee();
    }

    public String getDescriptionDerniereEstimation() {
        return service.getDescriptionDerniereEstimation();
    }

    public int getNombreVuesActives() {
        return service.getNombreVuesActives();
    }

    public int getNombreVuesRognees() {
        return service.getNombreVuesRognees();
    }

    public int getNombreVuesAvecEchelle() {
        return service.getNombreVuesAvecEchelle();
    }

    public int getNombreVuesPretes() {
        return service.getNombreVuesPretes();
    }

    public int getPourcentageProgressionProjet() {
        return service.getPourcentageProgressionProjet();
    }

    public String getTexteProgressionProjet() {
        return service.getTexteProgressionProjet();
    }

    public String getMessageAideVueCourante() {
        return service.getMessageAideVueCourante();
    }

    public String getProchaineEtapeVueCourante() {
        return service.getProchaineEtapeVueCourante();
    }

    public String convertirCoordonneesEnPouces(double xPixels, double yPixels) {
        return service.convertirCoordonneesEnPouces(xPixels, yPixels);
    }
    
    public void fermerProjet() {
    service.fermerProjet();
}
}