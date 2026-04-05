package domaine;

public class Rectangle {
    private double x;
    private double y;
    private double largeur;
    private double hauteur;

    public Rectangle(double x, double y, double largeur, double hauteur) {
        this.x = x;
        this.y = y;
        this.largeur = Math.max(0, largeur);
        this.hauteur = Math.max(0, hauteur);
    }

    public static Rectangle depuisDeuxPoints(Point p1, Point p2) {
        if (p1 == null || p2 == null) {
            return new Rectangle(0, 0, 0, 0);
        }

        double xMin = Math.min(p1.getX(), p2.getX());
        double yMin = Math.min(p1.getY(), p2.getY());
        double largeur = Math.abs(p2.getX() - p1.getX());
        double hauteur = Math.abs(p2.getY() - p1.getY());

        return new Rectangle(xMin, yMin, largeur, hauteur);
    }

    public boolean contient(double px, double py) {
        return px >= x
                && px <= x + largeur
                && py >= y
                && py <= y + hauteur;
    }

    public boolean contient(Point p) {
        return p != null && contient(p.getX(), p.getY());
    }

    public boolean intersecte(Rectangle autre) {
        if (autre == null) {
            return false;
        }

        return this.x < autre.x + autre.largeur
                && this.x + this.largeur > autre.x
                && this.y < autre.y + autre.hauteur
                && this.y + this.hauteur > autre.y;
    }

    public Rectangle copier() {
        return new Rectangle(x, y, largeur, hauteur);
    }

    public boolean estValide() {
        return largeur > 0 && hauteur > 0;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }

    public double getXMax() {
        return x + largeur;
    }

    public double getYMax() {
        return y + hauteur;
    }

    public double getCentreX() {
        return x + largeur / 2.0;
    }

    public double getCentreY() {
        return y + hauteur / 2.0;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setLargeur(double largeur) {
        this.largeur = Math.max(0, largeur);
    }

    public void setHauteur(double hauteur) {
        this.hauteur = Math.max(0, hauteur);
    }

    public void deplacer(double deltaX, double deltaY) {
        this.x += deltaX;
        this.y += deltaY;
    }

    @Override
    public String toString() {
        return "Rectangle[x=" + x + ", y=" + y + ", largeur=" + largeur + ", hauteur=" + hauteur + "]";
    }
}