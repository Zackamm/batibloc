package application;

import dto.EstimationDTO;
import dto.ResultatVueDTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ProjetSauvegarde implements Serializable {
    private static final long serialVersionUID = 1L;

    private String cheminPdf;
    private String idVueSelectionnee;
    private List<VueSauvegardee> vues = new ArrayList<>();

    private EstimationDTO derniereEstimation;
    private LinkedHashMap<String, ResultatVueDTO> simulationsParVue = new LinkedHashMap<>();

    public String getCheminPdf() {
        return cheminPdf;
    }

    public void setCheminPdf(String cheminPdf) {
        this.cheminPdf = cheminPdf;
    }

    public String getIdVueSelectionnee() {
        return idVueSelectionnee;
    }

    public void setIdVueSelectionnee(String idVueSelectionnee) {
        this.idVueSelectionnee = idVueSelectionnee;
    }

    public List<VueSauvegardee> getVues() {
        return vues;
    }

    public void setVues(List<VueSauvegardee> vues) {
        this.vues = vues == null ? new ArrayList<>() : vues;
    }

    public EstimationDTO getDerniereEstimation() {
        return derniereEstimation;
    }

    public void setDerniereEstimation(EstimationDTO derniereEstimation) {
        this.derniereEstimation = derniereEstimation;
    }

    public LinkedHashMap<String, ResultatVueDTO> getSimulationsParVue() {
        return simulationsParVue;
    }

    public void setSimulationsParVue(LinkedHashMap<String, ResultatVueDTO> simulationsParVue) {
        this.simulationsParVue =
                simulationsParVue == null ? new LinkedHashMap<>() : new LinkedHashMap<>(simulationsParVue);
    }
}