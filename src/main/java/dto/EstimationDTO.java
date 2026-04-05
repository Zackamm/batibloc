package dto;

import domaine.PlacementBloc;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EstimationDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String resume;
    private final double coutTotal;
    private final int nombreBlocs;

    private final int nombreBlocsComplets;
    private final int nombreBlocsDecoupes;
    private final int nombrePertes;
    private final int nombreBlocsAAcheter;

    private final int nombreVuesSimulees;
    private final int nombreZonesSimulees;
    private final int nombrePagesSimulees;

    private final double surfaceTotaleSimulee;
    private final double perimetreTotalSimule;
    private final double tauxPerte;

    private final String description;
    private final List<String> avertissements;
    private final List<ResultatVueDTO> resultatsParVue;
    private final List<ResultatZoneDTO> resultatsParZone;
    private final List<PlacementBloc> placements;

    public EstimationDTO(
            String resume,
            double coutTotal,
            int nombreBlocs,
            int nombreBlocsComplets,
            int nombreBlocsDecoupes,
            int nombrePertes,
            int nombreBlocsAAcheter,
            int nombreVuesSimulees,
            int nombreZonesSimulees,
            int nombrePagesSimulees,
            double surfaceTotaleSimulee,
            double perimetreTotalSimule,
            double tauxPerte,
            String description,
            List<String> avertissements,
            List<ResultatVueDTO> resultatsParVue,
            List<ResultatZoneDTO> resultatsParZone,
            List<PlacementBloc> placements
    ) {
        this.resume = resume;
        this.coutTotal = coutTotal;
        this.nombreBlocs = nombreBlocs;
        this.nombreBlocsComplets = nombreBlocsComplets;
        this.nombreBlocsDecoupes = nombreBlocsDecoupes;
        this.nombrePertes = nombrePertes;
        this.nombreBlocsAAcheter = nombreBlocsAAcheter;
        this.nombreVuesSimulees = nombreVuesSimulees;
        this.nombreZonesSimulees = nombreZonesSimulees;
        this.nombrePagesSimulees = nombrePagesSimulees;
        this.surfaceTotaleSimulee = surfaceTotaleSimulee;
        this.perimetreTotalSimule = perimetreTotalSimule;
        this.tauxPerte = tauxPerte;
        this.description = description;
        this.avertissements = avertissements == null ? new ArrayList<>() : new ArrayList<>(avertissements);
        this.resultatsParVue = resultatsParVue == null ? new ArrayList<>() : new ArrayList<>(resultatsParVue);
        this.resultatsParZone = resultatsParZone == null ? new ArrayList<>() : new ArrayList<>(resultatsParZone);
        this.placements = placements == null ? new ArrayList<>() : new ArrayList<>(placements);
    }

    public static EstimationDTO vide(String resume, String description) {
        return new EstimationDTO(
                resume,
                0.0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0.0,
                0.0,
                0.0,
                description,
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
    }

    public String getResume() {
        return resume;
    }

    public double getCoutTotal() {
        return coutTotal;
    }

    public int getNombreBlocs() {
        return nombreBlocs;
    }

    public int getNombreBlocsComplets() {
        return nombreBlocsComplets;
    }

    public int getNombreBlocsDecoupes() {
        return nombreBlocsDecoupes;
    }

    public int getNombrePertes() {
        return nombrePertes;
    }

    public int getNombreBlocsAAcheter() {
        return nombreBlocsAAcheter;
    }

    public int getNombreVuesSimulees() {
        return nombreVuesSimulees;
    }

    public int getNombreZonesSimulees() {
        return nombreZonesSimulees;
    }

    public int getNombrePagesSimulees() {
        return nombrePagesSimulees;
    }

    public double getSurfaceTotaleSimulee() {
        return surfaceTotaleSimulee;
    }

    public double getPerimetreTotalSimule() {
        return perimetreTotalSimule;
    }

    public double getTauxPerte() {
        return tauxPerte;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getAvertissements() {
        return Collections.unmodifiableList(avertissements);
    }

    public List<ResultatVueDTO> getResultatsParVue() {
        return Collections.unmodifiableList(resultatsParVue);
    }

    public List<ResultatZoneDTO> getResultatsParZone() {
        return Collections.unmodifiableList(resultatsParZone);
    }

    public List<PlacementBloc> getPlacements() {
        return Collections.unmodifiableList(placements);
    }
}