package dto;

import domaine.PlacementBloc;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultatZoneDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idZone;
    private final String nomZone;
    private final String typeZone;
    private final String typeForme;

    private final double x;
    private final double y;

    private final double dimension1;
    private final String labelDimension1;
    private final double dimension2;
    private final String labelDimension2;
    private final double dimension3;
    private final String labelDimension3;

    private final double surfaceApprox;
    private final double perimetre;
    private final double tauxPerte;

    private final int blocsComplets;
    private final int blocsDecoupes;
    private final int pertes;
    private final int blocsAAcheter;

    private final double cout;
    private final String resume;

    private final List<String> avertissements;
    private final List<PlacementBloc> placements;

    public ResultatZoneDTO(
            String idZone,
            String nomZone,
            String typeZone,
            String typeForme,
            double x,
            double y,
            double dimension1,
            String labelDimension1,
            double dimension2,
            String labelDimension2,
            double dimension3,
            String labelDimension3,
            double surfaceApprox,
            double perimetre,
            double tauxPerte,
            int blocsComplets,
            int blocsDecoupes,
            int pertes,
            int blocsAAcheter,
            double cout,
            String resume,
            List<String> avertissements,
            List<PlacementBloc> placements
    ) {
        this.idZone = idZone;
        this.nomZone = nomZone;
        this.typeZone = typeZone;
        this.typeForme = typeForme;
        this.x = x;
        this.y = y;
        this.dimension1 = dimension1;
        this.labelDimension1 = labelDimension1;
        this.dimension2 = dimension2;
        this.labelDimension2 = labelDimension2;
        this.dimension3 = dimension3;
        this.labelDimension3 = labelDimension3;
        this.surfaceApprox = surfaceApprox;
        this.perimetre = perimetre;
        this.tauxPerte = tauxPerte;
        this.blocsComplets = blocsComplets;
        this.blocsDecoupes = blocsDecoupes;
        this.pertes = pertes;
        this.blocsAAcheter = blocsAAcheter;
        this.cout = cout;
        this.resume = resume;
        this.avertissements = avertissements == null ? new ArrayList<>() : new ArrayList<>(avertissements);
        this.placements = placements == null ? new ArrayList<>() : new ArrayList<>(placements);
    }

    public String getIdZone() {
        return idZone;
    }

    public String getNomZone() {
        return nomZone;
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

    public double getDimension1() {
        return dimension1;
    }

    public String getLabelDimension1() {
        return labelDimension1;
    }

    public double getDimension2() {
        return dimension2;
    }

    public String getLabelDimension2() {
        return labelDimension2;
    }

    public double getDimension3() {
        return dimension3;
    }

    public String getLabelDimension3() {
        return labelDimension3;
    }

    public double getSurfaceApprox() {
        return surfaceApprox;
    }

    public double getPerimetre() {
        return perimetre;
    }

    public double getTauxPerte() {
        return tauxPerte;
    }

    public int getBlocsComplets() {
        return blocsComplets;
    }

    public int getBlocsDecoupes() {
        return blocsDecoupes;
    }

    public int getPertes() {
        return pertes;
    }

    public int getBlocsAAcheter() {
        return blocsAAcheter;
    }

    public double getCout() {
        return cout;
    }

    public String getResume() {
        return resume;
    }

    public List<String> getAvertissements() {
        return Collections.unmodifiableList(avertissements);
    }

    public List<PlacementBloc> getPlacements() {
        return Collections.unmodifiableList(placements);
    }
}