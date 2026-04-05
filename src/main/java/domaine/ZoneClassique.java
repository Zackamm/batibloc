package domaine;

public class ZoneClassique extends Zone {

    public ZoneClassique(String id, String nom, int ordreProfondeur, Forme forme) {
        super(id, nom, ordreProfondeur, forme);
    }

    @Override
    public String toString() {
        return "ZoneClassique - " + getNom() + " (" + getId() + ")" + (isSelectionnee() ? " [sélectionnée]" : "");
    }
}