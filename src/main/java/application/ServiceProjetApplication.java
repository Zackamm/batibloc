package application;

import domaine.Batiment;
import domaine.Echelle;
import domaine.Forme;
import domaine.PlacementBloc;
import domaine.Point;
import domaine.Rectangle;
import domaine.RectangleForme;
import domaine.TriangleForme;
import domaine.TriangleTronqueForme;
import domaine.VueMetier;
import domaine.Zone;
import domaine.ZoneBloc;
import domaine.ZoneClassique;
import domaine.ZoneOuverture;
import dto.EstimationDTO;
import dto.ResultatSimulationProjetDTO;
import dto.ResultatVueDTO;
import dto.VueDTO;
import dto.ZoneDTO;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Stack;

public class ServiceProjetApplication {

    private Batiment batimentCourant;
    private VueMetier vueCourante;
    private Zone zoneSelectionnee;
    private EstimationDTO derniereEstimation;

    private double largeurBlocSimulation = 16.0;
    private double hauteurBlocSimulation = 8.0;
    private double prixBlocSimulation = 50.0;

    private int compteurZones = 1;

    private final ServiceChargementPlan svcChargement = new ServiceChargementPlan();
    private final ServiceSelectionZone svcSelection = new ServiceSelectionZone();
    private final ServiceEstimation svcEstimation = new ServiceEstimation();
    private final ServiceSauvegardeProjet svcSauvegardeProjet = new ServiceSauvegardeProjet();
    private final ServiceChargementProjet svcChargementProjet = new ServiceChargementProjet();
    private final ServiceExportPNG svcExportPNG = new ServiceExportPNG();

    private final Stack<OperationHistorique> historiqueAnnulation = new Stack<>();
    private final Stack<OperationHistorique> historiqueRetablissement = new Stack<>();

    private final LinkedHashMap<String, ResultatVueDTO> simulationsParVue = new LinkedHashMap<>();

    private static class OperationHistorique {
        private final Runnable annuler;
        private final Runnable retablir;

        public OperationHistorique(Runnable annuler, Runnable retablir) {
            this.annuler = annuler;
            this.retablir = retablir;
        }

        public void annuler() {
            annuler.run();
        }

        public void retablir() {
            retablir.run();
        }
    }

    private void enregistrerOperation(Runnable annuler, Runnable retablir) {
        historiqueAnnulation.push(new OperationHistorique(annuler, retablir));
        historiqueRetablissement.clear();
    }

    public void chargerProjet(String cheminPDF) {
        this.batimentCourant = svcChargement.chargerBatimentDepuisPDF(cheminPDF);
        this.zoneSelectionnee = null;
        this.derniereEstimation = null;
        this.historiqueAnnulation.clear();
        this.historiqueRetablissement.clear();
        this.simulationsParVue.clear();
        this.compteurZones = 1;

        if (batimentCourant != null && batimentCourant.getPlan() != null) {
            this.vueCourante = batimentCourant.getPlan().getPremiereVueActive();
        } else {
            this.vueCourante = null;
        }

        deselectionnerToutesLesZones();
    }

    public void chargerProjetSauvegarde(String cheminSauvegarde) throws Exception {
        ResultatChargementProjet resultat = svcChargementProjet.charger(cheminSauvegarde);

        this.batimentCourant = resultat.getBatiment();
        this.zoneSelectionnee = null;
        
        
        this.derniereEstimation = resultat.getDerniereEstimation();
        this.historiqueAnnulation.clear();
        this.historiqueRetablissement.clear();
        this.simulationsParVue.clear();
        this.simulationsParVue.putAll(resultat.getSimulationsParVue());
        this.compteurZones = 1;

        if (batimentCourant != null && batimentCourant.getPlan() != null) {
            if (resultat.getIdVueSelectionnee() != null) {
                VueMetier vue = batimentCourant.getPlan().trouverVueParId(resultat.getIdVueSelectionnee());
                if (vue != null && !vue.isSupprimee()) {
                    this.vueCourante = vue;
                } else {
                    this.vueCourante = batimentCourant.getPlan().getPremiereVueActive();
                }
            } else {
                this.vueCourante = batimentCourant.getPlan().getPremiereVueActive();
            }
        } else {
            this.vueCourante = null;
        }

        deselectionnerToutesLesZones();
    }

    public void sauvegarderProjet(String cheminFichier) throws Exception {
    svcSauvegardeProjet.sauvegarder(
            batimentCourant,
            getIdVueCourante(),
            cheminFichier,
            derniereEstimation,
            simulationsParVue
    );
}

    public void exporterVueCouranteEnPNG(String chemin) throws Exception {
        if (vueCourante == null) {
            throw new IllegalStateException("Aucune vue courante à exporter.");
        }

        VueDTO vueDTO = convertirVueEnDTO(vueCourante);
        if (vueDTO == null) {
            throw new IllegalStateException("Impossible de convertir la vue courante pour l'export.");
        }

        List<ZoneDTO> zonesDTO = vueDTO.getZones() != null ? vueDTO.getZones() : new ArrayList<>();
        List<PlacementBloc> placements = obtenirPlacementsVueCourante();

        svcExportPNG.exporterVueEnPNG(vueDTO, zonesDTO, placements, chemin);
    }

    public void exporterProjetCompletEnPNG(String chemin) throws Exception {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            throw new IllegalStateException("Aucun projet chargé.");
        }

        List<BufferedImage> images = new ArrayList<>();

        for (VueMetier vue : batimentCourant.getPlan().getVuesActives()) {
            VueDTO vueDTO = convertirVueEnDTO(vue);
            if (vueDTO == null || vueDTO.getImageAffichee() == null) {
                continue;
            }

            List<ZoneDTO> zonesDTO = vueDTO.getZones() != null ? vueDTO.getZones() : new ArrayList<>();

            List<PlacementBloc> placements = new ArrayList<>();
            if (vueCourante != null
                    && derniereEstimation != null
                    && vue.getId().equals(vueCourante.getId())) {
                placements = obtenirPlacementsVueCourante();
            }

            BufferedImage imageVue = svcExportPNG.construireImageVue(vueDTO, zonesDTO, placements);
            images.add(imageVue);
        }

        if (images.isEmpty()) {
            throw new IllegalStateException("Aucune vue exportable dans le projet.");
        }

        svcExportPNG.exporterProjetCompletEnPNG(images, chemin);
    }

    public List<PlacementBloc> obtenirPlacementsVueCourante() {
        if (vueCourante == null || derniereEstimation == null || derniereEstimation.getPlacements() == null) {
            return new ArrayList<>();
        }

        return new ArrayList<>(derniereEstimation.getPlacements());
    }

    public void choisirVue(String idVue) {
        if (batimentCourant == null || batimentCourant.getPlan() == null || idVue == null) {
            return;
        }

        VueMetier vue = batimentCourant.getPlan().trouverVueParId(idVue);
        if (vue != null && !vue.isSupprimee()) {
            this.vueCourante = vue;
            this.zoneSelectionnee = null;
            deselectionnerToutesLesZones();
        }
    }

    public List<VueDTO> obtenirVuesActives() {
        List<VueDTO> resultat = new ArrayList<>();

        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return resultat;
        }

        for (VueMetier vue : batimentCourant.getPlan().getVuesActives()) {
            resultat.add(convertirVueEnDTO(vue));
        }

        return resultat;
    }

    public VueDTO obtenirVueCourante() {
        return convertirVueEnDTO(vueCourante);
    }

    public ZoneDTO obtenirZoneSelectionnee() {
        return convertirZoneEnDTO(zoneSelectionnee);
    }

    public EstimationDTO obtenirDerniereEstimation() {
        return derniereEstimation;
    }

    public void cliquerDansPlan(double x, double y) {
        if (vueCourante == null) {
            return;
        }

        deselectionnerToutesLesZones();
        this.zoneSelectionnee = svcSelection.selectionnerZoneParPoint(vueCourante, x, y);

        if (zoneSelectionnee != null) {
            zoneSelectionnee.selectionner();
        }
    }

    public EstimationDTO demanderEstimation() {
        this.derniereEstimation = svcEstimation.estimerZoneSelectionnee(vueCourante);

        if (derniereEstimation != null
                && vueCourante != null
                && derniereEstimation.getResultatsParVue() != null
                && !derniereEstimation.getResultatsParVue().isEmpty()) {

            ResultatVueDTO resultatVue = derniereEstimation.getResultatsParVue().get(0);
            simulationsParVue.put(vueCourante.getId(), resultatVue);
        }

        return derniereEstimation;
    }

    public ResultatSimulationProjetDTO obtenirResultatSimulationProjet() {
        int pages = simulationsParVue.size();
        int zones = 0;
        int blocsComplets = 0;
        int blocsDecoupes = 0;
        int pertes = 0;
        int blocsAAcheter = 0;
        double surface = 0.0;
        double perimetre = 0.0;
        double cout = 0.0;

        List<ResultatVueDTO> vues = new ArrayList<>(simulationsParVue.values());

        for (ResultatVueDTO vue : vues) {
            zones += vue.getNombreZonesSimulees();
            blocsComplets += vue.getBlocsComplets();
            blocsDecoupes += vue.getBlocsDecoupes();
            pertes += vue.getPertes();
            blocsAAcheter += vue.getBlocsAAcheter();
            surface += vue.getSurfaceSimulee();
            perimetre += vue.getPerimetreSimule();
            cout += vue.getCout();
        }

        double tauxPerte = blocsAAcheter > 0 ? (pertes * 100.0) / blocsAAcheter : 0.0;

        return new ResultatSimulationProjetDTO(
                pages,
                zones,
                blocsComplets,
                blocsDecoupes,
                pertes,
                blocsAAcheter,
                surface,
                perimetre,
                cout,
                tauxPerte,
                vues
        );
    }

    public boolean aDesSimulationsProjet() {
        return !simulationsParVue.isEmpty();
    }

    public boolean supprimerVue(String idVue) {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return false;
        }

        VueMetier vue = batimentCourant.getPlan().trouverVueParId(idVue);
        if (vue == null || vue.isSupprimee()) {
            return false;
        }

        vue.supprimer();

        enregistrerOperation(
                vue::restaurer,
                vue::supprimer
        );

        simulationsParVue.remove(idVue);

        if (vueCourante != null && idVue.equals(vueCourante.getId())) {
            vueCourante = batimentCourant.getPlan().getPremiereVueActive();
            zoneSelectionnee = null;
            deselectionnerToutesLesZones();
        }

        return true;
    }

    public boolean rognerVueCourante(double x, double y, double largeur, double hauteur) {
        if (vueCourante == null || batimentCourant == null || batimentCourant.getPlan() == null) {
            return false;
        }

        Rectangle rectangle = new Rectangle(x, y, largeur, hauteur);
        if (!rectangle.estValide()) {
            return false;
        }

        VueMetier vueAvant = vueCourante;
        Rectangle ancienRognage = vueCourante.getZoneRognage() == null
                ? null
                : new Rectangle(
                        vueCourante.getZoneRognage().getX(),
                        vueCourante.getZoneRognage().getY(),
                        vueCourante.getZoneRognage().getLargeur(),
                        vueCourante.getZoneRognage().getHauteur()
                );

        Rectangle nouveauRognage = new Rectangle(
                rectangle.getX(),
                rectangle.getY(),
                rectangle.getLargeur(),
                rectangle.getHauteur()
        );

        boolean ok = batimentCourant.getPlan().rognerVue(vueCourante.getId(), rectangle);

        if (ok) {
            simulationsParVue.remove(vueCourante.getId());

            enregistrerOperation(
                    () -> {
                        if (ancienRognage == null) {
                            vueAvant.annulerRognage();
                        } else {
                            vueAvant.annulerRognage();
                            vueAvant.appliquerRognage(ancienRognage);
                        }
                    },
                    () -> {
                        vueAvant.annulerRognage();
                        vueAvant.appliquerRognage(nouveauRognage);
                    }
            );
        }

        return ok;
    }

    public boolean annulerRognageVueCourante() {
        if (vueCourante == null || batimentCourant == null || batimentCourant.getPlan() == null) {
            return false;
        }

        VueMetier vueAvant = vueCourante;
        Rectangle ancienRognage = vueCourante.getZoneRognage() == null
                ? null
                : new Rectangle(
                        vueCourante.getZoneRognage().getX(),
                        vueCourante.getZoneRognage().getY(),
                        vueCourante.getZoneRognage().getLargeur(),
                        vueCourante.getZoneRognage().getHauteur()
                );

        boolean ok = batimentCourant.getPlan().annulerRognageVue(vueCourante.getId());
        if (ok && ancienRognage != null) {
            simulationsParVue.remove(vueCourante.getId());

            enregistrerOperation(
                    () -> vueAvant.appliquerRognage(ancienRognage),
                    vueAvant::annulerRognage
            );
        }

        return ok;
    }

    public boolean definirEchelleVueCourante(String texteEchelle) {
        if (vueCourante == null || batimentCourant == null || batimentCourant.getPlan() == null) {
            return false;
        }

        VueMetier vueAvant = vueCourante;
        Echelle ancienneEchelle = vueCourante.getEchelle();
        Echelle nouvelleEchelle = Echelle.fromString(texteEchelle);

        boolean ok = batimentCourant.getPlan().definirEchelleVue(vueCourante.getId(), nouvelleEchelle);

        if (ok) {
            simulationsParVue.remove(vueCourante.getId());

            enregistrerOperation(
                    () -> vueAvant.setEchelle(ancienneEchelle),
                    () -> vueAvant.setEchelle(nouvelleEchelle)
            );
        }

        return ok;
    }

    public boolean renommerVueCourante(String nouveauNom) {
        if (vueCourante == null || batimentCourant == null || batimentCourant.getPlan() == null) {
            return false;
        }

        if (nouveauNom == null || nouveauNom.isBlank()) {
            return false;
        }

        VueMetier vueAvant = vueCourante;
        String ancienNom = vueCourante.getNom();
        String nomFinal = nouveauNom.trim();

        boolean ok = batimentCourant.getPlan().renommerVue(vueCourante.getId(), nomFinal);

        if (ok) {
            ResultatVueDTO simulationExistante = simulationsParVue.get(vueCourante.getId());
            if (simulationExistante != null) {
                ResultatVueDTO simulationRenommee = new ResultatVueDTO(
                        simulationExistante.getIdVue(),
                        nomFinal,
                        simulationExistante.getNumeroPage(),
                        simulationExistante.getNombreZonesSimulees(),
                        simulationExistante.getBlocsComplets(),
                        simulationExistante.getBlocsDecoupes(),
                        simulationExistante.getPertes(),
                        simulationExistante.getBlocsAAcheter(),
                        simulationExistante.getCout(),
                        simulationExistante.getSurfaceSimulee(),
                        simulationExistante.getPerimetreSimule(),
                        simulationExistante.getTauxPerte(),
                        simulationExistante.getAvertissements(),
                        simulationExistante.getResultatsZones()
                );
                simulationsParVue.put(vueCourante.getId(), simulationRenommee);
            }

            enregistrerOperation(
                    () -> vueAvant.setNom(ancienNom),
                    () -> vueAvant.setNom(nomFinal)
            );
        }

        return ok;
    }

    public boolean creerZoneDepuisMode(String mode, double x, double y, double largeur, double hauteur) {
        if (mode == null || largeur <= 0 || hauteur <= 0) {
            return false;
        }

        switch (mode) {
            case ui.JPanelPlan.MODE_CREATION_ZONE_BLOC:
                return creerZoneBlocRectangle(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_BLOC_TRIANGLE:
                return creerZoneBlocTriangle(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_BLOC_TRIANGLE_TRONQUE:
                return creerZoneBlocTriangleTronque(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_CLASSIQUE:
                return creerZoneClassiqueRectangle(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_CLASSIQUE_TRIANGLE:
                return creerZoneClassiqueTriangle(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_CLASSIQUE_TRIANGLE_TRONQUE:
                return creerZoneClassiqueTriangleTronque(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_OUVERTURE:
                return creerZoneOuvertureRectangle(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_OUVERTURE_TRIANGLE:
                return creerZoneOuvertureTriangle(x, y, largeur, hauteur);

            case ui.JPanelPlan.MODE_CREATION_ZONE_OUVERTURE_TRIANGLE_TRONQUE:
                return creerZoneOuvertureTriangleTronque(x, y, largeur, hauteur);

            default:
                return false;
        }
    }

    public boolean creerZoneBlocRectangle(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneBloc(
                prochainId("ZB"),
                "Zone bloc " + compteurZones,
                ordreProfondeurSuivant(),
                new RectangleForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneBlocTriangle(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneBloc(
                prochainId("ZBT"),
                "Zone bloc triangle " + compteurZones,
                ordreProfondeurSuivant(),
                new TriangleForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneBlocTriangleTronque(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneBloc(
                prochainId("ZBTT"),
                "Zone bloc triangle tronqué " + compteurZones,
                ordreProfondeurSuivant(),
                new TriangleTronqueForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneClassiqueRectangle(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneClassique(
                prochainId("ZC"),
                "Zone classique " + compteurZones,
                ordreProfondeurSuivant(),
                new RectangleForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneClassiqueTriangle(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneClassique(
                prochainId("ZCT"),
                "Zone classique triangle " + compteurZones,
                ordreProfondeurSuivant(),
                new TriangleForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneClassiqueTriangleTronque(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneClassique(
                prochainId("ZCTT"),
                "Zone classique triangle tronqué " + compteurZones,
                ordreProfondeurSuivant(),
                new TriangleTronqueForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneOuvertureRectangle(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneOuverture(
                prochainId("ZO"),
                "Ouverture " + compteurZones,
                ordreProfondeurSuivant(),
                new RectangleForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneOuvertureTriangle(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneOuverture(
                prochainId("ZOT"),
                "Ouverture triangle " + compteurZones,
                ordreProfondeurSuivant(),
                new TriangleForme(x, y, largeur, hauteur)
        ));
    }

    public boolean creerZoneOuvertureTriangleTronque(double x, double y, double largeur, double hauteur) {
        return ajouterNouvelleZone(new ZoneOuverture(
                prochainId("ZOTT"),
                "Ouverture triangle tronqué " + compteurZones,
                ordreProfondeurSuivant(),
                new TriangleTronqueForme(x, y, largeur, hauteur)
        ));
    }

    private boolean ajouterNouvelleZone(Zone zone) {
        if (vueCourante == null || zone == null) {
            return false;
        }

        final VueMetier vueCible = vueCourante;
        final int compteurAvant = compteurZones;

        vueCible.ajouterZone(zone);
        deselectionnerToutesLesZones();
        zone.selectionner();
        zoneSelectionnee = zone;
        compteurZones++;

        simulationsParVue.remove(vueCourante.getId());

        enregistrerOperation(
                () -> {
                    vueCible.supprimerZone(zone);
                    zoneSelectionnee = null;
                    compteurZones = compteurAvant;
                },
                () -> {
                    vueCible.ajouterZone(zone);
                    deselectionnerToutesLesZones();
                    zone.selectionner();
                    zoneSelectionnee = zone;
                    compteurZones = compteurAvant + 1;
                }
        );

        return true;
    }

    private void deselectionnerToutesLesZones() {
        if (vueCourante == null) {
            return;
        }
        for (Zone z : vueCourante.getZones()) {
            z.deselectionner();
        }
    }

    private String prochainId(String prefixe) {
        return prefixe + "-" + compteurZones;
    }

    private int ordreProfondeurSuivant() {
        if (vueCourante == null || vueCourante.getZones() == null) {
            return 0;
        }
        return vueCourante.getZones().size();
    }

    public boolean supprimerZoneSelectionnee() {
        if (vueCourante == null || zoneSelectionnee == null) {
            return false;
        }

        final VueMetier vueCible = vueCourante;
        final Zone zoneASupprimer = zoneSelectionnee;

        vueCible.supprimerZone(zoneASupprimer);
        zoneSelectionnee = null;
        deselectionnerToutesLesZones();

        simulationsParVue.remove(vueCourante.getId());

        enregistrerOperation(
                () -> {
                    vueCible.ajouterZone(zoneASupprimer);
                    deselectionnerToutesLesZones();
                    zoneASupprimer.selectionner();
                    zoneSelectionnee = zoneASupprimer;
                },
                () -> {
                    vueCible.supprimerZone(zoneASupprimer);
                    zoneSelectionnee = null;
                }
        );

        return true;
    }

    public boolean renommerZoneSelectionnee(String nouveauNom) {
        if (zoneSelectionnee == null || nouveauNom == null || nouveauNom.isBlank()) {
            return false;
        }

        String ancienNom = zoneSelectionnee.getNom();
        String nomFinal = nouveauNom.trim();
        Zone zoneCible = zoneSelectionnee;

        zoneCible.setNom(nomFinal);
        simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

        enregistrerOperation(
                () -> zoneCible.setNom(ancienNom),
                () -> zoneCible.setNom(nomFinal)
        );

        return true;
    }

    public boolean redimensionnerZoneSelectionnee(double largeur, double hauteur) {
        if (zoneSelectionnee == null || zoneSelectionnee.getForme() == null) {
            return false;
        }

        if (largeur <= 0 || hauteur <= 0) {
            return false;
        }

        Zone zoneCible = zoneSelectionnee;
        Forme ancienneForme = zoneCible.getForme();
        Rectangle boite = ancienneForme.boiteEnglobante();

        if (ancienneForme instanceof RectangleForme) {
            RectangleForme nouvelleForme = new RectangleForme(boite.getX(), boite.getY(), largeur, hauteur);
            zoneCible.setForme(nouvelleForme);
            simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

            enregistrerOperation(
                    () -> zoneCible.setForme(ancienneForme),
                    () -> zoneCible.setForme(nouvelleForme)
            );
            return true;
        }

        if (ancienneForme instanceof TriangleForme) {
            TriangleForme nouvelleForme = new TriangleForme(boite.getX(), boite.getY(), largeur, hauteur);
            zoneCible.setForme(nouvelleForme);
            simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

            enregistrerOperation(
                    () -> zoneCible.setForme(ancienneForme),
                    () -> zoneCible.setForme(nouvelleForme)
            );
            return true;
        }

        if (ancienneForme instanceof TriangleTronqueForme) {
            TriangleTronqueForme nouvelleForme = new TriangleTronqueForme(boite.getX(), boite.getY(), largeur, hauteur);
            zoneCible.setForme(nouvelleForme);
            simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

            enregistrerOperation(
                    () -> zoneCible.setForme(ancienneForme),
                    () -> zoneCible.setForme(nouvelleForme)
            );
            return true;
        }

        return false;
    }

    public boolean deplacerZoneSelectionnee(double deltaX, double deltaY) {
        if (zoneSelectionnee == null || zoneSelectionnee.getForme() == null) {
            return false;
        }

        if (deltaX == 0 && deltaY == 0) {
            return false;
        }

        Zone zoneCible = zoneSelectionnee;
        Forme ancienneForme = zoneCible.getForme();
        Rectangle boite = ancienneForme.boiteEnglobante();

        if (ancienneForme instanceof RectangleForme) {
            RectangleForme nouvelleForme = new RectangleForme(
                    boite.getX() + deltaX,
                    boite.getY() + deltaY,
                    boite.getLargeur(),
                    boite.getHauteur()
            );
            zoneCible.setForme(nouvelleForme);

            enregistrerOperation(
                    () -> zoneCible.setForme(ancienneForme),
                    () -> zoneCible.setForme(nouvelleForme)
            );
            return true;
        }

        if (ancienneForme instanceof TriangleForme) {
            TriangleForme t = (TriangleForme) ancienneForme;
            TriangleForme nouvelleForme = new TriangleForme(
                    new Point(t.getP1().getX() + deltaX, t.getP1().getY() + deltaY),
                    new Point(t.getP2().getX() + deltaX, t.getP2().getY() + deltaY),
                    new Point(t.getP3().getX() + deltaX, t.getP3().getY() + deltaY)
            );
            zoneCible.setForme(nouvelleForme);

            enregistrerOperation(
                    () -> zoneCible.setForme(ancienneForme),
                    () -> zoneCible.setForme(nouvelleForme)
            );
            return true;
        }

        if (ancienneForme instanceof TriangleTronqueForme) {
            TriangleTronqueForme t = (TriangleTronqueForme) ancienneForme;
            TriangleTronqueForme nouvelleForme = new TriangleTronqueForme(
                    new Point(t.getP1().getX() + deltaX, t.getP1().getY() + deltaY),
                    new Point(t.getP2().getX() + deltaX, t.getP2().getY() + deltaY),
                    new Point(t.getP3().getX() + deltaX, t.getP3().getY() + deltaY),
                    new Point(t.getP4().getX() + deltaX, t.getP4().getY() + deltaY)
            );
            zoneCible.setForme(nouvelleForme);

            enregistrerOperation(
                    () -> zoneCible.setForme(ancienneForme),
                    () -> zoneCible.setForme(nouvelleForme)
            );
            return true;
        }

        return false;
    }

    public boolean modifierZoneSelectionnee(String nouveauNom, double x, double y, double largeur, double hauteur) {
        if (zoneSelectionnee == null) {
            return false;
        }

        ZoneDTO zoneAvant = obtenirZoneSelectionnee();
        if (zoneAvant == null) {
            return false;
        }

        boolean okNom = true;
        if (nouveauNom != null && !nouveauNom.isBlank()) {
            okNom = renommerZoneSelectionnee(nouveauNom.trim());
        }

        boolean okDeplacement = true;
        double dx = x - zoneAvant.getX();
        double dy = y - zoneAvant.getY();
        if (dx != 0 || dy != 0) {
            okDeplacement = deplacerZoneSelectionnee(dx, dy);
        }

        boolean okRedimension = redimensionnerZoneSelectionnee(largeur, hauteur);

        return okNom && okDeplacement && okRedimension;
    }

    public boolean modifierZoneRectangleSelectionnee(String nom, double x, double y, double longueur, double largeur) {
        if (zoneSelectionnee == null || !(zoneSelectionnee.getForme() instanceof RectangleForme)) {
            return false;
        }

        if (longueur <= 0 || largeur <= 0) {
            return false;
        }

        Zone zoneCible = zoneSelectionnee;
        RectangleForme ancienneForme = (RectangleForme) zoneCible.getForme();
        Rectangle ancienneBoite = ancienneForme.getRectangle().copier();
        String ancienNom = zoneCible.getNom();
        String nomFinal = (nom == null || nom.isBlank()) ? ancienNom : nom.trim();

        RectangleForme nouvelleForme = new RectangleForme(x, y, longueur, largeur);
        zoneCible.setNom(nomFinal);
        zoneCible.setForme(nouvelleForme);
        simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

        enregistrerOperation(
                () -> {
                    zoneCible.setNom(ancienNom);
                    zoneCible.setForme(new RectangleForme(ancienneBoite));
                },
                () -> {
                    zoneCible.setNom(nomFinal);
                    zoneCible.setForme(new RectangleForme(x, y, longueur, largeur));
                }
        );

        return true;
    }

    public boolean modifierZoneTriangleSelectionnee(String nom, double x, double y, double base, double hauteur) {
        if (zoneSelectionnee == null || !(zoneSelectionnee.getForme() instanceof TriangleForme)) {
            return false;
        }

        if (base <= 0 || hauteur <= 0) {
            return false;
        }

        Zone zoneCible = zoneSelectionnee;
        TriangleForme ancienneForme = (TriangleForme) zoneCible.getForme();
        Point ancienneP1 = ancienneForme.getP1();
        Point ancienneP2 = ancienneForme.getP2();
        Point ancienneP3 = ancienneForme.getP3();
        String ancienNom = zoneCible.getNom();
        String nomFinal = (nom == null || nom.isBlank()) ? ancienNom : nom.trim();

        TriangleForme nouvelleForme = new TriangleForme(x, y, base, hauteur);
        zoneCible.setNom(nomFinal);
        zoneCible.setForme(nouvelleForme);
        simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

        enregistrerOperation(
                () -> {
                    zoneCible.setNom(ancienNom);
                    zoneCible.setForme(new TriangleForme(ancienneP1, ancienneP2, ancienneP3));
                },
                () -> {
                    zoneCible.setNom(nomFinal);
                    zoneCible.setForme(new TriangleForme(x, y, base, hauteur));
                }
        );

        return true;
    }

    public boolean modifierZoneTriangleTronqueSelectionnee(String nom, double x, double y, double grandeBase, double petiteBase, double hauteur) {
        if (zoneSelectionnee == null || !(zoneSelectionnee.getForme() instanceof TriangleTronqueForme)) {
            return false;
        }

        if (grandeBase <= 0 || petiteBase <= 0 || hauteur <= 0 || petiteBase > grandeBase) {
            return false;
        }

        Zone zoneCible = zoneSelectionnee;
        TriangleTronqueForme ancienneForme = (TriangleTronqueForme) zoneCible.getForme();

        Point ancienneP1 = ancienneForme.getP1();
        Point ancienneP2 = ancienneForme.getP2();
        Point ancienneP3 = ancienneForme.getP3();
        Point ancienneP4 = ancienneForme.getP4();

        String ancienNom = zoneCible.getNom();
        String nomFinal = (nom == null || nom.isBlank()) ? ancienNom : nom.trim();

        double marge = (grandeBase - petiteBase) / 2.0;

        TriangleTronqueForme nouvelleForme = new TriangleTronqueForme(
                new Point(x, y + hauteur),
                new Point(x + marge, y),
                new Point(x + marge + petiteBase, y),
                new Point(x + grandeBase, y + hauteur)
        );

        zoneCible.setNom(nomFinal);
        zoneCible.setForme(nouvelleForme);
        simulationsParVue.remove(vueCourante != null ? vueCourante.getId() : null);

        enregistrerOperation(
                () -> {
                    zoneCible.setNom(ancienNom);
                    zoneCible.setForme(new TriangleTronqueForme(ancienneP1, ancienneP2, ancienneP3, ancienneP4));
                },
                () -> {
                    double margeRedo = (grandeBase - petiteBase) / 2.0;
                    zoneCible.setNom(nomFinal);
                    zoneCible.setForme(
                            new TriangleTronqueForme(
                                    new Point(x, y + hauteur),
                                    new Point(x + margeRedo, y),
                                    new Point(x + margeRedo + petiteBase, y),
                                    new Point(x + grandeBase, y + hauteur)
                            )
                    );
                }
        );

        return true;
    }

    public boolean definirParametresSimulationBloc(double largeurBloc, double hauteurBloc, double prixBloc) {
        if (largeurBloc <= 0 || hauteurBloc <= 0 || prixBloc < 0) {
            return false;
        }

        this.largeurBlocSimulation = largeurBloc;
        this.hauteurBlocSimulation = hauteurBloc;
        this.prixBlocSimulation = prixBloc;

        if (vueCourante != null) {
            simulationsParVue.remove(vueCourante.getId());
        }
        return true;
    }

    public double getLargeurBlocSimulation() {
        return largeurBlocSimulation;
    }

    public double getHauteurBlocSimulation() {
        return hauteurBlocSimulation;
    }

    public double getPrixBlocSimulation() {
        return prixBlocSimulation;
    }

    public boolean annulerDerniereAction() {
        if (historiqueAnnulation.isEmpty()) {
            return false;
        }

        OperationHistorique operation = historiqueAnnulation.pop();
        operation.annuler();
        historiqueRetablissement.push(operation);

        if (vueCourante != null) {
            simulationsParVue.remove(vueCourante.getId());
        }
        return true;
    }

    public boolean retablirDerniereAction() {
        if (historiqueRetablissement.isEmpty()) {
            return false;
        }

        OperationHistorique operation = historiqueRetablissement.pop();
        operation.retablir();
        historiqueAnnulation.push(operation);

        if (vueCourante != null) {
            simulationsParVue.remove(vueCourante.getId());
        }
        return true;
    }

    public boolean peutAnnuler() {
        return !historiqueAnnulation.isEmpty();
    }

    public boolean peutRetablir() {
        return !historiqueRetablissement.isEmpty();
    }

    public boolean aUnProjetCharge() {
        return batimentCourant != null;
    }

    public String getNomProjet() {
        return batimentCourant == null ? "Aucun" : batimentCourant.getNom();
    }

    public String getIdVueCourante() {
        return vueCourante == null ? null : vueCourante.getId();
    }

    public String obtenirNomVueCourante() {
        return vueCourante == null ? "" : vueCourante.getNom();
    }

    public String obtenirEchelleVueCouranteTexte() {
        if (vueCourante == null || vueCourante.getEchelle() == null) {
            return "";
        }
        return vueCourante.getEchelle().toString();
    }

    public String getDescriptionVueCourante() {
        VueDTO dto = obtenirVueCourante();
        return dto == null ? "—" : dto.getDescription();
    }

    public String getDescriptionZoneSelectionnee() {
        ZoneDTO dto = obtenirZoneSelectionnee();
        return dto == null ? "—" : dto.getDescription();
    }

    public String getDescriptionDerniereEstimation() {
        EstimationDTO dto = obtenirDerniereEstimation();
        return dto == null ? "—" : dto.getDescription();
    }

    public int getNombreVuesActives() {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return 0;
        }
        return batimentCourant.getPlan().getVuesActives().size();
    }

    public int getNombreVuesRognees() {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return 0;
        }

        int compteur = 0;
        for (VueMetier vue : batimentCourant.getPlan().getVuesActives()) {
            if (vue.estRognee()) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getNombreVuesAvecEchelle() {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return 0;
        }

        int compteur = 0;
        for (VueMetier vue : batimentCourant.getPlan().getVuesActives()) {
            if (vue.aUneEchelle()) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getNombreVuesPretes() {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return 0;
        }

        int compteur = 0;
        for (VueMetier vue : batimentCourant.getPlan().getVuesActives()) {
            if (vue.estPrete()) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getPourcentageProgressionProjet() {
        int total = getNombreVuesActives();
        if (total <= 0) {
            return 0;
        }

        int pretes = getNombreVuesPretes();
        return (int) Math.round((pretes * 100.0) / total);
    }

    public String getTexteProgressionProjet() {
        return getNombreVuesPretes() + " vue(s) prête(s) sur " + getNombreVuesActives();
    }

    public String getMessageAideVueCourante() {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return "Commence par ouvrir un fichier PDF.";
        }

        if (vueCourante == null) {
            return "Sélectionne une vue dans la liste des miniatures.";
        }

        if (!vueCourante.estRognee()) {
            return "Cette vue n'est pas encore rognée. Prochaine étape : rogner la partie utile du plan.";
        }

        if (!vueCourante.aUneEchelle()) {
            return "Cette vue est rognée, mais l'échelle n'est pas définie. Prochaine étape : entrer l'échelle.";
        }

        if (vueCourante.estPrete()) {
            return "Cette vue est prête pour la suite du projet.";
        }

        return "Cette vue est incomplète. Vérifie le rognage et l'échelle.";
    }

    public String getProchaineEtapeVueCourante() {
        if (batimentCourant == null || batimentCourant.getPlan() == null) {
            return "Ouvrir un PDF";
        }

        if (vueCourante == null) {
            return "Choisir une vue";
        }

        if (!vueCourante.estRognee()) {
            return "Rogner la vue";
        }

        if (!vueCourante.aUneEchelle()) {
            return "Définir l'échelle";
        }

        if (vueCourante.estPrete()) {
            return "Vue prête";
        }

        return "Compléter la vue";
    }

    public String convertirCoordonneesEnPouces(double xPixels, double yPixels) {
        if (vueCourante == null || batimentCourant == null || batimentCourant.getPlan() == null) {
            return "Coordonnées : —";
        }

        double largeurPouces = batimentCourant.getPlan().getLargeurPouces();
        double hauteurPouces = batimentCourant.getPlan().getHauteurPouces();

        double largeurPixels = vueCourante.getLargeur();
        double hauteurPixels = vueCourante.getHauteur();

        if (largeurPixels <= 0 || hauteurPixels <= 0 || largeurPouces <= 0 || hauteurPouces <= 0) {
            return "Coordonnées : —";
        }

        double xPouces = xPixels * largeurPouces / largeurPixels;
        double yPouces = yPixels * hauteurPouces / hauteurPixels;

        return String.format("Coordonnées : %.2f po, %.2f po", xPouces, yPouces);
    }

    private VueDTO convertirVueEnDTO(VueMetier vue) {
        if (vue == null) {
            return null;
        }

        return new VueDTO(
                vue.getId(),
                vue.getNom(),
                vue.getNumeroPage(),
                vue.getLargeur(),
                vue.getHauteur(),
                vue.isSupprimee(),
                vue.estRognee(),
                vue.aUneEchelle(),
                vue.aUneEchelle() ? vue.getEchelle().toString() : "",
                vue.estPrete(),
                vue.getStatutTexte(),
                vue.toString(),
                vue.getMiniature(),
                vue.getImageAffichee(),
                convertirZones(vue.getZones())
        );
    }

    private List<ZoneDTO> convertirZones(List<Zone> zones) {
        List<ZoneDTO> resultat = new ArrayList<>();
        if (zones == null) {
            return resultat;
        }

        for (Zone zone : zones) {
            ZoneDTO dto = convertirZoneEnDTO(zone);
            if (dto != null) {
                resultat.add(dto);
            }
        }
        return resultat;
    }

    private ZoneDTO convertirZoneEnDTO(Zone zone) {
        if (zone == null || zone.getForme() == null || zone.getForme().boiteEnglobante() == null) {
            return null;
        }

        Rectangle rect = zone.getForme().boiteEnglobante();

        String typeZone;
        if (zone instanceof ZoneBloc) {
            typeZone = "BLOC";
        } else if (zone instanceof ZoneClassique) {
            typeZone = "CLASSIQUE";
        } else if (zone instanceof ZoneOuverture) {
            typeZone = "OUVERTURE";
        } else {
            typeZone = "INCONNU";
        }

        String typeForme;
        if (zone.getForme() instanceof RectangleForme) {
            typeForme = "RECTANGLE";
        } else if (zone.getForme() instanceof TriangleForme) {
            typeForme = "TRIANGLE";
        } else if (zone.getForme() instanceof TriangleTronqueForme) {
            typeForme = "TRIANGLE_TRONQUE";
        } else {
            typeForme = "INCONNUE";
        }

        List<Point> contour = zone.getForme().pointsContour();

        return new ZoneDTO(
                zone.getId(),
                zone.getNom(),
                zone.isSelectionnee(),
                typeZone,
                typeForme,
                rect.getX(),
                rect.getY(),
                rect.getLargeur(),
                rect.getHauteur(),
                contour,
                zone.toString()
        );
    }
    
    public void fermerProjet() {
    this.batimentCourant = null;
    this.vueCourante = null;
    this.zoneSelectionnee = null;
    this.derniereEstimation = null;
    this.simulationsParVue.clear();
    this.historiqueAnnulation.clear();
    this.historiqueRetablissement.clear();
    this.compteurZones = 1;
}
}