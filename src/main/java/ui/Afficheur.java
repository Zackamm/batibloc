package ui;

import domaine.Facade;
import domaine.PlanPDF;
import domaine.PlacementBloc;
import domaine.Point;
import dto.VueDTO;
import dto.ZoneDTO;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Locale;

public class Afficheur {

    private static final Color BLEU = new Color(37, 99, 235);
    private static final Color VERT = new Color(22, 163, 74);
    private static final Color ORANGE = new Color(234, 88, 12);
    private static final Color TEXTE_PRINCIPAL = new Color(15, 23, 42);

    private static final Color COULEUR_BLOC_COMPLET = new Color(59, 130, 246, 85);
    private static final Color COULEUR_BLOC_DECOUPE = new Color(245, 158, 11, 105);
    private static final Color COULEUR_BLOC_PERTE = new Color(239, 68, 68, 120);

    public void dessinerFond(Graphics g, int largeurPanel, int hauteurPanel) {
        Graphics2D g2 = (Graphics2D) g.create();

        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(248, 250, 252),
                0, hauteurPanel, new Color(226, 232, 240)
        );
        g2.setPaint(gradient);
        g2.fillRect(0, 0, largeurPanel, hauteurPanel);

        g2.setColor(new Color(226, 232, 240));
        for (int x = 0; x < largeurPanel; x += 32) {
            g2.drawLine(x, 0, x, hauteurPanel);
        }
        for (int y = 0; y < hauteurPanel; y += 32) {
            g2.drawLine(0, y, largeurPanel, y);
        }

        g2.dispose();
    }

    public void dessinerVue(Graphics g, VueDTO vue, int largeurPanel, int hauteurPanel, double facteurZoom) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (vue == null) {
            g2.setColor(TEXTE_PRINCIPAL);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22f));
            g2.drawString("Aucun projet ou vue chargé.", 40, 60);

            g2.setFont(g2.getFont().deriveFont(14f));
            g2.setColor(new Color(71, 85, 105));
            g2.drawString("Ouvre un PDF ou charge un projet sauvegardé pour commencer.", 40, 90);
            g2.dispose();
            return;
        }

        if (vue.getImageAffichee() != null) {
            int imgW = vue.getImageAffichee().getWidth();
            int imgH = vue.getImageAffichee().getHeight();

            g2.drawImage(vue.getImageAffichee(), 0, 0,
                    (int) Math.round(imgW * facteurZoom),
                    (int) Math.round(imgH * facteurZoom), null);

            dessinerOverlayInfos(g2, vue, 0, 0);
        }

        g2.dispose();
    }

    private void dessinerOverlayInfos(Graphics2D g2, VueDTO vue, int x, int y) {
        g2.setColor(new Color(15, 23, 42, 210));
        g2.fillRoundRect(x + 12, y + 12, 380, 34, 14, 14);

        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 13f));
        g2.drawString(vue.getNom() + " - page " + vue.getNumeroPage(), x + 24, y + 33);

        if (vue.isEchelleDefinie()) {
            g2.setColor(new Color(15, 23, 42, 210));
            g2.fillRoundRect(x + 12, y + 54, 170, 28, 12, 12);

            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
            g2.drawString("Échelle : " + vue.getEchelle(), x + 24, y + 73);
        }

        Color couleurStatut = vue.isPrete() ? VERT : ORANGE;
        int largeurBadge = vue.isPrete() ? 110 : 140;

        g2.setColor(couleurStatut);
        g2.fillRoundRect(x + 196, y + 54, largeurBadge, 28, 12, 12);

        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Statut : " + vue.getStatutTexte(), x + 208, y + 73);
    }

    public void dessinerZones(Graphics g, List<ZoneDTO> zones, double facteurZoom) {
        if (zones == null || zones.isEmpty()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (ZoneDTO zone : zones) {
            if (zone != null) {
                dessinerUneZone(g2, zone, facteurZoom, false);
            }
        }

        g2.dispose();
    }

    public void dessinerSelection(Graphics g, ZoneDTO zone, double facteurZoom) {
        if (zone == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dessinerUneZone(g2, zone, facteurZoom, true);

        int x = (int) Math.round(zone.getX() * facteurZoom);
        int y = (int) Math.round(zone.getY() * facteurZoom);

        g2.setColor(new Color(15, 23, 42, 220));
        g2.fillRoundRect(x, Math.max(10, y - 28), 220, 22, 10, 10);

        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Zone : " + zone.getNom(), x + 10, Math.max(25, y - 12));

        g2.dispose();
    }

    private void dessinerUneZone(Graphics2D g2, ZoneDTO zone, double facteurZoom, boolean selectionnee) {
        Shape forme = convertirZoneEnShape(zone, facteurZoom);
        if (forme == null) {
            return;
        }

        CouleursZone couleurs = obtenirCouleursZone(zone.getTypeZone());

        Color remplissage = selectionnee
                ? new Color(couleurs.remplissage.getRed(), couleurs.remplissage.getGreen(), couleurs.remplissage.getBlue(), 110)
                : couleurs.remplissage;

        Color contour = selectionnee ? BLEU : couleurs.contour;

        Stroke ancien = g2.getStroke();

        g2.setColor(remplissage);
        g2.fill(forme);

        g2.setColor(contour);
        g2.setStroke(new BasicStroke(selectionnee ? 2.8f : 1.8f));
        g2.draw(forme);

        g2.setStroke(ancien);
    }

    private Shape convertirZoneEnShape(ZoneDTO zone, double facteurZoom) {
        if (zone == null) {
            return null;
        }

        if ("RECTANGLE".equals(zone.getTypeForme())) {
            int x = (int) Math.round(zone.getX() * facteurZoom);
            int y = (int) Math.round(zone.getY() * facteurZoom);
            int w = (int) Math.round(zone.getLargeur() * facteurZoom);
            int h = (int) Math.round(zone.getHauteur() * facteurZoom);
            return new Rectangle(x, y, w, h);
        }

        List<Point> contour = zone.getContour();
        if (contour == null || contour.isEmpty()) {
            return null;
        }

        Path2D.Double path = new Path2D.Double();
        boolean premier = true;

        for (Point p : contour) {
            double px = p.getX() * facteurZoom;
            double py = p.getY() * facteurZoom;

            if (premier) {
                path.moveTo(px, py);
                premier = false;
            } else {
                path.lineTo(px, py);
            }
        }

        path.closePath();
        return path;
    }

    private CouleursZone obtenirCouleursZone(String typeZone) {
        if ("BLOC".equals(typeZone)) {
            return new CouleursZone(new Color(59, 130, 246, 55), new Color(37, 99, 235));
        }
        if ("CLASSIQUE".equals(typeZone)) {
            return new CouleursZone(new Color(34, 197, 94, 55), new Color(22, 163, 74));
        }
        if ("OUVERTURE".equals(typeZone)) {
            return new CouleursZone(new Color(249, 115, 22, 55), new Color(234, 88, 12));
        }
        return new CouleursZone(new Color(148, 163, 184, 55), new Color(100, 116, 139));
    }

    public void dessinerRectangleRognage(Graphics g, domaine.Rectangle rectangle, double facteurZoom) {
        if (rectangle == null || !rectangle.estValide()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        int x = (int) Math.round(rectangle.getX() * facteurZoom);
        int y = (int) Math.round(rectangle.getY() * facteurZoom);
        int w = (int) Math.round(rectangle.getLargeur() * facteurZoom);
        int h = (int) Math.round(rectangle.getHauteur() * facteurZoom);

        g2.setColor(new Color(37, 99, 235, 40));
        g2.fillRect(x, y, w, h);

        g2.setColor(new Color(37, 99, 235, 220));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRect(x, y, w, h);

        g2.dispose();
    }

    public void dessinerRectangleCreation(Graphics g, domaine.Rectangle rectangle, double facteurZoom, String typeZone, String formeZone) {
        if (rectangle == null || !rectangle.estValide()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        int x = (int) Math.round(rectangle.getX() * facteurZoom);
        int y = (int) Math.round(rectangle.getY() * facteurZoom);
        int w = (int) Math.round(rectangle.getLargeur() * facteurZoom);
        int h = (int) Math.round(rectangle.getHauteur() * facteurZoom);

        Shape shape;
        if ("Rectangle".equals(formeZone)) {
            shape = new Rectangle(x, y, w, h);
        } else if ("Triangle".equals(formeZone)) {
            Path2D.Double path = new Path2D.Double();
            path.moveTo(x, y + h);
            path.lineTo(x + (w / 2.0), y);
            path.lineTo(x + w, y + h);
            path.closePath();
            shape = path;
        } else {
            Path2D.Double path = new Path2D.Double();
            double margeHaut = w * 0.25;
            path.moveTo(x, y + h);
            path.lineTo(x + margeHaut, y);
            path.lineTo(x + w - margeHaut, y);
            path.lineTo(x + w, y + h);
            path.closePath();
            shape = path;
        }

        CouleursZone couleurs = obtenirCouleursZone(
                "Armatures en blocs".equals(typeZone) ? "BLOC" :
                "Armatures classiques".equals(typeZone) ? "CLASSIQUE" : "OUVERTURE"
        );

        g2.setColor(new Color(couleurs.remplissage.getRed(), couleurs.remplissage.getGreen(), couleurs.remplissage.getBlue(), 90));
        g2.fill(shape);

        g2.setColor(couleurs.contour);
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(shape);

        g2.dispose();
    }

    public void dessinerPlan(Graphics g, PlanPDF plan) {
    }

    public void dessinerFacade(Graphics g, Facade facade) {
    }

    public void dessinerBlocs(Graphics g, List<PlacementBloc> placements, List<ZoneDTO> zones, double facteurZoom) {
        if (placements == null || placements.isEmpty() || zones == null || zones.isEmpty()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (PlacementBloc bloc : placements) {
                if (bloc == null) {
                    continue;
                }

                ZoneDTO zoneAssociee = trouverZoneParId(zones, bloc.getIdZone());
                if (zoneAssociee == null) {
                    continue;
                }

                Shape formeZone = convertirZoneEnShape(zoneAssociee, facteurZoom);
                if (formeZone == null) {
                    continue;
                }

                double deltaX = zoneAssociee.getX() - bloc.getZoneXReference();
                double deltaY = zoneAssociee.getY() - bloc.getZoneYReference();

                int x = (int) Math.round((bloc.getX() + deltaX) * facteurZoom);
                int y = (int) Math.round((bloc.getY() + deltaY) * facteurZoom);
                int w = Math.max(1, (int) Math.round(bloc.getLongueur() * facteurZoom));
                int h = Math.max(1, (int) Math.round(bloc.getHauteur() * facteurZoom));

                Color remplissage;
                Color contour;

                if (bloc.isPerte()) {
                    remplissage = COULEUR_BLOC_PERTE;
                    contour = new Color(185, 28, 28);
                } else if (bloc.isDecoupe()) {
                    remplissage = COULEUR_BLOC_DECOUPE;
                    contour = new Color(180, 83, 9);
                } else {
                    remplissage = COULEUR_BLOC_COMPLET;
                    contour = new Color(29, 78, 216);
                }

                Shape ancienClip = g2.getClip();
                Stroke ancienTrait = g2.getStroke();

                g2.setClip(formeZone);

                g2.setColor(remplissage);
                g2.fillRoundRect(x, y, w, h, 6, 6);

                g2.setColor(contour);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(x, y, w, h, 6, 6);

                if (w >= 26 && h >= 14) {
                    g2.setFont(g2.getFont().deriveFont(Font.BOLD, 10f));
                    g2.setColor(new Color(15, 23, 42));

                    String etiquette;
                    if (bloc.isPerte()) {
                        etiquette = "Perte";
                    } else if (bloc.isDecoupe()) {
                        etiquette = String.format(Locale.US, "%.2f", bloc.getLongueur());
                    } else {
                        etiquette = "Bloc";
                    }

                    FontMetrics fm = g2.getFontMetrics();
                    int tx = x + Math.max(4, (w - fm.stringWidth(etiquette)) / 2);
                    int ty = y + Math.max(11, (h + fm.getAscent()) / 2 - 2);
                    g2.drawString(etiquette, tx, ty);
                }

                g2.setClip(ancienClip);
                g2.setStroke(ancienTrait);
            }
        } finally {
            g2.dispose();
        }
    }

    private ZoneDTO trouverZoneParId(List<ZoneDTO> zones, String idZone) {
        for (ZoneDTO zone : zones) {
            if (zone != null && zone.getId().equals(idZone)) {
                return zone;
            }
        }
        return null;
    }

    private static class CouleursZone {
        private final Color remplissage;
        private final Color contour;

        private CouleursZone(Color remplissage, Color contour) {
            this.remplissage = remplissage;
            this.contour = contour;
        }
    }
}