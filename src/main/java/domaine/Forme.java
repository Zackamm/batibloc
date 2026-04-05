package domaine;

import java.util.List;

public abstract class Forme {

    public abstract boolean contient(double x, double y);

    public boolean contient(Point point) {
        if (point == null) {
            return false;
        }
        return contient(point.getX(), point.getY());
    }

    public abstract List<Point> pointsContour();

    public abstract Rectangle boiteEnglobante();
}