package application;

import domaine.PlacementBloc;
import dto.VueDTO;
import dto.ZoneDTO;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class ServiceExportPNG {

    public void exporterVueEnPNG(
            VueDTO vue,
            List<ZoneDTO> zones,
            List<PlacementBloc> placements,
            String cheminFichier
    ) throws IOException {
        BufferedImage image = construireImageVue(vue, zones, placements);
        exporterImage(image, cheminFichier);
    }

    public void exporterProjetCompletEnPNG(List<BufferedImage> imagesVues, String cheminFichier) throws IOException {
        if (imagesVues == null || imagesVues.isEmpty()) {
            throw new IllegalArgumentException("Aucune image de vue à exporter.");
        }

        BufferedImage imageFusionnee = concatenerVerticalement(imagesVues);
        exporterImage(imageFusionnee, cheminFichier);
    }

    public BufferedImage construireImageVue(
            VueDTO vue,
            List<ZoneDTO> zones,
            List<PlacementBloc> placements
    ) {
        if (vue == null) {
            throw new IllegalArgumentException("La vue à exporter ne peut pas être nulle.");
        }

        BufferedImage fond = vue.getImageAffichee();
        if (fond == null) {
            throw new IllegalArgumentException("La vue ne contient aucune image de fond.");
        }

        BufferedImage image = new BufferedImage(
                fond.getWidth(),
                fond.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = image.createGraphics();
        try {
            activerQualite(g2);

            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, image.getWidth(), image.getHeight());

            g2.drawImage(fond, 0, 0, null);
            dessinerZones(g2, zones);
            dessinerBlocs(g2, placements);

        } finally {
            g2.dispose();
        }

        return image;
    }

    public BufferedImage concatenerVerticalement(List<BufferedImage> images) {
        if (images == null || images.isEmpty()) {
            throw new IllegalArgumentException("Aucune image à concaténer.");
        }

        int largeurMax = 0;
        int hauteurTotale = 0;

        for (BufferedImage image : images) {
            if (image == null) {
                continue;
            }
            largeurMax = Math.max(largeurMax, image.getWidth());
            hauteurTotale += image.getHeight();
        }

        if (largeurMax <= 0 || hauteurTotale <= 0) {
            throw new IllegalArgumentException("Les images à concaténer sont invalides.");
        }

        BufferedImage resultat = new BufferedImage(
                largeurMax,
                hauteurTotale,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = resultat.createGraphics();
        try {
            activerQualite(g2);

            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, largeurMax, hauteurTotale);

            int yCourant = 0;
            for (BufferedImage image : images) {
                if (image == null) {
                    continue;
                }

                g2.drawImage(image, 0, yCourant, null);
                yCourant += image.getHeight();
            }
        } finally {
            g2.dispose();
        }

        return resultat;
    }

    public void exporterImage(BufferedImage image, String cheminFichier) throws IOException {
        if (image == null) {
            throw new IllegalArgumentException("L'image à exporter ne peut pas être nulle.");
        }

        if (cheminFichier == null || cheminFichier.isBlank()) {
            throw new IllegalArgumentException("Le chemin du fichier PNG est invalide.");
        }

        File fichier = normaliserCheminPNG(cheminFichier);
        File parent = fichier.getParentFile();

        if (parent != null && !parent.exists()) {
            boolean cree = parent.mkdirs();
            if (!cree) {
                throw new IOException("Impossible de créer le dossier : " + parent.getAbsolutePath());
            }
        }

        boolean ok = ImageIO.write(image, "png", fichier);
        if (!ok) {
            throw new IOException("Échec de l'écriture du fichier PNG : " + fichier.getAbsolutePath());
        }
    }

    private File normaliserCheminPNG(String cheminFichier) {
        String chemin = cheminFichier.trim();
        if (!chemin.toLowerCase().endsWith(".png")) {
            chemin += ".png";
        }
        return new File(chemin);
    }

    private void dessinerZones(Graphics2D g2, List<ZoneDTO> zones) {
        if (zones == null || zones.isEmpty()) {
            return;
        }

        for (ZoneDTO zone : zones) {
            if (zone == null) {
                continue;
            }

            Shape shape = convertirZoneEnShape(zone);
            if (shape == null) {
                continue;
            }

            Color contour;
            Color remplissage;

            String type = zone.getTypeZone() != null ? zone.getTypeZone().toUpperCase() : "";

            if ("BLOC".equals(type)) {
                contour = new Color(37, 99, 235);
                remplissage = new Color(37, 99, 235, 70);
            } else if ("OUVERTURE".equals(type)) {
                contour = new Color(234, 88, 12);
                remplissage = new Color(234, 88, 12, 70);
            } else {
                contour = new Color(22, 163, 74);
                remplissage = new Color(22, 163, 74, 70);
            }

            g2.setColor(remplissage);
            g2.fill(shape);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(contour);
            g2.draw(shape);
        }
    }

    private void dessinerBlocs(Graphics2D g2, List<PlacementBloc> placements) {
        if (placements == null || placements.isEmpty()) {
            return;
        }

        for (PlacementBloc bloc : placements) {
            if (bloc == null) {
                continue;
            }

            int x = (int) Math.round(bloc.getX());
            int y = (int) Math.round(bloc.getY());
            int largeur = Math.max(1, (int) Math.round(bloc.getLongueur()));
            int hauteur = Math.max(1, (int) Math.round(bloc.getHauteur()));

            if (bloc.isPerte()) {
                g2.setColor(new Color(220, 38, 38, 90));
                g2.fillRect(x, y, largeur, hauteur);
                g2.setColor(new Color(153, 27, 27));
                g2.drawRect(x, y, largeur, hauteur);
            } else if (bloc.isDecoupe()) {
                g2.setColor(new Color(245, 158, 11, 90));
                g2.fillRect(x, y, largeur, hauteur);
                g2.setColor(new Color(180, 83, 9));
                g2.drawRect(x, y, largeur, hauteur);
            } else {
                g2.setColor(new Color(15, 23, 42, 45));
                g2.fillRect(x, y, largeur, hauteur);
                g2.setColor(new Color(15, 23, 42));
                g2.drawRect(x, y, largeur, hauteur);
            }
        }
    }

    private Shape convertirZoneEnShape(ZoneDTO zone) {
        List<domaine.Point> contour = zone.getContour();

        if (contour != null && !contour.isEmpty()) {
            Path2D.Double path = new Path2D.Double();
            domaine.Point premier = contour.get(0);
            path.moveTo(premier.getX(), premier.getY());

            for (int i = 1; i < contour.size(); i++) {
                domaine.Point p = contour.get(i);
                path.lineTo(p.getX(), p.getY());
            }

            path.closePath();
            return path;
        }

        if (zone.getLargeur() > 0 && zone.getHauteur() > 0) {
            return new Rectangle2D.Double(
                    zone.getX(),
                    zone.getY(),
                    zone.getLargeur(),
                    zone.getHauteur()
            );
        }

        return null;
    }

    private void activerQualite(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}