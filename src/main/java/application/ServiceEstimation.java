package application;

import domaine.PlacementBloc;
import domaine.Point;
import domaine.Rectangle;
import domaine.RectangleForme;
import domaine.TriangleForme;
import domaine.TriangleTronqueForme;
import domaine.VueMetier;
import domaine.Zone;
import domaine.ZoneBloc;
import domaine.ZoneOuverture;
import dto.EstimationDTO;
import dto.ResultatVueDTO;
import dto.ResultatZoneDTO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ServiceEstimation {

    private static final double LONGUEUR_BLOC_DEFAUT = 16.0;
    private static final double HAUTEUR_BLOC_DEFAUT = 8.0;
    private static final double PRIX_BLOC_DEFAUT = 50.0;
    private static final double LONGUEUR_MIN_SEGMENT = 6.0;

    /**
     * Tolérance de rapprochement pour considérer deux zones de blocs
     * comme faisant partie d’un même groupe logique.
     */
    private static final double TOLERANCE_FUSION = 0.5;

    /**
     * Stock global de retailles réutilisables pendant une simulation.
     * Il est partagé à l’échelle de toute la vue simulée.
     */
    private final List<RetailleStock> retaillesGlobales = new ArrayList<>();

    public EstimationDTO estimerZoneSelectionnee(VueMetier vue) {
        retaillesGlobales.clear();

        if (vue == null) {
            return EstimationDTO.vide(
                    "Aucune vue sélectionnée",
                    "Aucune vue sélectionnée"
            );
        }

        List<Zone> zones = vue.getZones();
        if (zones == null || zones.isEmpty()) {
            return EstimationDTO.vide(
                    "Aucune zone à simuler",
                    "La vue ne contient aucune zone."
            );
        }

        List<Zone> zonesBloc = new ArrayList<>();
        for (Zone zone : zones) {
            if (zone instanceof ZoneBloc) {
                zonesBloc.add(zone);
            }
        }

        if (zonesBloc.isEmpty()) {
            return EstimationDTO.vide(
                    "Aucune zone bloc sélectionnable",
                    "La vue contient des zones, mais aucune zone d’armature en blocs à simuler."
            );
        }

        List<List<Zone>> groupes = regrouperZonesBlocFusionnees(zonesBloc, TOLERANCE_FUSION);

        List<ResultatZoneDTO> resultatsZones = new ArrayList<>();
        List<String> avertissementsGlobaux = new ArrayList<>();
        List<PlacementBloc> placementsGlobaux = new ArrayList<>();

        int totalComplets = 0;
        int totalDecoupes = 0;
        int totalPertes = 0;
        int totalAcheter = 0;
        double coutTotal = 0.0;
        double surfaceTotale = 0.0;
        double perimetreTotal = 0.0;

        int indexGroupe = 1;

        for (List<Zone> groupe : groupes) {
            groupe.sort(Comparator
                    .comparingDouble((Zone z) -> z.getForme().boiteEnglobante().getY())
                    .thenComparingDouble(z -> z.getForme().boiteEnglobante().getX()));

            if (groupe.size() > 1) {
                avertissementsGlobaux.add(
                        "Fusion logique appliquée au groupe " + indexGroupe + " (" + groupe.size() + " zones bloc rapprochées)."
                );
            }

            for (Zone zone : groupe) {
                ResultatZoneDTO resultatZone = simulerZone(zone, vue);
                resultatsZones.add(resultatZone);

                totalComplets += resultatZone.getBlocsComplets();
                totalDecoupes += resultatZone.getBlocsDecoupes();
                totalPertes += resultatZone.getPertes();
                totalAcheter += resultatZone.getBlocsAAcheter();
                coutTotal += resultatZone.getCout();
                surfaceTotale += resultatZone.getSurfaceApprox();
                perimetreTotal += resultatZone.getPerimetre();

                avertissementsGlobaux.addAll(resultatZone.getAvertissements());

                if (resultatZone.getPlacements() != null) {
                    placementsGlobaux.addAll(resultatZone.getPlacements());
                }
            }

            indexGroupe++;
        }

        double tauxPerteGlobal = calculerTauxPerte(totalPertes, totalAcheter);

        ResultatVueDTO resultatVue = new ResultatVueDTO(
                vue.getId(),
                vue.getNom(),
                vue.getNumeroPage(),
                resultatsZones.size(),
                totalComplets,
                totalDecoupes,
                totalPertes,
                totalAcheter,
                coutTotal,
                surfaceTotale,
                perimetreTotal,
                tauxPerteGlobal,
                List.copyOf(avertissementsGlobaux),
                resultatsZones
        );

        String resume = String.format(
                Locale.US,
                "Simulation de %s : %d zone(s), %d bloc(s) à acheter, %.2f $",
                vue.getNom(),
                resultatsZones.size(),
                totalAcheter,
                coutTotal
        );

        String description = construireDescription(resultatVue, resultatsZones);

        return new EstimationDTO(
                resume,
                coutTotal,
                totalAcheter,
                totalComplets,
                totalDecoupes,
                totalPertes,
                totalAcheter,
                1,
                resultatsZones.size(),
                1,
                surfaceTotale,
                perimetreTotal,
                tauxPerteGlobal,
                description,
                List.copyOf(avertissementsGlobaux),
                List.of(resultatVue),
                resultatsZones,
                List.copyOf(placementsGlobaux)
        );
    }

    private ResultatZoneDTO simulerZone(Zone zone, VueMetier vue) {
        String typeForme = determinerTypeForme(zone);

        Rectangle boite = zone.getForme().boiteEnglobante();

        double x = boite.getX();
        double y = boite.getY();
        double largeur = boite.getLargeur();
        double hauteur = boite.getHauteur();

        double dimension1 = largeur;
        String label1 = "Longueur";
        double dimension2 = hauteur;
        String label2 = "Largeur";
        double dimension3 = 0.0;
        String label3 = "";

        if ("TRIANGLE".equals(typeForme)) {
            label1 = "Base";
            label2 = "Hauteur";
        } else if ("TRIANGLE_TRONQUE".equals(typeForme)) {
            label1 = "Grande base";
            label2 = "Petite base";
            label3 = "Hauteur";
            dimension1 = largeur;
            dimension2 = calculerPetiteBaseDepuisContour(zone);
            dimension3 = hauteur;
        }

        double surface = calculerSurfaceApprox(zone, largeur, hauteur);
        double perimetre = calculerPerimetreZone(zone);

        List<String> avertissements = new ArrayList<>();
        List<PlacementBloc> placements = new ArrayList<>();

        if (!vue.aUneEchelle()) {
            avertissements.add("Aucune échelle définie pour la vue. Calcul effectué sur les dimensions de travail actuelles.");
        }

        int ouverturesSuperposees = compterOuverturesSuperposees(vue, zone);
        if (ouverturesSuperposees > 0) {
            avertissements.add("Présence de " + ouverturesSuperposees + " ouverture(s) superposée(s) : soustraction géométrique avancée à compléter.");
        }

        double longueurBloc = LONGUEUR_BLOC_DEFAUT;
        double hauteurBloc = HAUTEUR_BLOC_DEFAUT;
        double prixBloc = PRIX_BLOC_DEFAUT;

        int rangees = (int) Math.floor(hauteur / hauteurBloc);
        double resteHauteur = hauteur - (rangees * hauteurBloc);

        if (zone.getForme() instanceof RectangleForme && resteHauteur > 0.0001) {
            avertissements.add("La hauteur de la zone rectangulaire ne contient pas un nombre entier de blocs. Ajustement recommandé.");
        }

        int blocsComplets = 0;
        int blocsDecoupes = 0;
        int pertes = 0;

        if (rangees <= 0) {
            avertissements.add("Zone trop petite pour contenir une rangée complète de blocs.");
        }

        for (int r = 0; r < rangees; r++) {
            double yBloc = y + r * hauteurBloc;
            double yMilieu = yBloc + hauteurBloc / 2.0;

            double[] intervalle = calculerIntervalleHorizontalDansZone(zone, yMilieu);
            if (intervalle == null) {
                continue;
            }

            double xMin = intervalle[0];
            double xMax = intervalle[1];
            double largeurDisponible = xMax - xMin;

            if (largeurDisponible < LONGUEUR_MIN_SEGMENT) {
                pertes++;
                avertissements.add("Rangée " + (r + 1) + " ignorée : largeur disponible inférieure à 6 pouces.");
                continue;
            }

            double xCourant = xMin;

            Double retailleDebut = consommerRetailleCompatible(LONGUEUR_MIN_SEGMENT, largeurDisponible);
            if (retailleDebut != null) {
                placements.add(new PlacementBloc(
                        zone.getId(),
                        zone.getNom(),
                        xCourant,
                        yBloc,
                        retailleDebut,
                        hauteurBloc,
                        true,
                        false,
                        "Retaille réutilisée en début de rangée",
                        x,
                        y
                ));
                blocsDecoupes++;
                xCourant += retailleDebut;
                largeurDisponible -= retailleDebut;
            }

            if (largeurDisponible < LONGUEUR_MIN_SEGMENT) {
                continue;
            }

            int completsRangee = (int) Math.floor(largeurDisponible / longueurBloc);
            double reste = largeurDisponible - (completsRangee * longueurBloc);

            for (int i = 0; i < completsRangee; i++) {
                placements.add(new PlacementBloc(
                        zone.getId(),
                        zone.getNom(),
                        xCourant + i * longueurBloc,
                        yBloc,
                        longueurBloc,
                        hauteurBloc,
                        false,
                        false,
                        "Bloc complet",
                        x,
                        y
                ));
            }

            blocsComplets += completsRangee;

            double xFinRangee = xCourant + completsRangee * longueurBloc;

            if (reste >= LONGUEUR_MIN_SEGMENT) {
                blocsDecoupes++;

                placements.add(new PlacementBloc(
                        zone.getId(),
                        zone.getNom(),
                        xFinRangee,
                        yBloc,
                        reste,
                        hauteurBloc,
                        true,
                        false,
                        "Bloc découpé de fin de rangée",
                        x,
                        y
                ));

                double retailleRestante = longueurBloc - reste;
                if (retailleRestante >= LONGUEUR_MIN_SEGMENT) {
                    ajouterRetaille(retailleRestante);
                } else if (retailleRestante > 0.0001) {
                    pertes++;
                }

            } else if (reste > 0.0001) {
                pertes++;

                placements.add(new PlacementBloc(
                        zone.getId(),
                        zone.getNom(),
                        xFinRangee,
                        yBloc,
                        reste,
                        hauteurBloc,
                        true,
                        true,
                        "Perte < 6 pouces",
                        x,
                        y
                ));
            }
        }

        int blocsAAcheter = blocsComplets + blocsDecoupes;
        double cout = blocsAAcheter * prixBloc;
        double tauxPerte = calculerTauxPerte(pertes, blocsAAcheter);

        String resume = String.format(
                Locale.US,
                "%s : %d bloc(s) complet(s), %d découpé(s), %d perte(s), %.2f $",
                zone.getNom(),
                blocsComplets,
                blocsDecoupes,
                pertes,
                cout
        );

        return new ResultatZoneDTO(
                zone.getId(),
                zone.getNom(),
                "BLOC",
                typeForme,
                x,
                y,
                dimension1,
                label1,
                dimension2,
                label2,
                dimension3,
                label3,
                surface,
                perimetre,
                tauxPerte,
                blocsComplets,
                blocsDecoupes,
                pertes,
                blocsAAcheter,
                cout,
                resume,
                avertissements,
                placements
        );
    }

    private Double consommerRetailleCompatible(double longueurMin, double longueurMax) {
        for (int i = 0; i < retaillesGlobales.size(); i++) {
            double longueur = retaillesGlobales.get(i).getLongueur();
            if (longueur >= longueurMin && longueur <= longueurMax) {
                retaillesGlobales.remove(i);
                return longueur;
            }
        }
        return null;
    }

    private void ajouterRetaille(double longueur) {
        if (longueur >= LONGUEUR_MIN_SEGMENT) {
            retaillesGlobales.add(new RetailleStock(longueur));
        }
    }

    private List<List<Zone>> regrouperZonesBlocFusionnees(List<Zone> zonesBloc, double tolerance) {
        List<List<Zone>> groupes = new ArrayList<>();

        for (Zone zone : zonesBloc) {
            List<List<Zone>> groupesCompatibles = new ArrayList<>();

            for (List<Zone> groupe : groupes) {
                if (groupeEstCompatible(zone, groupe, tolerance)) {
                    groupesCompatibles.add(groupe);
                }
            }

            if (groupesCompatibles.isEmpty()) {
                List<Zone> nouveauGroupe = new ArrayList<>();
                nouveauGroupe.add(zone);
                groupes.add(nouveauGroupe);
            } else {
                List<Zone> groupePrincipal = groupesCompatibles.get(0);
                groupePrincipal.add(zone);

                for (int i = 1; i < groupesCompatibles.size(); i++) {
                    List<Zone> autre = groupesCompatibles.get(i);
                    groupePrincipal.addAll(autre);
                    groupes.remove(autre);
                }
            }
        }

        return groupes;
    }

    private boolean groupeEstCompatible(Zone zone, List<Zone> groupe, double tolerance) {
        for (Zone existante : groupe) {
            if (zonesCompatiblesPourFusion(zone, existante, tolerance)) {
                return true;
            }
        }
        return false;
    }

    private boolean zonesCompatiblesPourFusion(Zone a, Zone b, double tolerance) {
        Rectangle ra = a.getForme().boiteEnglobante();
        Rectangle rb = b.getForme().boiteEnglobante();

        if (ra.intersecte(rb)) {
            return true;
        }

        boolean procheX =
                Math.abs((ra.getX() + ra.getLargeur()) - rb.getX()) <= tolerance
                        || Math.abs((rb.getX() + rb.getLargeur()) - ra.getX()) <= tolerance;

        boolean overlapY =
                !(ra.getY() + ra.getHauteur() < rb.getY()
                        || rb.getY() + rb.getHauteur() < ra.getY());

        boolean procheY =
                Math.abs((ra.getY() + ra.getHauteur()) - rb.getY()) <= tolerance
                        || Math.abs((rb.getY() + rb.getHauteur()) - ra.getY()) <= tolerance;

        boolean overlapX =
                !(ra.getX() + ra.getLargeur() < rb.getX()
                        || rb.getX() + rb.getLargeur() < ra.getX());

        return (procheX && overlapY) || (procheY && overlapX);
    }

    private String determinerTypeForme(Zone zone) {
        if (zone.getForme() instanceof RectangleForme) {
            return "RECTANGLE";
        }
        if (zone.getForme() instanceof TriangleForme) {
            return "TRIANGLE";
        }
        if (zone.getForme() instanceof TriangleTronqueForme) {
            return "TRIANGLE_TRONQUE";
        }
        return "INCONNUE";
    }

    private double calculerSurfaceApprox(Zone zone, double largeur, double hauteur) {
        if (zone.getForme() instanceof RectangleForme) {
            return largeur * hauteur;
        }
        if (zone.getForme() instanceof TriangleForme) {
            return (largeur * hauteur) / 2.0;
        }
        if (zone.getForme() instanceof TriangleTronqueForme) {
            double petiteBase = calculerPetiteBaseDepuisContour(zone);
            return ((largeur + petiteBase) * hauteur) / 2.0;
        }
        return largeur * hauteur;
    }

    private double calculerPetiteBaseDepuisContour(Zone zone) {
        List<Point> contour = zone.getForme().pointsContour();
        if (contour == null || contour.size() < 4) {
            return zone.getForme().boiteEnglobante().getLargeur() * 0.5;
        }

        Point p2 = contour.get(1);
        Point p3 = contour.get(2);
        return Math.abs(p3.getX() - p2.getX());
    }

    private double calculerPerimetreZone(Zone zone) {
        List<Point> contour = zone.getForme().pointsContour();
        if (contour == null || contour.size() < 2) {
            return 0.0;
        }

        double perimetre = 0.0;
        for (int i = 0; i < contour.size(); i++) {
            Point p1 = contour.get(i);
            Point p2 = contour.get((i + 1) % contour.size());

            double dx = p2.getX() - p1.getX();
            double dy = p2.getY() - p1.getY();
            perimetre += Math.hypot(dx, dy);
        }
        return perimetre;
    }

    private double calculerTauxPerte(int pertes, int blocsAAcheter) {
        if (blocsAAcheter <= 0) {
            return 0.0;
        }
        return (pertes * 100.0) / blocsAAcheter;
    }

    private double[] calculerIntervalleHorizontalDansZone(Zone zone, double yLigne) {
        if (zone == null || zone.getForme() == null) {
            return null;
        }

        if (zone.getForme() instanceof RectangleForme) {
            Rectangle boite = zone.getForme().boiteEnglobante();
            return new double[]{boite.getX(), boite.getX() + boite.getLargeur()};
        }

        List<Point> contour = zone.getForme().pointsContour();
        if (contour == null || contour.size() < 3) {
            return null;
        }

        List<Double> intersections = new ArrayList<>();

        for (int i = 0; i < contour.size(); i++) {
            Point p1 = contour.get(i);
            Point p2 = contour.get((i + 1) % contour.size());

            double y1 = p1.getY();
            double y2 = p2.getY();

            if (Math.abs(y2 - y1) < 1e-9) {
                continue;
            }

            boolean coupe = (yLigne >= Math.min(y1, y2) && yLigne < Math.max(y1, y2));

            if (coupe) {
                double t = (yLigne - y1) / (y2 - y1);
                double xIntersection = p1.getX() + t * (p2.getX() - p1.getX());
                intersections.add(xIntersection);
            }
        }

        if (intersections.size() < 2) {
            return null;
        }

        intersections.sort(Double::compareTo);

        double xMin = intersections.get(0);
        double xMax = intersections.get(intersections.size() - 1);

        if (xMax <= xMin) {
            return null;
        }

        return new double[]{xMin, xMax};
    }

    private int compterOuverturesSuperposees(VueMetier vue, Zone zoneBloc) {
        int compteur = 0;
        Rectangle boiteBloc = zoneBloc.getForme().boiteEnglobante();

        for (Zone zone : vue.getZones()) {
            if (zone instanceof ZoneOuverture) {
                Rectangle boiteOuverture = zone.getForme().boiteEnglobante();
                if (boiteBloc.intersecte(boiteOuverture)) {
                    compteur++;
                }
            }
        }

        return compteur;
    }

    private String construireDescription(ResultatVueDTO vue, List<ResultatZoneDTO> zones) {
        StringBuilder sb = new StringBuilder();

        sb.append("Résultats de simulation\n");
        sb.append("Vue : ").append(vue.getNomVue()).append(" (page ").append(vue.getNumeroPage()).append(")\n");
        sb.append("Zones simulées : ").append(vue.getNombreZonesSimulees()).append("\n");
        sb.append("Blocs complets : ").append(vue.getBlocsComplets()).append("\n");
        sb.append("Blocs découpés : ").append(vue.getBlocsDecoupes()).append("\n");
        sb.append("Pertes : ").append(vue.getPertes()).append("\n");
        sb.append("Blocs à acheter : ").append(vue.getBlocsAAcheter()).append("\n");
        sb.append(String.format(Locale.US, "Surface simulée : %.2f\n", vue.getSurfaceSimulee()));
        sb.append(String.format(Locale.US, "Périmètre simulé : %.2f\n", vue.getPerimetreSimule()));
        sb.append(String.format(Locale.US, "Taux de perte : %.2f %%\n", vue.getTauxPerte()));
        sb.append(String.format(Locale.US, "Coût estimé : %.2f $\n", vue.getCout()));

        if (!vue.getAvertissements().isEmpty()) {
            sb.append("\nAvertissements\n");
            for (String avertissement : vue.getAvertissements()) {
                sb.append("• ").append(avertissement).append("\n");
            }
        }

        sb.append("\nDétail par zone\n");
        for (ResultatZoneDTO zone : zones) {
            sb.append("- ").append(zone.getNomZone())
                    .append(" / ").append(zone.getTypeForme())
                    .append(String.format(Locale.US, " / surface=%.2f", zone.getSurfaceApprox()))
                    .append(String.format(Locale.US, " / périmètre=%.2f", zone.getPerimetre()))
                    .append(" / blocs=").append(zone.getBlocsAAcheter())
                    .append(String.format(Locale.US, " / coût=%.2f $\n", zone.getCout()));
        }

        return sb.toString();
    }
}