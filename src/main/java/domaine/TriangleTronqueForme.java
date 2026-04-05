package domaine;

import java.awt.geom.Path2D;
import java.util.List;

public class TriangleTronqueForme extends Forme {

    private Point p1; // bas gauche
    private Point p2; // haut gauche
    private Point p3; // haut droit
    private Point p4; // bas droit

    public TriangleTronqueForme(Point p1, Point p2, Point p3, Point p4) {
        this.p1 = copierPoint(p1);
        this.p2 = copierPoint(p2);
        this.p3 = copierPoint(p3);
        this.p4 = copierPoint(p4);
    }

    public TriangleTronqueForme(double x, double y, double largeur, double hauteur) {
        double margeHaut = largeur * 0.25;

        this.p1 = new Point(x, y + hauteur);
        this.p2 = new Point(x + margeHaut, y);
        this.p3 = new Point(x + largeur - margeHaut, y);
        this.p4 = new Point(x + largeur, y + hauteur);
    }

    @Override
    public boolean contient(double x, double y) {
        return construirePath().contains(x, y);
    }

    @Override
    public List<Point> pointsContour() {
        return List.of(
                copierPoint(p1),
                copierPoint(p2),
                copierPoint(p3),
                copierPoint(p4)
        );
    }

    @Override
    public Rectangle boiteEnglobante() {
        double minX = Math.min(Math.min(p1.getX(), p2.getX()), Math.min(p3.getX(), p4.getX()));
        double minY = Math.min(Math.min(p1.getY(), p2.getY()), Math.min(p3.getY(), p4.getY()));
        double maxX = Math.max(Math.max(p1.getX(), p2.getX()), Math.max(p3.getX(), p4.getX()));
        double maxY = Math.max(Math.max(p1.getY(), p2.getY()), Math.max(p3.getY(), p4.getY()));

        return new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    public boolean deplacer(double dx, double dy) {
        p1.setX(p1.getX() + dx);
        p1.setY(p1.getY() + dy);

        p2.setX(p2.getX() + dx);
        p2.setY(p2.getY() + dy);

        p3.setX(p3.getX() + dx);
        p3.setY(p3.getY() + dy);

        p4.setX(p4.getX() + dx);
        p4.setY(p4.getY() + dy);

        return true;
    }

    public Point getP1() {
        return copierPoint(p1);
    }

    public Point getP2() {
        return copierPoint(p2);
    }

    public Point getP3() {
        return copierPoint(p3);
    }

    public Point getP4() {
        return copierPoint(p4);
    }

    public void setPoints(Point p1, Point p2, Point p3, Point p4) {
        this.p1 = copierPoint(p1);
        this.p2 = copierPoint(p2);
        this.p3 = copierPoint(p3);
        this.p4 = copierPoint(p4);
    }

    private Point copierPoint(Point p) {
        if (p == null) {
            return new Point(0, 0);
        }
        return new Point(p.getX(), p.getY());
    }

    private Path2D construirePath() {
        Path2D path = new Path2D.Double();
        path.moveTo(p1.getX(), p1.getY());
        path.lineTo(p2.getX(), p2.getY());
        path.lineTo(p3.getX(), p3.getY());
        path.lineTo(p4.getX(), p4.getY());
        path.closePath();
        return path;
    }
}