package domaine;

public class ZoneBloc extends Zone {

    public ZoneBloc(String id, String nom, int ordreProfondeur, Forme forme) {
        super(id, nom, ordreProfondeur, forme);
    }

    @Override
    public String toString() {
        return "ZoneBloc - " + getNom() + " (" + getId() + ")" + (isSelectionnee() ? " [sélectionnée]" : "");
    }
}