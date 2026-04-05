package domaine;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class VueMetier {
    private String id;
    private String nom;
    private int numeroPage;
    private double largeur;
    private double hauteur;
    private boolean supprimee;
    private Rectangle zoneRognage;
    private final List<Zone> zones;
    private Echelle echelle;

    private BufferedImage imageOriginale;
    private BufferedImage imageAffichee;
    private BufferedImage miniature;

    public VueMetier(String id, String nom, int numeroPage, double largeur, double hauteur) {
        this.id = id;
        this.nom = nom;
        this.numeroPage = numeroPage;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.supprimee = false;
        this.zoneRognage = null;
        this.zones = new ArrayList<>();
        this.echelle = null;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getNumeroPage() {
        return numeroPage;
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }

    public boolean isSupprimee() {
        return supprimee;
    }

    public Rectangle getZoneRognage() {
        return zoneRognage;
    }

    public List<Zone> getZones() {
        return new ArrayList<>(zones);
    }

    public BufferedImage getImageOriginale() {
        return imageOriginale;
    }

    public BufferedImage getImageAffichee() {
        return imageAffichee != null ? imageAffichee : imageOriginale;
    }

    public BufferedImage getMiniature() {
        return miniature;
    }

    public Echelle getEchelle() {
        return echelle;
    }

    public void setEchelle(Echelle echelle) {
        this.echelle = echelle;
    }

    public boolean aUneEchelle() {
        return echelle != null;
    }

    public boolean estPrete() {
        return !supprimee && estRognee() && aUneEchelle();
    }

    public String getStatutTexte() {
        return estPrete() ? "Prête" : "Incomplète";
    }

    public void setImageOriginale(BufferedImage imageOriginale) {
        this.imageOriginale = imageOriginale;
        this.imageAffichee = imageOriginale;
        this.zoneRognage = null;

        if (imageOriginale != null) {
            this.largeur = imageOriginale.getWidth();
            this.hauteur = imageOriginale.getHeight();
        }
    }

    public void setMiniature(BufferedImage miniature) {
        this.miniature = miniature;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setLargeur(double largeur) {
        this.largeur = largeur;
    }

    public void setHauteur(double hauteur) {
        this.hauteur = hauteur;
    }

    public void ajouterZone(Zone zone) {
        if (zone != null) {
            zones.add(zone);
        }
    }

    public void supprimerZone(Zone zone) {
        zones.remove(zone);
    }

    public void viderZones() {
        zones.clear();
    }

    public void supprimer() {
        this.supprimee = true;
    }

    public void restaurer() {
        this.supprimee = false;
    }

    public void appliquerRognage(Rectangle rectangle) {
        if (rectangle == null || !rectangle.estValide() || imageOriginale == null) {
            return;
        }

        int x = (int) Math.max(0, Math.floor(rectangle.getX()));
        int y = (int) Math.max(0, Math.floor(rectangle.getY()));

        int largeurMax = imageOriginale.getWidth() - x;
        int hauteurMax = imageOriginale.getHeight() - y;

        int w = (int) Math.min(Math.round(rectangle.getLargeur()), largeurMax);
        int h = (int) Math.min(Math.round(rectangle.getHauteur()), hauteurMax);

        if (w <= 0 || h <= 0) {
            return;
        }

        Rectangle ancienRognage = this.zoneRognage == null ? null : this.zoneRognage.copier();

        int decalageX;
        int decalageY;

        if (ancienRognage == null) {
            decalageX = x;
            decalageY = y;
        } else {
            decalageX = x - (int) ancienRognage.getX();
            decalageY = y - (int) ancienRognage.getY();
        }

        this.zoneRognage = new Rectangle(x, y, w, h);
        this.imageAffichee = imageOriginale.getSubimage(x, y, w, h);
        this.largeur = w;
        this.hauteur = h;

        recalerZonesApresRognage(decalageX, decalageY);
    }

    public void annulerRognage() {
        if (imageOriginale == null) {
            return;
        }

        if (zoneRognage != null) {
            recalerZonesApresAnnulationRognage(zoneRognage.getX(), zoneRognage.getY());
        }

        this.zoneRognage = null;
        this.imageAffichee = imageOriginale;
        this.largeur = imageOriginale.getWidth();
        this.hauteur = imageOriginale.getHeight();
    }

    public boolean estRognee() {
        return zoneRognage != null;
    }

    private void recalerZonesApresRognage(double decalageX, double decalageY) {
        if (zones.isEmpty()) {
            return;
        }

        for (Zone zone : zones) {
            if (zone == null || zone.getForme() == null) {
                continue;
            }

            Forme forme = zone.getForme();

            if (forme instanceof RectangleForme rectangleForme) {
                Rectangle r = rectangleForme.getRectangle();
                if (r != null) {
                    rectangleForme.setRectangle(new Rectangle(
                            r.getX() - decalageX,
                            r.getY() - decalageY,
                            r.getLargeur(),
                            r.getHauteur()
                    ));
                }
            } else if (forme instanceof TriangleForme triangle) {
                triangle.setPoints(
                        new Point(triangle.getP1().getX() - decalageX, triangle.getP1().getY() - decalageY),
                        new Point(triangle.getP2().getX() - decalageX, triangle.getP2().getY() - decalageY),
                        new Point(triangle.getP3().getX() - decalageX, triangle.getP3().getY() - decalageY)
                );
            } else if (forme instanceof TriangleTronqueForme triangleTronque) {
                triangleTronque.setPoints(
                        new Point(triangleTronque.getP1().getX() - decalageX, triangleTronque.getP1().getY() - decalageY),
                        new Point(triangleTronque.getP2().getX() - decalageX, triangleTronque.getP2().getY() - decalageY),
                        new Point(triangleTronque.getP3().getX() - decalageX, triangleTronque.getP3().getY() - decalageY),
                        new Point(triangleTronque.getP4().getX() - decalageX, triangleTronque.getP4().getY() - decalageY)
                );
            }
        }
    }

    private void recalerZonesApresAnnulationRognage(double decalageX, double decalageY) {
        if (zones.isEmpty()) {
            return;
        }

        for (Zone zone : zones) {
            if (zone == null || zone.getForme() == null) {
                continue;
            }

            Forme forme = zone.getForme();

            if (forme instanceof RectangleForme rectangleForme) {
                Rectangle r = rectangleForme.getRectangle();
                if (r != null) {
                    rectangleForme.setRectangle(new Rectangle(
                            r.getX() + decalageX,
                            r.getY() + decalageY,
                            r.getLargeur(),
                            r.getHauteur()
                    ));
                }
            } else if (forme instanceof TriangleForme triangle) {
                triangle.setPoints(
                        new Point(triangle.getP1().getX() + decalageX, triangle.getP1().getY() + decalageY),
                        new Point(triangle.getP2().getX() + decalageX, triangle.getP2().getY() + decalageY),
                        new Point(triangle.getP3().getX() + decalageX, triangle.getP3().getY() + decalageY)
                );
            } else if (forme instanceof TriangleTronqueForme triangleTronque) {
                triangleTronque.setPoints(
                        new Point(triangleTronque.getP1().getX() + decalageX, triangleTronque.getP1().getY() + decalageY),
                        new Point(triangleTronque.getP2().getX() + decalageX, triangleTronque.getP2().getY() + decalageY),
                        new Point(triangleTronque.getP3().getX() + decalageX, triangleTronque.getP3().getY() + decalageY),
                        new Point(triangleTronque.getP4().getX() + decalageX, triangleTronque.getP4().getY() + decalageY)
                );
            }
        }
    }

    @Override
    public String toString() {
        String texte = nom + " [page " + numeroPage + "]";
        if (supprimee) {
            texte += " [supprimée]";
        }
        if (estRognee()) {
            texte += " [rognée]";
        }
        if (aUneEchelle()) {
            texte += " [échelle " + echelle + "]";
        } else {
            texte += " [échelle non définie]";
        }
        texte += " [" + getStatutTexte() + "]";
        return texte;
    }
}