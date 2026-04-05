package domaine;

import java.io.Serializable;

public class PlacementBloc implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idZone;
    private final String nomZone;
    private final double x;
    private final double y;
    private final double longueur;
    private final double hauteur;
    private final boolean decoupe;
    private final boolean perte;
    private final String commentaire;

    private final double zoneXReference;
    private final double zoneYReference;

    public PlacementBloc(
            String idZone,
            String nomZone,
            double x,
            double y,
            double longueur,
            double hauteur,
            boolean decoupe,
            boolean perte,
            String commentaire,
            double zoneXReference,
            double zoneYReference
    ) {
        this.idZone = idZone;
        this.nomZone = nomZone;
        this.x = x;
        this.y = y;
        this.longueur = longueur;
        this.hauteur = hauteur;
        this.decoupe = decoupe;
        this.perte = perte;
        this.commentaire = commentaire;
        this.zoneXReference = zoneXReference;
        this.zoneYReference = zoneYReference;
    }

    public String getIdZone() {
        return idZone;
    }

    public String getNomZone() {
        return nomZone;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLongueur() {
        return longueur;
    }

    public double getHauteur() {
        return hauteur;
    }

    public boolean isDecoupe() {
        return decoupe;
    }

    public boolean isPerte() {
        return perte;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public double getZoneXReference() {
        return zoneXReference;
    }

    public double getZoneYReference() {
        return zoneYReference;
    }
}