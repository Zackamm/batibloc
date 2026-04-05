package infrastructure;

import domaine.PlanPDF;
import domaine.VueMetier;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PDFLoader {

    public PlanPDF charger(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException("Le chemin du fichier PDF est invalide.");
        }

        File fichier = new File(chemin);
        if (!fichier.exists()) {
            throw new IllegalArgumentException("Le fichier PDF est introuvable : " + chemin);
        }

        if (!fichier.isFile()) {
            throw new IllegalArgumentException("Le chemin fourni ne correspond pas à un fichier.");
        }

        if (!chemin.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Le fichier sélectionné n'est pas un PDF.");
        }

        PlanPDF plan = new PlanPDF(chemin);

        try (PDDocument document = Loader.loadPDF(fichier)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int nombrePages = document.getNumberOfPages();

            for (int i = 0; i < nombrePages; i++) {
                BufferedImage imagePage = renderer.renderImageWithDPI(i, 120);
                BufferedImage miniature = creerMiniature(imagePage, 120, 160);

                VueMetier vue = new VueMetier(
                        "VUE-" + (i + 1),
                        "Page " + (i + 1),
                        i + 1,
                        imagePage.getWidth(),
                        imagePage.getHeight()
                );

                vue.setImageOriginale(imagePage);
                vue.setMiniature(miniature);
                plan.ajouterVue(vue);
            }

            if (nombrePages > 0) {
                BufferedImage premiere = renderer.renderImageWithDPI(0, 72);
                plan.setLargeurPouces(premiere.getWidth() / 72.0);
                plan.setHauteurPouces(premiere.getHeight() / 72.0);
            }

            return plan;
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du chargement du PDF : " + e.getMessage(), e);
        }
    }

    private BufferedImage creerMiniature(BufferedImage source, int largeurMax, int hauteurMax) {
        double ratioSource = (double) source.getWidth() / source.getHeight();
        double ratioCible = (double) largeurMax / hauteurMax;

        int largeurFinale;
        int hauteurFinale;

        if (ratioSource > ratioCible) {
            largeurFinale = largeurMax;
            hauteurFinale = (int) (largeurMax / ratioSource);
        } else {
            hauteurFinale = hauteurMax;
            largeurFinale = (int) (hauteurMax * ratioSource);
        }

        Image imageRedimensionnee = source.getScaledInstance(largeurFinale, hauteurFinale, Image.SCALE_SMOOTH);
        BufferedImage miniature = new BufferedImage(largeurFinale, hauteurFinale, BufferedImage.TYPE_INT_RGB);

        Graphics2D g2 = miniature.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, largeurFinale, hauteurFinale);
        g2.drawImage(imageRedimensionnee, 0, 0, null);
        g2.dispose();

        return miniature;
    }
}