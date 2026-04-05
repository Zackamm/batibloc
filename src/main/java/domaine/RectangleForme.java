package domaine;

import java.util.List;

public class RectangleForme extends Forme {

    private Rectangle rectangle;

    public RectangleForme(double x, double y, double largeur, double hauteur) {
        this.rectangle = new Rectangle(x, y, largeur, hauteur);
    }

    public RectangleForme(Rectangle rectangle) {
        if (rectangle == null) {
            throw new IllegalArgumentException("Le rectangle ne peut pas être nul.");
        }
        this.rectangle = rectangle.copier();
    }

    @Override
    public boolean contient(double x, double y) {
        return rectangle.contient(x, y);
    }

    @Override
    public List<Point> pointsContour() {
        double x = rectangle.getX();
        double y = rectangle.getY();
        double l = rectangle.getLargeur();
        double h = rectangle.getHauteur();

        return List.of(
                new Point(x, y),
                new Point(x + l, y),
                new Point(x + l, y + h),
                new Point(x, y + h)
        );
    }

    @Override
    public Rectangle boiteEnglobante() {
        return rectangle.copier();
    }

    public boolean deplacer(double deltaX, double deltaY) {
        rectangle.setX(rectangle.getX() + deltaX);
        rectangle.setY(rectangle.getY() + deltaY);
        return true;
    }

    public boolean redimensionner(double nouvelleLargeur, double nouvelleHauteur) {
        if (nouvelleLargeur <= 0 || nouvelleHauteur <= 0) {
            return false;
        }
        rectangle.setLargeur(nouvelleLargeur);
        rectangle.setHauteur(nouvelleHauteur);
        return true;
    }

    public Rectangle getRectangle() {
        return rectangle.copier();
    }

    public void setRectangle(Rectangle rectangle) {
        if (rectangle == null) {
            throw new IllegalArgumentException("Le rectangle ne peut pas être nul.");
        }
        this.rectangle = rectangle.copier();
    }

    @Override
    public String toString() {
        return "RectangleForme{" + rectangle + "}";
    }
}