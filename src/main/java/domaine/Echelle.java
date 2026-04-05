package domaine;

public class Echelle {
    private final int numerateur;
    private final int denominateur;

    public Echelle(int numerateur, int denominateur) {
        if (numerateur <= 0 || denominateur <= 0) {
            throw new IllegalArgumentException("Les valeurs de l'échelle doivent être positives.");
        }
        this.numerateur = numerateur;
        this.denominateur = denominateur;
    }

    public int getNumerateur() {
        return numerateur;
    }

    public int getDenominateur() {
        return denominateur;
    }

    public double getRatio() {
        return (double) denominateur / numerateur;
    }

    public static Echelle fromString(String texte) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("L'échelle ne peut pas être vide.");
        }

        String valeur = texte.trim().replace(" ", "");
        String[] parties = valeur.split(":");

        if (parties.length != 2) {
            throw new IllegalArgumentException("Format invalide. Utilisez par exemple 1:100");
        }

        try {
            int num = Integer.parseInt(parties[0]);
            int den = Integer.parseInt(parties[1]);
            return new Echelle(num, den);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format invalide. Utilisez par exemple 1:100");
        }
    }

    @Override
    public String toString() {
        return numerateur + ":" + denominateur;
    }
}