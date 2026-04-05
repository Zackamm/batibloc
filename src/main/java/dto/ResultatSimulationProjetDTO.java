package dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultatSimulationProjetDTO {

    private final int nombrePagesSimulees;
    private final int nombreZonesSimulees;
    private final int nombreBlocsComplets;
    private final int nombreBlocsDecoupes;
    private final int nombrePertes;
    private final int nombreBlocsAAcheter;
    private final double surfaceTotaleSimulee;
    private final double perimetreTotalSimule;
    private final double coutTotal;
    private final double tauxPerteGlobal;
    private final List<ResultatVueDTO> resultatsParVue;

    public ResultatSimulationProjetDTO(
            int nombrePagesSimulees,
            int nombreZonesSimulees,
            int nombreBlocsComplets,
            int nombreBlocsDecoupes,
            int nombrePertes,
            int nombreBlocsAAcheter,
            double surfaceTotaleSimulee,
            double perimetreTotalSimule,
            double coutTotal,
            double tauxPerteGlobal,
            List<ResultatVueDTO> resultatsParVue
    ) {
        this.nombrePagesSimulees = nombrePagesSimulees;
        this.nombreZonesSimulees = nombreZonesSimulees;
        this.nombreBlocsComplets = nombreBlocsComplets;
        this.nombreBlocsDecoupes = nombreBlocsDecoupes;
        this.nombrePertes = nombrePertes;
        this.nombreBlocsAAcheter = nombreBlocsAAcheter;
        this.surfaceTotaleSimulee = surfaceTotaleSimulee;
        this.perimetreTotalSimule = perimetreTotalSimule;
        this.coutTotal = coutTotal;
        this.tauxPerteGlobal = tauxPerteGlobal;
        this.resultatsParVue = resultatsParVue == null ? new ArrayList<>() : new ArrayList<>(resultatsParVue);
    }

    public int getNombrePagesSimulees() {
        return nombrePagesSimulees;
    }

    public int getNombreZonesSimulees() {
        return nombreZonesSimulees;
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

    public double getSurfaceTotaleSimulee() {
        return surfaceTotaleSimulee;
    }

    public double getPerimetreTotalSimule() {
        return perimetreTotalSimule;
    }

    public double getCoutTotal() {
        return coutTotal;
    }

    public double getTauxPerteGlobal() {
        return tauxPerteGlobal;
    }

    public List<ResultatVueDTO> getResultatsParVue() {
        return Collections.unmodifiableList(resultatsParVue);
    }
}