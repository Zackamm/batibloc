package dto;

import domaine.Point;
import java.util.List;

public class ZoneDTO {
    private final String id;
    private final String nom;
    private final boolean selectionnee;
    private final String typeZone;
    private final String typeForme;
    private final double x;
    private final double y;
    private final double largeur;
    private final double hauteur;
    private final List<Point> contour;
    private final String description;

    public ZoneDTO(
            String id,
            String nom,
            boolean selectionnee,
            String typeZone,
            String typeForme,
            double x,
            double y,
            double largeur,
            double hauteur,
            List<Point> contour,
            String description
    ) {
        this.id = id;
        this.nom = nom;
        this.selectionnee = selectionnee;
        this.typeZone = typeZone;
        this.typeForme = typeForme;
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.contour = contour;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public boolean isSelectionnee() {
        return selectionnee;
    }

    public String getTypeZone() {
        return typeZone;
    }

    public String getTypeForme() {
        return typeForme;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }

    public List<Point> getContour() {
        return contour;
    }

    public String getDescription() {
        return description;
    }
}