package domaine;

public class Estimation {

    private String resume;
    private double coutTotal;
    private int nombreBlocs;

    public Estimation() {
        this("Aucune estimation", 0.0, 0);
    }

    public Estimation(String resume, double coutTotal, int nombreBlocs) {
        this.resume = resume;
        this.coutTotal = coutTotal;
        this.nombreBlocs = nombreBlocs;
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

    public void setResume(String resume) {
        this.resume = resume;
    }

    public void setCoutTotal(double coutTotal) {
        this.coutTotal = coutTotal;
    }

    public void setNombreBlocs(int nombreBlocs) {
        this.nombreBlocs = nombreBlocs;
    }

    @Override
    public String toString() {
        return "Estimation : " + resume +
                " | Coût total = " + coutTotal +
                " | Blocs = " + nombreBlocs;
    }
}