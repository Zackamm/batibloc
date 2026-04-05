package dto;

import java.awt.image.BufferedImage;
import java.util.List;

public class VueDTO {

    private final String id;
    private final String nom;
    private final int numeroPage;
    private final double largeur;
    private final double hauteur;
    private final boolean supprimee;
    private final boolean rognee;
    private final boolean echelleDefinie;
    private final String echelle;
    private final boolean prete;
    private final String statutTexte;
    private final String description;
    private final BufferedImage miniature;
    private final BufferedImage imageAffichee;

    // ✅ NOUVEAU : zones DTO
    private final List<ZoneDTO> zones;

    public VueDTO(
            String id,
            String nom,
            int numeroPage,
            double largeur,
            double hauteur,
            boolean supprimee,
            boolean rognee,
            boolean echelleDefinie,
            String echelle,
            boolean prete,
            String statutTexte,
            String description,
            BufferedImage miniature,
            BufferedImage imageAffichee,
            List<ZoneDTO> zones   // ✅ ajouté
    ) {
        this.id = id;
        this.nom = nom;
        this.numeroPage = numeroPage;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.supprimee = supprimee;
        this.rognee = rognee;
        this.echelleDefinie = echelleDefinie;
        this.echelle = echelle;
        this.prete = prete;
        this.statutTexte = statutTexte;
        this.description = description;
        this.miniature = miniature;
        this.imageAffichee = imageAffichee;
        this.zones = zones; // ✅ important
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public int getNumeroPage() { return numeroPage; }
    public double getLargeur() { return largeur; }
    public double getHauteur() { return hauteur; }
    public boolean isSupprimee() { return supprimee; }
    public boolean isRognee() { return rognee; }
    public boolean isEchelleDefinie() { return echelleDefinie; }
    public String getEchelle() { return echelle; }
    public boolean isPrete() { return prete; }
    public String getStatutTexte() { return statutTexte; }
    public String getDescription() { return description; }
    public BufferedImage getMiniature() { return miniature; }
    public BufferedImage getImageAffichee() { return imageAffichee; }

    // ✅ GETTER ESSENTIEL
    public List<ZoneDTO> getZones() {
        return zones;
    }

    @Override
    public String toString() {
        return nom + " (page " + numeroPage + ") - " + statutTexte;
    }
}