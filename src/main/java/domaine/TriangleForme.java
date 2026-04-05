package domaine;

import java.awt.geom.Path2D;
import java.util.List;

public class TriangleForme extends Forme {

    private Point p1;
    private Point p2;
    private Point p3;

    public TriangleForme(Point p1, Point p2, Point p3) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }

    public TriangleForme(double x, double y, double largeur, double hauteur) {
        this(
                new Point(x, y + hauteur),
                new Point(x + largeur / 2.0, y),
                new Point(x + largeur, y + hauteur)
        );
    }

    @Override
    public boolean contient(double x, double y) {
        return construirePath().contains(x, y);
    }

    @Override
    public List<Point> pointsContour() {
        return List.of(p1, p2, p3);
    }

    @Override
    public Rectangle boiteEnglobante() {
        double minX = Math.min(p1.getX(), Math.min(p2.getX(), p3.getX()));
        double minY = Math.min(p1.getY(), Math.min(p2.getY(), p3.getY()));
        double maxX = Math.max(p1.getX(), Math.max(p2.getX(), p3.getX()));
        double maxY = Math.max(p1.getY(), Math.max(p2.getY(), p3.getY()));

        return new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    public boolean deplacer(double dx, double dy) {
        p1.setX(p1.getX() + dx);
        p1.setY(p1.getY() + dy);

        p2.setX(p2.getX() + dx);
        p2.setY(p2.getY() + dy);

        p3.setX(p3.getX() + dx);
        p3.setY(p3.getY() + dy);

        return true;
    }

    public Point getP1() {
        return p1;
    }

    public Point getP2() {
        return p2;
    }

    public Point getP3() {
        return p3;
    }

    public void setPoints(Point p1, Point p2, Point p3) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }

    private Path2D construirePath() {
        Path2D path = new Path2D.Double();
        path.moveTo(p1.getX(), p1.getY());
        path.lineTo(p2.getX(), p2.getY());
        path.lineTo(p3.getX(), p3.getY());
        path.closePath();
        return path;
    }
}