package application;

import domaine.Batiment;
import dto.EstimationDTO;
import dto.ResultatVueDTO;

import java.util.LinkedHashMap;

public class ResultatChargementProjet {
    private final Batiment batiment;
    private final String idVueSelectionnee;
    private final EstimationDTO derniereEstimation;
    private final LinkedHashMap<String, ResultatVueDTO> simulationsParVue;

    public ResultatChargementProjet(
            Batiment batiment,
            String idVueSelectionnee,
            EstimationDTO derniereEstimation,
            LinkedHashMap<String, ResultatVueDTO> simulationsParVue
    ) {
        this.batiment = batiment;
        this.idVueSelectionnee = idVueSelectionnee;
        this.derniereEstimation = derniereEstimation;
        this.simulationsParVue = simulationsParVue == null ? new LinkedHashMap<>() : new LinkedHashMap<>(simulationsParVue);
    }

    public Batiment getBatiment() {
        return batiment;
    }

    public String getIdVueSelectionnee() {
        return idVueSelectionnee;
    }

    public EstimationDTO getDerniereEstimation() {
        return derniereEstimation;
    }

    public LinkedHashMap<String, ResultatVueDTO> getSimulationsParVue() {
        return new LinkedHashMap<>(simulationsParVue);
    }
}