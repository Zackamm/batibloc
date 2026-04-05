package dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultatVueDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idVue;
    private final String nomVue;
    private final int numeroPage;

    private final int nombreZonesSimulees;
    private final int blocsComplets;
    private final int blocsDecoupes;
    private final int pertes;
    private final int blocsAAcheter;

    private final double cout;
    private final double surfaceSimulee;
    private final double perimetreSimule;
    private final double tauxPerte;

    private final List<String> avertissements;
    private final List<ResultatZoneDTO> resultatsZones;

    public ResultatVueDTO(
            String idVue,
            String nomVue,
            int numeroPage,
            int nombreZonesSimulees,
            int blocsComplets,
            int blocsDecoupes,
            int pertes,
            int blocsAAcheter,
            double cout,
            double surfaceSimulee,
            double perimetreSimule,
            double tauxPerte,
            List<String> avertissements,
            List<ResultatZoneDTO> resultatsZones
    ) {
        this.idVue = idVue;
        this.nomVue = nomVue;
        this.numeroPage = numeroPage;
        this.nombreZonesSimulees = nombreZonesSimulees;
        this.blocsComplets = blocsComplets;
        this.blocsDecoupes = blocsDecoupes;
        this.pertes = pertes;
        this.blocsAAcheter = blocsAAcheter;
        this.cout = cout;
        this.surfaceSimulee = surfaceSimulee;
        this.perimetreSimule = perimetreSimule;
        this.tauxPerte = tauxPerte;
        this.avertissements = avertissements == null ? new ArrayList<>() : new ArrayList<>(avertissements);
        this.resultatsZones = resultatsZones == null ? new ArrayList<>() : new ArrayList<>(resultatsZones);
    }

    public String getIdVue() {
        return idVue;
    }

    public String getNomVue() {
        return nomVue;
    }

    public int getNumeroPage() {
        return numeroPage;
    }

    public int getNombreZonesSimulees() {
        return nombreZonesSimulees;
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

    public double getSurfaceSimulee() {
        return surfaceSimulee;
    }

    public double getPerimetreSimule() {
        return perimetreSimule;
    }

    public double getTauxPerte() {
        return tauxPerte;
    }

    public List<String> getAvertissements() {
        return Collections.unmodifiableList(avertissements);
    }

    public List<ResultatZoneDTO> getResultatsZones() {
        return Collections.unmodifiableList(resultatsZones);
    }
}