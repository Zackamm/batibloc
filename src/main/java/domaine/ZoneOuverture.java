package domaine;

public class ZoneOuverture extends Zone {

    public ZoneOuverture(String id, String nom, int ordreProfondeur, Forme forme) {
        super(id, nom, ordreProfondeur, forme);
    }

    @Override
    public String toString() {
        return "ZoneOuverture - " + getNom() + " (" + getId() + ")" + (isSelectionnee() ? " [sélectionnée]" : "");
    }
}