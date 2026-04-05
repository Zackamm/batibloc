package ui;

import controller.ControleurDomaine;
import domaine.PlacementBloc;
import domaine.Point;
import domaine.Rectangle;
import dto.VueDTO;
import dto.ZoneDTO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class JPanelPlan extends JPanel {
    public static final String MODE_PLAN = "PLAN";
    public static final String MODE_ROGNAGE = "ROGNAGE";

    public static final String MODE_CREATION_ZONE_BLOC = "CREATION_ZONE_BLOC";
    public static final String MODE_CREATION_ZONE_BLOC_TRIANGLE = "CREATION_ZONE_BLOC_TRIANGLE";
    public static final String MODE_CREATION_ZONE_BLOC_TRIANGLE_TRONQUE = "CREATION_ZONE_BLOC_TRIANGLE_TRONQUE";

    public static final String MODE_CREATION_ZONE_CLASSIQUE = "CREATION_ZONE_CLASSIQUE";
    public static final String MODE_CREATION_ZONE_CLASSIQUE_TRIANGLE = "CREATION_ZONE_CLASSIQUE_TRIANGLE";
    public static final String MODE_CREATION_ZONE_CLASSIQUE_TRIANGLE_TRONQUE = "CREATION_ZONE_CLASSIQUE_TRIANGLE_TRONQUE";

    public static final String MODE_CREATION_ZONE_OUVERTURE = "CREATION_ZONE_OUVERTURE";
    public static final String MODE_CREATION_ZONE_OUVERTURE_TRIANGLE = "CREATION_ZONE_OUVERTURE_TRIANGLE";
    public static final String MODE_CREATION_ZONE_OUVERTURE_TRIANGLE_TRONQUE = "CREATION_ZONE_OUVERTURE_TRIANGLE_TRONQUE";

    private final Afficheur afficheur = new Afficheur();

    private ControleurDomaine controleur;
    private String mode = MODE_PLAN;

    private Point debutInteraction;
    private Point finInteraction;
    private Rectangle rectangleTemporaire;

    private double facteurZoom = 1.0;
    private double offsetX = 40.0;
    private double offsetY = 40.0;

    private JLabel labelCoordonneesImperiales;
    private JLabel labelCoordonneesPixels;
    private JLabel labelZoom;

    private String typeZoneCreation = "Armatures en blocs";
    private String formeZoneCreation = "Rectangle";

    private boolean interactionActive = false;
    private boolean dragVue = false;
    private boolean dragZone = false;
    private boolean dragCreationZone = false;
    private boolean dragRognage = false;

    private double dernierXModele;
    private double dernierYModele;
    private int dernierXEcran;
    private int dernierYEcran;

    private List<PlacementBloc> placementsSimulationCourante = new ArrayList<>();

    public JPanelPlan() {
        setBackground(new Color(245, 247, 250));
        setFocusable(true);
        initialiserInteractionsSouris();
    }

    private void initialiserInteractionsSouris() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();

                if (controleur == null || controleur.obtenirVueCourante() == null) {
                    return;
                }

                Point2D p = convertirPointEcranVersModele(e.getX(), e.getY());

                interactionActive = true;
                dragVue = false;
                dragZone = false;
                dragCreationZone = false;
                dragRognage = false;

                dernierXModele = p.getX();
                dernierYModele = p.getY();
                dernierXEcran = e.getX();
                dernierYEcran = e.getY();

                if (MODE_ROGNAGE.equals(mode)) {
                    dragRognage = true;
                    commencerInteractionModele(p.getX(), p.getY());
                    setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                    repaint();
                    return;
                }

                if (estEnModeCreationZone()) {
                    dragCreationZone = true;
                    commencerInteractionModele(p.getX(), p.getY());
                    setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                    repaint();
                    return;
                }

                controleur.cliquerDansPlan(p.getX(), p.getY());
                notifierFenetreEtRafraichir();

                ZoneDTO zone = controleur.obtenirZoneSelectionnee();
                if (zone != null) {
                    dragZone = true;
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                } else {
                    dragVue = true;
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }

                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (controleur == null || controleur.obtenirVueCourante() == null) {
                    return;
                }

                mettreAJourCoordonnees(e.getX(), e.getY());
                Point2D p = convertirPointEcranVersModele(e.getX(), e.getY());

                if (dragRognage || dragCreationZone) {
                    mettreAJourInteractionModele(p.getX(), p.getY());
                    repaint();
                    return;
                }

                if (dragZone) {
                    double dx = p.getX() - dernierXModele;
                    double dy = p.getY() - dernierYModele;

                    if (dx != 0 || dy != 0) {
                        controleur.deplacerZoneSelectionnee(dx, dy);
                        dernierXModele = p.getX();
                        dernierYModele = p.getY();
                        notifierFenetreEtRafraichir();
                    }
                    repaint();
                    return;
                }

                if (dragVue) {
                    int dxPixels = e.getX() - dernierXEcran;
                    int dyPixels = e.getY() - dernierYEcran;

                    offsetX += dxPixels / facteurZoom;
                    offsetY += dyPixels / facteurZoom;

                    dernierXEcran = e.getX();
                    dernierYEcran = e.getY();

                    revalidate();
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!interactionActive) {
                    return;
                }

                Point2D p = convertirPointEcranVersModele(e.getX(), e.getY());

                if (dragRognage) {
                    Rectangle r = terminerInteractionModele(p.getX(), p.getY());
                    effacerRectangleTemporaire();

                    FenetrePrincipale fenetre = obtenirFenetrePrincipale();
                    if (fenetre != null && r != null && r.estValide()) {
                        fenetre.appliquerRognageDepuisPanel(r);
                    } else {
                        setMode(MODE_PLAN);
                    }
                } else if (dragCreationZone) {
                    Rectangle r = terminerInteractionModele(p.getX(), p.getY());

                    if (r != null && r.estValide() && r.getLargeur() > 1 && r.getHauteur() > 1) {
                        boolean ok = controleur.creerZoneDepuisMode(
                                mode,
                                r.getX(),
                                r.getY(),
                                r.getLargeur(),
                                r.getHauteur()
                        );

                        if (ok) {
                            notifierFenetreEtRafraichir();
                        }
                    }

                    effacerRectangleTemporaire();
                    setMode(MODE_PLAN);
                }

                interactionActive = false;
                dragVue = false;
                dragZone = false;
                dragCreationZone = false;
                dragRognage = false;

                if (MODE_PLAN.equals(mode)) {
                    setCursor(Cursor.getDefaultCursor());
                } else {
                    setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                }

                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mettreAJourCoordonnees(e.getX(), e.getY());
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);

        addMouseWheelListener(e -> {
            if (e.getPreciseWheelRotation() < 0) {
                zoomAutourDeLaSouris(0.1, e.getX(), e.getY());
            } else {
                zoomAutourDeLaSouris(-0.1, e.getX(), e.getY());
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        if (controleur == null) {
            return new Dimension(1000, 700);
        }

        VueDTO vue = controleur.obtenirVueCourante();
        if (vue == null || vue.getImageAffichee() == null) {
            return new Dimension(1000, 700);
        }

        int imgW = vue.getImageAffichee().getWidth();
        int imgH = vue.getImageAffichee().getHeight();

        int largeur = (int) Math.max(1000, (imgW + Math.max(120, Math.abs(offsetX) + 120)) * facteurZoom);
        int hauteur = (int) Math.max(700, (imgH + Math.max(120, Math.abs(offsetY) + 120)) * facteurZoom);

        return new Dimension(largeur, hauteur);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (controleur == null) {
            return;
        }

        VueDTO vue = controleur.obtenirVueCourante();
        ZoneDTO zoneSelectionnee = controleur.obtenirZoneSelectionnee();
        List<ZoneDTO> zones = vue != null ? vue.getZones() : null;

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            afficheur.dessinerFond(g2, getWidth(), getHeight());

            g2.translate(offsetX * facteurZoom, offsetY * facteurZoom);
            g2.scale(facteurZoom, facteurZoom);

            afficheur.dessinerVue(g2, vue, getWidth(), getHeight(), 1.0);
            afficheur.dessinerZones(g2, zones, 1.0);
            afficheur.dessinerBlocs(g2, placementsSimulationCourante, zones, 1.0);
            afficheur.dessinerSelection(g2, zoneSelectionnee, 1.0);

            if (rectangleTemporaire != null && rectangleTemporaire.estValide()) {
                if (MODE_ROGNAGE.equals(mode)) {
                    afficheur.dessinerRectangleRognage(g2, rectangleTemporaire, 1.0);
                } else if (estEnModeCreationZone()) {
                    afficheur.dessinerRectangleCreation(g2, rectangleTemporaire, 1.0, typeZoneCreation, formeZoneCreation);
                }
            }
        } finally {
            g2.dispose();
        }
    }

    public void setPlacementsSimulationCourante(List<PlacementBloc> placements) {
        this.placementsSimulationCourante = placements != null ? new ArrayList<>(placements) : new ArrayList<>();
        repaint();
    }

    public void effacerPlacementsSimulationCourante() {
        this.placementsSimulationCourante = new ArrayList<>();
        repaint();
    }

    public void setMode(String mode) {
        this.mode = mode;
        effacerRectangleTemporaire();

        if (MODE_PLAN.equals(mode)) {
            setCursor(Cursor.getDefaultCursor());
        } else {
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }

        repaint();
    }

    public String getMode() {
        return mode;
    }

    public void setControleur(ControleurDomaine c) {
        this.controleur = c;
        revalidate();
        repaint();
    }

    public void setLabelCoordonnees(JLabel labelCoordonneesImperiales) {
        this.labelCoordonneesImperiales = labelCoordonneesImperiales;
    }

    public void setLabelCoordonneesPixels(JLabel labelCoordonneesPixels) {
        this.labelCoordonneesPixels = labelCoordonneesPixels;
    }

    public void setLabelZoom(JLabel labelZoom) {
        this.labelZoom = labelZoom;
        mettreAJourLabelZoom();
    }

    public void mettreAJourCoordonnees(int xEcran, int yEcran) {
        if (controleur == null) {
            return;
        }

        Point2D p = convertirPointEcranVersModele(xEcran, yEcran);

        if (labelCoordonneesPixels != null) {
            labelCoordonneesPixels.setText(String.format("Pixels : (%.1f, %.1f)", p.getX(), p.getY()));
        }

        if (labelCoordonneesImperiales != null) {
            labelCoordonneesImperiales.setText(controleur.convertirCoordonneesEnPouces(p.getX(), p.getY()));
        }
    }

    public void zoomer() {
        zoomAutourDeLaSouris(0.1, getWidth() / 2, getHeight() / 2);
    }

    public void dezoomer() {
        zoomAutourDeLaSouris(-0.1, getWidth() / 2, getHeight() / 2);
    }

    public void reinitialiserZoom() {
        facteurZoom = 1.0;
        offsetX = 40.0;
        offsetY = 40.0;
        mettreAJourLabelZoom();
        revalidate();
        repaint();
    }

    public void zoomAutourDeLaSouris(double delta, int xEcran, int yEcran) {
        double ancienZoom = facteurZoom;
        double nouveauZoom = Math.max(0.2, Math.min(5.0, ancienZoom + delta));

        if (Math.abs(nouveauZoom - ancienZoom) < 0.0001) {
            return;
        }

        Point2D avant = convertirPointEcranVersModele(xEcran, yEcran);
        facteurZoom = nouveauZoom;

        offsetX = (xEcran / facteurZoom) - avant.getX();
        offsetY = (yEcran / facteurZoom) - avant.getY();

        mettreAJourLabelZoom();
        revalidate();
        repaint();
    }

    private void mettreAJourLabelZoom() {
        if (labelZoom != null) {
            labelZoom.setText("Zoom : " + (int) Math.round(facteurZoom * 100) + "%");
        }
    }

    public double getFacteurZoom() {
        return facteurZoom;
    }

    public void configurerCreationZone(String typeZoneCreation, String formeZoneCreation) {
        this.typeZoneCreation = typeZoneCreation;
        this.formeZoneCreation = formeZoneCreation;

        if ("Armatures en blocs".equals(typeZoneCreation)) {
            if ("Rectangle".equals(formeZoneCreation)) {
                setMode(MODE_CREATION_ZONE_BLOC);
            } else if ("Triangle".equals(formeZoneCreation)) {
                setMode(MODE_CREATION_ZONE_BLOC_TRIANGLE);
            } else {
                setMode(MODE_CREATION_ZONE_BLOC_TRIANGLE_TRONQUE);
            }
        } else if ("Armatures classiques".equals(typeZoneCreation)) {
            if ("Rectangle".equals(formeZoneCreation)) {
                setMode(MODE_CREATION_ZONE_CLASSIQUE);
            } else if ("Triangle".equals(formeZoneCreation)) {
                setMode(MODE_CREATION_ZONE_CLASSIQUE_TRIANGLE);
            } else {
                setMode(MODE_CREATION_ZONE_CLASSIQUE_TRIANGLE_TRONQUE);
            }
        } else {
            if ("Rectangle".equals(formeZoneCreation)) {
                setMode(MODE_CREATION_ZONE_OUVERTURE);
            } else if ("Triangle".equals(formeZoneCreation)) {
                setMode(MODE_CREATION_ZONE_OUVERTURE_TRIANGLE);
            } else {
                setMode(MODE_CREATION_ZONE_OUVERTURE_TRIANGLE_TRONQUE);
            }
        }
    }

    public String getTypeZoneCreation() {
        return typeZoneCreation;
    }

    public String getFormeZoneCreation() {
        return formeZoneCreation;
    }

    public boolean estEnModeCreationZone() {
        return mode != null && mode.startsWith("CREATION_ZONE_");
    }

    public void commencerInteraction(int x, int y) {
        Point2D p = convertirPointEcranVersModele(x, y);
        commencerInteractionModele(p.getX(), p.getY());
    }

    public void mettreAJourInteraction(int x, int y) {
        Point2D p = convertirPointEcranVersModele(x, y);
        mettreAJourInteractionModele(p.getX(), p.getY());
    }

    public Rectangle terminerInteraction(int x, int y) {
        Point2D p = convertirPointEcranVersModele(x, y);
        return terminerInteractionModele(p.getX(), p.getY());
    }

    public void commencerRognage(int x, int y) {
        commencerInteraction(x, y);
    }

    public void mettreAJourRognage(int x, int y) {
        mettreAJourInteraction(x, y);
    }

    public Rectangle terminerRognage(int x, int y) {
        return terminerInteraction(x, y);
    }

    private void commencerInteractionModele(double x, double y) {
        debutInteraction = new Point(x, y);
        finInteraction = new Point(x, y);
        rectangleTemporaire = Rectangle.depuisDeuxPoints(debutInteraction, finInteraction);
        repaint();
    }

    private void mettreAJourInteractionModele(double x, double y) {
        if (debutInteraction == null) {
            return;
        }

        finInteraction = new Point(x, y);
        rectangleTemporaire = Rectangle.depuisDeuxPoints(debutInteraction, finInteraction);
        repaint();
    }

    private Rectangle terminerInteractionModele(double x, double y) {
        if (debutInteraction == null) {
            return null;
        }

        finInteraction = new Point(x, y);
        rectangleTemporaire = Rectangle.depuisDeuxPoints(debutInteraction, finInteraction);
        repaint();
        return rectangleTemporaire;
    }

    public void effacerRectangleTemporaire() {
        debutInteraction = null;
        finInteraction = null;
        rectangleTemporaire = null;
        repaint();
    }

    private Point2D convertirPointEcranVersModele(int xEcran, int yEcran) {
        double x = (xEcran / facteurZoom) - offsetX;
        double y = (yEcran / facteurZoom) - offsetY;
        return new Point2D.Double(x, y);
    }

    private FenetrePrincipale obtenirFenetrePrincipale() {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w instanceof FenetrePrincipale) {
            return (FenetrePrincipale) w;
        }
        return null;
    }

    private void notifierFenetreEtRafraichir() {
        FenetrePrincipale fenetre = obtenirFenetrePrincipale();
        if (fenetre != null) {
            fenetre.rafraichir();
        }
    }
}