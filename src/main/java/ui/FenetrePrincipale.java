package ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import controller.ControleurDomaine;
import domaine.Rectangle;
import dto.EstimationDTO;
import dto.ResultatVueDTO;
import dto.ResultatZoneDTO;
import dto.VueDTO;
import dto.ZoneDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FenetrePrincipale extends JFrame {

    private static final Color FOND_GENERAL = new Color(241, 245, 249);
    private static final Color FOND_CARTE = Color.WHITE;
    private static final Color BORD_CARTE = new Color(226, 232, 240);
    private static final Color TEXTE_PRINCIPAL = new Color(15, 23, 42);
    private static final Color TEXTE_SECONDAIRE = new Color(71, 85, 105);
    private static final Color BLEU = new Color(37, 99, 235);
    private static final Color BLEU_CLAIR = new Color(219, 234, 254);
    private static final Color VERT = new Color(22, 163, 74);
    private static final Color ORANGE = new Color(234, 88, 12);
    private static final Color ORANGE_CLAIR = new Color(255, 237, 213);

    private final ControleurDomaine controleur = new ControleurDomaine();
    private final JPanelPlan panneauPlan = new JPanelPlan();

    private final JLabel lblProjet = new JLabel("Aucun projet chargé");
    private final JLabel lblVue = new JLabel("Aucune vue");
    private final JLabel lblZone = new JLabel("Aucune zone");
    private final JLabel lblEstimation = new JLabel("Aucune estimation");
    private final JLabel lblCoordonnees = new JLabel("Impérial : —");
    private final JLabel lblCoordonneesPixels = new JLabel("Pixels : —");
    private final JLabel lblZoom = new JLabel("Zoom : 100%");
    private final JLabel lblNbVues = new JLabel("0");
    private final JLabel lblNbRognees = new JLabel("0");
    private final JLabel lblNbAvecEchelle = new JLabel("0");
    private final JLabel lblNbPretes = new JLabel("0");
    private final JLabel lblAide = new JLabel("Commence par ouvrir un fichier PDF.");
    private final JLabel lblProchaineEtape = new JLabel("Ouvrir un PDF");
    private final JLabel lblTexteProgression = new JLabel("0 vue(s) prête(s) sur 0");
    private final JLabel status = new JLabel("Prêt.");

    private final JTextArea journal = new JTextArea(6, 20);

    private final DefaultListModel<VueDTO> modeleMiniatures = new DefaultListModel<>();
    private final JList<VueDTO> listeMiniatures = new JList<>(modeleMiniatures);

    private final JTextField champEchelle = champCourt("", 8);
    private final JComboBox<String> comboEchelle = new JComboBox<>(
            new String[]{"1:20", "1:50", "1:75", "1:100", "1:200", "Personnalisée"}
    );
    private final JTextField champNomVue = champNomCompact();

    private final JComboBox<String> comboTypeZone = new JComboBox<>(
            new String[]{"Armatures en blocs", "Armatures classiques", "Ouverture"}
    );
    private final JComboBox<String> comboFormeZone = new JComboBox<>(
            new String[]{"Rectangle", "Triangle", "Triangle tronqué"}
    );

    private final JTextField champNomZone = champNomCompact();
    private final JTextField champXZone = champCourt("", 6);
    private final JTextField champYZone = champCourt("", 6);
    private final JTextField champDimension1Zone = champCourt("", 6);
    private final JTextField champDimension2Zone = champCourt("", 6);
    private final JTextField champDimension3Zone = champCourt("", 6);

    private final JLabel lblDimension1Zone = new JLabel("Dimension 1 :");
    private final JLabel lblDimension2Zone = new JLabel("Dimension 2 :");
    private final JLabel lblDimension3Zone = new JLabel("Dimension 3 :");

    private final JTextField champLongueurBloc = champCourt("8", 6);
    private final JTextField champHauteurBloc = champCourt("1", 6);
    private final JTextField champPrixBloc = champCourt("50", 6);

    private final JLabel lblResultatResume = new JLabel("Aucun résultat");
    private final JLabel lblResultatCout = new JLabel("0.00 $");
    private final JLabel lblResultatBlocs = new JLabel("0");
    private final JLabel lblResultatPages = new JLabel("0");
    private final JLabel lblResultatZones = new JLabel("0");
    private final JLabel lblResultatSurface = new JLabel("0.00");
    private final JLabel lblResultatPerimetre = new JLabel("0.00");
    private final JLabel lblResultatPertes = new JLabel("0");
    private final JLabel lblResultatTauxPerte = new JLabel("0.00 %");

    private final JTextArea txtResultats = new JTextArea(16, 20);
    private final JTextArea txtDetailsVue = new JTextArea(8, 20);
    private final JTextArea txtDetailsZone = new JTextArea(12, 20);

    private final JProgressBar barreProgression = new JProgressBar(0, 100);

    private JButton btnEstimer;
    private JButton btnRafraichir;
    private JButton btnSupprimerVue;
    private JButton btnModeRognage;
    private JButton btnAnnulerRognage;
    private JButton btnZoomPlus;
    private JButton btnZoomMoins;
    private JButton btnZoomReset;
    private JButton btnRetour;
    private JButton btnRetablir;
    private JButton btnAppliquerEchelle;
    private JButton btnRenommerVue;
    private JButton btnSauvegarderProjet;
    private JButton btnChargerProjetSauvegarde;
    private JButton btnExporterVuePNG;
    private JButton btnExporterProjetPNG;

    private JButton btnCreerZoneSouris;
    private JButton btnSupprimerZone;
    private JButton btnRenommerZone;
    private JButton btnAppliquerDimensionsZone;
    private JButton btnAppliquerParametresBloc;

    private boolean darkMode = false;
    private final DecimalFormat format2;

    public FenetrePrincipale() {
        super("BatiBloc");
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        format2 = new DecimalFormat("0.00", symbols);
    }

    public void initialiserUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1550, 940);
        setMinimumSize(new Dimension(1200, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(14, 14));
        setResizable(true);

        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));
        getContentPane().setBackground(FOND_GENERAL);

        setJMenuBar(creerMenu());

        panneauPlan.setControleur(controleur);
        panneauPlan.setLabelCoordonnees(lblCoordonnees);
        panneauPlan.setLabelCoordonneesPixels(lblCoordonneesPixels);
        panneauPlan.setLabelZoom(lblZoom);

        JScrollPane scrollPlan = new JScrollPane(panneauPlan);
        scrollPlan.getViewport().setBackground(new Color(245, 247, 250));
        scrollPlan.getVerticalScrollBar().setUnitIncrement(20);
        scrollPlan.getHorizontalScrollBar().setUnitIncrement(20);
        scrollPlan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORD_CARTE, 1, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel sidePanel = creerSidePanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPlan, sidePanel);
        splitPane.setResizeWeight(0.73);
        splitPane.setDividerLocation(980);
        splitPane.setContinuousLayout(true);
        splitPane.setOneTouchExpandable(true);
        splitPane.setBorder(BorderFactory.createEmptyBorder());

        add(splitPane, BorderLayout.CENTER);
        add(creerStatusBar(), BorderLayout.SOUTH);

        journal.setEditable(false);
        journal.setLineWrap(true);
        journal.setWrapStyleWord(true);
        journal.setBackground(new Color(248, 250, 252));
        journal.setForeground(TEXTE_PRINCIPAL);
        journal.setFont(new Font("SansSerif", Font.PLAIN, 12));

        txtResultats.setEditable(false);
        txtResultats.setLineWrap(true);
        txtResultats.setWrapStyleWord(true);
        txtResultats.setBackground(new Color(248, 250, 252));
        txtResultats.setForeground(TEXTE_PRINCIPAL);
        txtResultats.setFont(new Font("SansSerif", Font.PLAIN, 12));

        txtDetailsVue.setEditable(false);
        txtDetailsVue.setLineWrap(true);
        txtDetailsVue.setWrapStyleWord(true);
        txtDetailsVue.setBackground(new Color(248, 250, 252));
        txtDetailsVue.setForeground(TEXTE_PRINCIPAL);
        txtDetailsVue.setFont(new Font("SansSerif", Font.PLAIN, 12));

        txtDetailsZone.setEditable(false);
        txtDetailsZone.setLineWrap(true);
        txtDetailsZone.setWrapStyleWord(true);
        txtDetailsZone.setBackground(new Color(248, 250, 252));
        txtDetailsZone.setForeground(TEXTE_PRINCIPAL);
        txtDetailsZone.setFont(new Font("SansSerif", Font.PLAIN, 12));

        comboEchelle.setSelectedItem("Personnalisée");
        comboEchelle.addActionListener(e -> {
            String selection = (String) comboEchelle.getSelectedItem();
            if (selection != null && !"Personnalisée".equals(selection)) {
                champEchelle.setText(selection);
            }
        });

        barreProgression.setStringPainted(true);
        barreProgression.setValue(0);
        barreProgression.setString("0%");
        barreProgression.setBorder(BorderFactory.createEmptyBorder());
        barreProgression.setBackground(new Color(226, 232, 240));
        barreProgression.setForeground(BLEU);

        listeMiniatures.setCellRenderer(new MiniatureRenderer());
        listeMiniatures.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeMiniatures.setBackground(FOND_GENERAL);
        listeMiniatures.setFixedCellHeight(110);
        listeMiniatures.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                VueDTO vue = listeMiniatures.getSelectedValue();
                if (vue != null) {
                    controleur.choisirVue(vue.getId());
                    champEchelle.setText(controleur.obtenirEchelleVueCouranteTexte());
                    champNomVue.setText(controleur.obtenirNomVueCourante());
                    synchroniserComboEchelleAvecChamp();
                    setStatus("Vue choisie : " + vue.getNom());
                    log("Vue choisie : " + vue.getDescription());
                    panneauPlan.setMode(JPanelPlan.MODE_PLAN);
                    panneauPlan.effacerPlacementsSimulationCourante();
                    rafraichir();
                }
            }
        });

        styliserChamps();
        log("Bienvenue. Ouvre un PDF ou charge un projet sauvegardé.");
        log("Utilise la molette de la souris pour zoomer et dézoomer.");
        rafraichir();
    }

    private void styliserChamps() {
        comboEchelle.setBackground(Color.WHITE);
        comboTypeZone.setBackground(Color.WHITE);
        comboFormeZone.setBackground(Color.WHITE);

        comboEchelle.setPreferredSize(new Dimension(135, 30));
        comboEchelle.setMaximumSize(new Dimension(135, 30));

        comboTypeZone.setPreferredSize(new Dimension(160, 30));
        comboTypeZone.setMaximumSize(new Dimension(160, 30));

        comboFormeZone.setPreferredSize(new Dimension(160, 30));
        comboFormeZone.setMaximumSize(new Dimension(160, 30));
    }

    private JMenuBar creerMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu fichier = new JMenu("Fichier");
        fichier.add(new JMenuItem(new AbstractAction("Ouvrir PDF...") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionOuvrirPDF();
            }
        }));
        fichier.add(new JMenuItem(new AbstractAction("Charger projet sauvegardé...") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionChargerProjetSauvegarde();
            }
        }));
        fichier.add(new JMenuItem(new AbstractAction("Sauvegarder le projet...") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionSauvegarderProjet();
            }
        }));
        fichier.add(new JMenuItem(new AbstractAction("Exporter la vue courante en PNG...") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionExporterVueCourantePNG();
            }
        }));
        fichier.add(new JMenuItem(new AbstractAction("Exporter le projet complet en PNG...") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionExporterProjetCompletPNG();
            }
        }));
        fichier.add(new JMenuItem(new AbstractAction("Fermer le projet") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionFermerProjet();
            }
        }));
        fichier.addSeparator();
        fichier.add(new JMenuItem(new AbstractAction("Quitter") {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }));

        JMenu affichage = new JMenu("Affichage");
        JCheckBoxMenuItem theme = new JCheckBoxMenuItem("Mode sombre");
        theme.addActionListener(e -> basculerTheme(theme.isSelected()));
        affichage.add(theme);

        JMenu actions = new JMenu("Actions");
        actions.add(new JMenuItem(new AbstractAction("Demander estimation") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionEstimation();
            }
        }));
        actions.add(new JMenuItem(new AbstractAction("Supprimer la vue courante") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionSupprimerVueCourante();
            }
        }));
        actions.add(new JMenuItem(new AbstractAction("Mode rognage") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionBasculerModeRognage();
            }
        }));
        actions.add(new JMenuItem(new AbstractAction("Annuler rognage") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionAnnulerRognage();
            }
        }));
        actions.add(new JMenuItem(new AbstractAction("Retour") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionRetour();
            }
        }));
        actions.add(new JMenuItem(new AbstractAction("Rétablir") {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionRetablir();
            }
        }));

        bar.add(fichier);
        bar.add(actions);
        bar.add(affichage);
        return bar;
    }

    private JPanel creerSidePanel() {
        JPanel side = new JPanel(new BorderLayout(12, 12));
        side.setPreferredSize(new Dimension(470, 0));
        side.setMinimumSize(new Dimension(380, 0));
        side.setBackground(FOND_GENERAL);

        side.add(creerHeader(), BorderLayout.NORTH);

        JTabbedPane onglets = new JTabbedPane();
        onglets.setBackground(FOND_GENERAL);

        onglets.addTab("Projet", creerOngletScrollable(creerOngletProjet()));
        onglets.addTab("Édition", creerOngletScrollable(creerOngletEditionAmeliore()));
        onglets.addTab("Résultats", creerOngletScrollable(creerOngletResultatsAmeliore()));
        onglets.addTab("Suivi", creerOngletScrollable(creerOngletSuivi()));

        side.add(onglets, BorderLayout.CENTER);
        side.add(creerJournal(), BorderLayout.SOUTH);

        return side;
    }

    private JScrollPane creerOngletScrollable(JPanel contenu) {
        JScrollPane sp = new JScrollPane(contenu);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(FOND_GENERAL);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.getHorizontalScrollBar().setUnitIncrement(20);
        return sp;
    }

    private JPanel creerHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setBorder(new EmptyBorder(4, 4, 4, 4));
        header.setOpaque(false);

        JLabel titre = new JLabel("BatiBloc");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 28f));
        titre.setForeground(TEXTE_PRINCIPAL);

        JLabel sousTitre = new JLabel("Préparation visuelle des vues de plan");
        sousTitre.setFont(sousTitre.getFont().deriveFont(14f));
        sousTitre.setForeground(TEXTE_SECONDAIRE);

        header.add(titre, BorderLayout.NORTH);
        header.add(sousTitre, BorderLayout.CENTER);
        return header;
    }

    private JPanel creerOngletProjet() {
        JPanel root = panneauVertical();

        JPanel actions = card("Actions principales");
        JPanel actionsContent = new JPanel(new GridLayout(0, 2, 8, 8));
        actionsContent.setOpaque(false);

        JButton btnOuvrir = boutonPrimary("📄 Ouvrir un PDF");
        btnOuvrir.addActionListener(e -> actionOuvrirPDF());

        btnChargerProjetSauvegarde = boutonSecondary("📂 Charger projet");
        btnChargerProjetSauvegarde.addActionListener(e -> actionChargerProjetSauvegarde());

        btnSauvegarderProjet = boutonSecondary("💾 Sauvegarder");
        btnSauvegarderProjet.addActionListener(e -> actionSauvegarderProjet());

        btnExporterVuePNG = boutonSecondary("🖼 Export vue PNG");
        btnExporterVuePNG.addActionListener(e -> actionExporterVueCourantePNG());

        btnExporterProjetPNG = boutonSecondary("🖼 Export projet PNG");
        btnExporterProjetPNG.addActionListener(e -> actionExporterProjetCompletPNG());

        btnEstimer = boutonSecondary("🧮 Estimation");
        btnEstimer.addActionListener(e -> actionEstimation());

        btnSupprimerVue = boutonSecondary("🗑 Supprimer vue");
        btnSupprimerVue.addActionListener(e -> actionSupprimerVueCourante());

        btnModeRognage = boutonSecondary("✂ Mode rognage");
        btnModeRognage.addActionListener(e -> actionBasculerModeRognage());

        btnAnnulerRognage = boutonSecondary("↩ Annuler rognage");
        btnAnnulerRognage.addActionListener(e -> actionAnnulerRognage());

        btnRetour = boutonSecondary("⮌ Retour");
        btnRetour.addActionListener(e -> actionRetour());

        btnRetablir = boutonSecondary("⮎ Rétablir");
        btnRetablir.addActionListener(e -> actionRetablir());

        btnRafraichir = boutonSecondary("🔄 Rafraîchir");
        btnRafraichir.addActionListener(e -> rafraichir());

        actionsContent.add(btnOuvrir);
        actionsContent.add(btnChargerProjetSauvegarde);
        actionsContent.add(btnSauvegarderProjet);
        actionsContent.add(btnExporterVuePNG);
        actionsContent.add(btnExporterProjetPNG);
        actionsContent.add(btnEstimer);
        actionsContent.add(btnSupprimerVue);
        actionsContent.add(btnModeRognage);
        actionsContent.add(btnAnnulerRognage);
        actionsContent.add(btnRetour);
        actionsContent.add(btnRetablir);
        actionsContent.add(btnRafraichir);
        actions.add(actionsContent, BorderLayout.CENTER);

        JPanel vues = card("Miniatures des vues");
        JScrollPane scrollMiniatures = new JScrollPane(listeMiniatures);
        scrollMiniatures.setPreferredSize(new Dimension(400, 300));
        scrollMiniatures.getViewport().setBackground(FOND_GENERAL);
        scrollMiniatures.setBorder(BorderFactory.createEmptyBorder());
        vues.add(scrollMiniatures, BorderLayout.CENTER);

        root.add(actions);
        root.add(Box.createVerticalStrut(12));
        root.add(vues);

        return root;
    }

    private JPanel creerOngletEditionAmeliore() {
        JPanel root = panneauVertical();

        JPanel blocVueEchelle = card("Vue courante et échelle");
        JPanel contenuVueEchelle = new JPanel(new GridLayout(1, 2, 8, 8));
        contenuVueEchelle.setOpaque(false);

        JPanel sousCarteVue = sousCarte("Vue");
        JPanel contenuSousCarteVue = new JPanel();
        contenuSousCarteVue.setLayout(new BoxLayout(contenuSousCarteVue, BoxLayout.Y_AXIS));
        contenuSousCarteVue.setOpaque(false);

        contenuSousCarteVue.add(ligneNomSeule("Nom :", champNomVue));
        contenuSousCarteVue.add(Box.createVerticalStrut(6));

        btnRenommerVue = boutonCompact("Renommer");
        btnRenommerVue.addActionListener(e -> actionRenommerVue());
        contenuSousCarteVue.add(btnRenommerVue);

        sousCarteVue.add(contenuSousCarteVue, BorderLayout.CENTER);

        JPanel sousCarteEchelle = sousCarte("Échelle");
        JPanel contenuSousCarteEchelle = new JPanel();
        contenuSousCarteEchelle.setLayout(new BoxLayout(contenuSousCarteEchelle, BoxLayout.Y_AXIS));
        contenuSousCarteEchelle.setOpaque(false);

        contenuSousCarteEchelle.add(ligneChampCompacte("Préset :", comboEchelle));
        contenuSousCarteEchelle.add(Box.createVerticalStrut(6));
        contenuSousCarteEchelle.add(ligneChampCompacte("Valeur :", champEchelle));
        contenuSousCarteEchelle.add(Box.createVerticalStrut(8));

        btnAppliquerEchelle = boutonCompact("Appliquer");
        btnAppliquerEchelle.addActionListener(e -> actionAppliquerEchelle());
        contenuSousCarteEchelle.add(btnAppliquerEchelle);

        sousCarteEchelle.add(contenuSousCarteEchelle, BorderLayout.CENTER);

        contenuVueEchelle.add(sousCarteVue);
        contenuVueEchelle.add(sousCarteEchelle);
        blocVueEchelle.add(contenuVueEchelle, BorderLayout.CENTER);

        JPanel blocCreationNavigation = card("Création et navigation");
        JPanel contenuCreationNavigation = new JPanel(new GridLayout(1, 2, 8, 8));
        contenuCreationNavigation.setOpaque(false);

        JPanel sousCarteCreation = sousCarte("Création");
        JPanel contenuSousCarteCreation = new JPanel();
        contenuSousCarteCreation.setLayout(new BoxLayout(contenuSousCarteCreation, BoxLayout.Y_AXIS));
        contenuSousCarteCreation.setOpaque(false);

        contenuSousCarteCreation.add(ligneChampCompacte("Type :", comboTypeZone));
        contenuSousCarteCreation.add(Box.createVerticalStrut(6));
        contenuSousCarteCreation.add(ligneChampCompacte("Forme :", comboFormeZone));
        contenuSousCarteCreation.add(Box.createVerticalStrut(8));

        btnCreerZoneSouris = boutonCompact("Créer zone");
        btnCreerZoneSouris.addActionListener(e -> actionDemarrerCreationZone());
        contenuSousCarteCreation.add(btnCreerZoneSouris);

        sousCarteCreation.add(contenuSousCarteCreation, BorderLayout.CENTER);

        JPanel sousCarteNavigation = sousCarte("Navigation");
        JPanel contenuSousCarteNavigation = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        contenuSousCarteNavigation.setOpaque(false);

        btnZoomPlus = boutonAuto("🔍+");
        btnZoomPlus.addActionListener(e -> {
            panneauPlan.zoomer();
            setStatus("Zoom : " + (int) (panneauPlan.getFacteurZoom() * 100) + "%");
        });

        btnZoomMoins = boutonAuto("🔍-");
        btnZoomMoins.addActionListener(e -> {
            panneauPlan.dezoomer();
            setStatus("Zoom : " + (int) (panneauPlan.getFacteurZoom() * 100) + "%");
        });

        btnZoomReset = boutonAuto("100%");
        btnZoomReset.addActionListener(e -> {
            panneauPlan.reinitialiserZoom();
            setStatus("Zoom réinitialisé.");
        });

        btnModeRognage = boutonAuto("Rognage");
        btnModeRognage.addActionListener(e -> actionBasculerModeRognage());

        contenuSousCarteNavigation.add(btnZoomPlus);
        contenuSousCarteNavigation.add(btnZoomMoins);
        contenuSousCarteNavigation.add(btnZoomReset);
        contenuSousCarteNavigation.add(btnModeRognage);

        sousCarteNavigation.add(contenuSousCarteNavigation, BorderLayout.CENTER);

        contenuCreationNavigation.add(sousCarteCreation);
        contenuCreationNavigation.add(sousCarteNavigation);
        blocCreationNavigation.add(contenuCreationNavigation, BorderLayout.CENTER);

        JPanel blocZoneBlocs = card("Zone sélectionnée et paramètres blocs");
        JPanel contenuZoneBlocs = new JPanel(new GridLayout(1, 2, 8, 8));
        contenuZoneBlocs.setOpaque(false);

        JPanel sousCarteZone = sousCarte("Zone sélectionnée");
        JPanel contenuSousCarteZone = new JPanel();
        contenuSousCarteZone.setLayout(new BoxLayout(contenuSousCarteZone, BoxLayout.Y_AXIS));
        contenuSousCarteZone.setOpaque(false);

        contenuSousCarteZone.add(ligneNomSeule("Nom :", champNomZone));
        contenuSousCarteZone.add(Box.createVerticalStrut(6));

        btnRenommerZone = boutonCompact("Renommer");
        btnRenommerZone.addActionListener(e -> actionRenommerZoneSelectionnee());
        contenuSousCarteZone.add(btnRenommerZone);
        contenuSousCarteZone.add(Box.createVerticalStrut(6));

        contenuSousCarteZone.add(ligneChampCompacte("X :", champXZone));
        contenuSousCarteZone.add(Box.createVerticalStrut(6));
        contenuSousCarteZone.add(ligneChampCompacte("Y :", champYZone));
        contenuSousCarteZone.add(Box.createVerticalStrut(6));

        contenuSousCarteZone.add(ligneChampCompacteLabel(lblDimension1Zone, champDimension1Zone));
        contenuSousCarteZone.add(Box.createVerticalStrut(6));
        contenuSousCarteZone.add(ligneChampCompacteLabel(lblDimension2Zone, champDimension2Zone));
        contenuSousCarteZone.add(Box.createVerticalStrut(6));
        contenuSousCarteZone.add(ligneChampCompacteLabel(lblDimension3Zone, champDimension3Zone));
        contenuSousCarteZone.add(Box.createVerticalStrut(8));

        btnAppliquerDimensionsZone = boutonCompact("Appliquer");
        btnAppliquerDimensionsZone.addActionListener(e -> actionAppliquerDimensionsZone());

        btnSupprimerZone = boutonCompact("Supprimer");
        btnSupprimerZone.addActionListener(e -> actionSupprimerZoneSelectionnee());

        contenuSousCarteZone.add(btnAppliquerDimensionsZone);
        contenuSousCarteZone.add(Box.createVerticalStrut(6));
        contenuSousCarteZone.add(btnSupprimerZone);

        sousCarteZone.add(contenuSousCarteZone, BorderLayout.CENTER);

        JPanel sousCarteBlocs = sousCarte("Paramètres blocs");
        JPanel contenuSousCarteBlocs = new JPanel();
        contenuSousCarteBlocs.setLayout(new BoxLayout(contenuSousCarteBlocs, BoxLayout.Y_AXIS));
        contenuSousCarteBlocs.setOpaque(false);

        contenuSousCarteBlocs.add(ligneChampCompacte("Longueur :", champLongueurBloc));
        contenuSousCarteBlocs.add(Box.createVerticalStrut(6));
        contenuSousCarteBlocs.add(ligneChampCompacte("Hauteur :", champHauteurBloc));
        contenuSousCarteBlocs.add(Box.createVerticalStrut(6));
        contenuSousCarteBlocs.add(ligneChampCompacte("Prix :", champPrixBloc));
        contenuSousCarteBlocs.add(Box.createVerticalStrut(8));

        btnAppliquerParametresBloc = boutonCompact("Appliquer");
        btnAppliquerParametresBloc.addActionListener(e -> actionAppliquerParametresBloc());

        JButton btnSimulerDepuisEdition = boutonCompact("Simuler");
        btnSimulerDepuisEdition.addActionListener(e -> actionEstimation());

        contenuSousCarteBlocs.add(btnAppliquerParametresBloc);
        contenuSousCarteBlocs.add(Box.createVerticalStrut(6));
        contenuSousCarteBlocs.add(btnSimulerDepuisEdition);

        sousCarteBlocs.add(contenuSousCarteBlocs, BorderLayout.CENTER);

        contenuZoneBlocs.add(sousCarteZone);
        contenuZoneBlocs.add(sousCarteBlocs);
        blocZoneBlocs.add(contenuZoneBlocs, BorderLayout.CENTER);

        root.add(blocVueEchelle);
        root.add(Box.createVerticalStrut(10));
        root.add(blocCreationNavigation);
        root.add(Box.createVerticalStrut(10));
        root.add(blocZoneBlocs);

        return root;
    }

    private JPanel creerOngletResultatsAmeliore() {
        JPanel root = panneauVertical();

        JPanel actions = card("Actions de calcul");
        JPanel contenuActions = new JPanel(new GridLayout(0, 1, 10, 10));
        contenuActions.setOpaque(false);

        JButton btnCalculer = boutonPrimary("Simuler");
        btnCalculer.addActionListener(e -> actionEstimation());

        JLabel aide = new JLabel("<html>Les résultats sont affichés directement de manière globale, par vue et par zone.</html>");
        aide.setForeground(TEXTE_SECONDAIRE);

        contenuActions.add(btnCalculer);
        contenuActions.add(aide);
        actions.add(contenuActions, BorderLayout.CENTER);

        JPanel resumeGlobal = card("Résumé global visible");
        JPanel contenuResume = new JPanel(new GridLayout(0, 2, 10, 8));
        contenuResume.setOpaque(false);
        contenuResume.add(ligneInfo("Résumé", lblResultatResume));
        contenuResume.add(ligneInfo("Coût total", lblResultatCout));
        contenuResume.add(ligneInfo("Blocs à acheter", lblResultatBlocs));
        contenuResume.add(ligneInfo("Pages simulées", lblResultatPages));
        contenuResume.add(ligneInfo("Zones simulées", lblResultatZones));
        contenuResume.add(ligneInfo("Surface simulée", lblResultatSurface));
        contenuResume.add(ligneInfo("Périmètre simulé", lblResultatPerimetre));
        contenuResume.add(ligneInfo("Pertes", lblResultatPertes));
        contenuResume.add(ligneInfo("Taux de perte", lblResultatTauxPerte));
        resumeGlobal.add(contenuResume, BorderLayout.CENTER);

        JPanel detailsVue = card("Détail par vue");
        detailsVue.add(new JScrollPane(txtDetailsVue), BorderLayout.CENTER);

        JPanel detailsZone = card("Détail par zone");
        detailsZone.add(new JScrollPane(txtDetailsZone), BorderLayout.CENTER);

        JPanel synthese = card("Synthèse complète");
        JScrollPane sp = new JScrollPane(txtResultats);
        sp.setBorder(BorderFactory.createEmptyBorder());
        synthese.add(sp, BorderLayout.CENTER);

        root.add(actions);
        root.add(Box.createVerticalStrut(12));
        root.add(resumeGlobal);
        root.add(Box.createVerticalStrut(12));
        root.add(detailsVue);
        root.add(Box.createVerticalStrut(12));
        root.add(detailsZone);
        root.add(Box.createVerticalStrut(12));
        root.add(synthese);

        return root;
    }

    private JPanel creerOngletSuivi() {
        JPanel root = panneauVertical();

        JPanel progression = card("Progression du projet");
        progression.add(barreProgression, BorderLayout.CENTER);
        progression.add(lblTexteProgression, BorderLayout.SOUTH);

        JPanel assistance = card("Aide");
        JPanel aideContent = new JPanel(new GridLayout(0, 1, 10, 10));
        aideContent.setOpaque(false);

        JPanel boiteAide = new JPanel(new BorderLayout(8, 8));
        boiteAide.setBackground(BLEU_CLAIR);
        boiteAide.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel iconeAide = new JLabel("💡");
        iconeAide.setFont(iconeAide.getFont().deriveFont(18f));
        lblAide.setForeground(TEXTE_PRINCIPAL);
        boiteAide.add(iconeAide, BorderLayout.WEST);
        boiteAide.add(lblAide, BorderLayout.CENTER);

        JPanel boiteEtape = new JPanel(new BorderLayout(8, 8));
        boiteEtape.setBackground(ORANGE_CLAIR);
        boiteEtape.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel iconeEtape = new JLabel("➡");
        iconeEtape.setFont(iconeEtape.getFont().deriveFont(18f));
        lblProchaineEtape.setForeground(ORANGE);
        lblProchaineEtape.setFont(lblProchaineEtape.getFont().deriveFont(Font.BOLD));
        boiteEtape.add(iconeEtape, BorderLayout.WEST);
        boiteEtape.add(lblProchaineEtape, BorderLayout.CENTER);

        aideContent.add(boiteAide);
        aideContent.add(boiteEtape);
        assistance.add(aideContent, BorderLayout.CENTER);

        JPanel infos = card("Résumé");
        JPanel infoContent = new JPanel(new GridLayout(0, 1, 8, 8));
        infoContent.setOpaque(false);
        infoContent.add(ligneInfo("Projet", lblProjet));
        infoContent.add(ligneInfo("Vue", lblVue));
        infoContent.add(ligneInfo("Zone", lblZone));
        infoContent.add(ligneInfo("Estimation", lblEstimation));
        infoContent.add(ligneInfo("Coord. imp.", lblCoordonnees));
        infoContent.add(ligneInfo("Coord. px", lblCoordonneesPixels));
        infoContent.add(ligneInfo("Zoom", lblZoom));
        infoContent.add(ligneInfo("Vues actives", lblNbVues));
        infoContent.add(ligneInfo("Vues rognées", lblNbRognees));
        infoContent.add(ligneInfo("Avec échelle", lblNbAvecEchelle));
        infoContent.add(ligneInfo("Vues prêtes", lblNbPretes));
        infos.add(infoContent, BorderLayout.CENTER);

        root.add(progression);
        root.add(Box.createVerticalStrut(12));
        root.add(assistance);
        root.add(Box.createVerticalStrut(12));
        root.add(infos);

        return root;
    }

    private JPanel panneauVertical() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        return root;
    }

    private JPanel creerJournal() {
        JPanel p = card("Journal");
        JScrollPane sp = new JScrollPane(journal);
        sp.setPreferredSize(new Dimension(420, 150));
        sp.setBorder(BorderFactory.createEmptyBorder());
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel creerStatusBar() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setBorder(new EmptyBorder(8, 14, 8, 14));
        p.setBackground(TEXTE_PRINCIPAL);

        status.setForeground(Color.WHITE);
        status.setFont(status.getFont().deriveFont(Font.BOLD, 12f));

        lblCoordonnees.setForeground(Color.WHITE);
        lblCoordonneesPixels.setForeground(Color.WHITE);
        lblZoom.setForeground(Color.WHITE);

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        droite.setOpaque(false);
        droite.add(lblCoordonneesPixels);
        droite.add(lblCoordonnees);
        droite.add(lblZoom);

        p.add(status, BorderLayout.WEST);
        p.add(droite, BorderLayout.EAST);
        return p;
    }

    private void actionOuvrirPDF() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Choisir un plan PDF");
        int res = fc.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) {
            setStatus("Ouverture du PDF annulée.");
            log("Ouverture du PDF annulée.");
            return;
        }

        File f = fc.getSelectedFile();
        try {
            controleur.chargerProjet(f.getAbsolutePath());
            rechargerListeVues();

            setStatus("Projet chargé : " + f.getName());
            log("PDF chargé : " + f.getAbsolutePath());
            log("Nombre de pages détectées : " + modeleMiniatures.size());

            panneauPlan.setMode(JPanelPlan.MODE_PLAN);
            panneauPlan.reinitialiserZoom();
            panneauPlan.effacerPlacementsSimulationCourante();
            rafraichir();
        } catch (Exception ex) {
            setStatus("Erreur chargement : " + ex.getMessage());
            log("Erreur chargement : " + ex.getMessage());
        }
    }

    private void actionSauvegarderProjet() {
        if (!controleur.aUnProjetCharge()) {
            setStatus("Aucun projet à sauvegarder.");
            log("Aucun projet à sauvegarder.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Sauvegarder le projet");
        fc.setSelectedFile(new File("projet.bbproj"));

        int res = fc.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) {
            setStatus("Sauvegarde annulée.");
            log("Sauvegarde annulée.");
            return;
        }

        File f = fc.getSelectedFile();
        try {
            controleur.sauvegarderProjet(f.getAbsolutePath());
            setStatus("Projet sauvegardé.");
            log("Projet sauvegardé : " + f.getAbsolutePath());
        } catch (Exception ex) {
            setStatus("Erreur sauvegarde : " + ex.getMessage());
            log("Erreur sauvegarde : " + ex.getMessage());
        }
    }

    private void actionChargerProjetSauvegarde() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Charger un projet sauvegardé");

        int res = fc.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) {
            setStatus("Chargement du projet annulé.");
            log("Chargement du projet annulé.");
            return;
        }

        File f = fc.getSelectedFile();
        try {
            controleur.chargerProjetSauvegarde(f.getAbsolutePath());
            rechargerListeVues();

            setStatus("Projet sauvegardé chargé.");
            log("Projet sauvegardé chargé : " + f.getAbsolutePath());

            panneauPlan.setMode(JPanelPlan.MODE_PLAN);
            panneauPlan.reinitialiserZoom();
            panneauPlan.effacerPlacementsSimulationCourante();
            rafraichir();
        } catch (Exception ex) {
            setStatus("Erreur chargement projet : " + ex.getMessage());
            log("Erreur chargement projet : " + ex.getMessage());
        }
    }

    private void actionExporterVueCourantePNG() {
        if (controleur.obtenirVueCourante() == null) {
            setStatus("Aucune vue courante à exporter.");
            log("Aucune vue courante à exporter.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exporter la vue courante en PNG");

        VueDTO vue = controleur.obtenirVueCourante();
        String nomFichier = "vue";
        if (vue != null && vue.getNom() != null && !vue.getNom().isBlank()) {
            nomFichier = vue.getNom().trim().replaceAll("[\\\\/:*?\"<>|]+", "_");
        }

        fc.setSelectedFile(new File(nomFichier + ".png"));

        int res = fc.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) {
            setStatus("Export PNG de la vue annulé.");
            log("Export PNG de la vue annulé.");
            return;
        }

        File f = fc.getSelectedFile();
        try {
            controleur.exporterVueCouranteEnPNG(f.getAbsolutePath());
            setStatus("Vue exportée en PNG.");
            log("Vue exportée en PNG : " + f.getAbsolutePath());
        } catch (Exception ex) {
            setStatus("Erreur export vue PNG : " + ex.getMessage());
            log("Erreur export vue PNG : " + ex.getMessage());
        }
    }

    private void actionExporterProjetCompletPNG() {
        if (!controleur.aUnProjetCharge()) {
            setStatus("Aucun projet à exporter.");
            log("Aucun projet à exporter.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exporter le projet complet en PNG");

        String nomProjet = controleur.getNomProjet();
        if (nomProjet == null || nomProjet.isBlank()) {
            nomProjet = "projet";
        }
        nomProjet = nomProjet.trim().replaceAll("[\\\\/:*?\"<>|]+", "_");

        fc.setSelectedFile(new File(nomProjet + "_complet.png"));

        int res = fc.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) {
            setStatus("Export PNG du projet annulé.");
            log("Export PNG du projet annulé.");
            return;
        }

        File f = fc.getSelectedFile();
        try {
            controleur.exporterProjetCompletEnPNG(f.getAbsolutePath());
            setStatus("Projet complet exporté en PNG.");
            log("Projet complet exporté en PNG : " + f.getAbsolutePath());
        } catch (Exception ex) {
            setStatus("Erreur export projet PNG : " + ex.getMessage());
            log("Erreur export projet PNG : " + ex.getMessage());
        }
    }

    private void actionEstimation() {
        try {
            EstimationDTO estimationVueCourante = controleur.demanderEstimation();
            dto.ResultatSimulationProjetDTO global = controleur.obtenirResultatSimulationProjet();

            if (global != null && controleur.aDesSimulationsProjet()) {
                lblResultatResume.setText("Résultat global du projet");
                lblResultatCout.setText(String.format(Locale.US, "%.2f $", global.getCoutTotal()));
                lblResultatBlocs.setText(String.valueOf(global.getNombreBlocsAAcheter()));
                lblResultatPages.setText(String.valueOf(global.getNombrePagesSimulees()));
                lblResultatZones.setText(String.valueOf(global.getNombreZonesSimulees()));
                lblResultatSurface.setText(String.format(Locale.US, "%.2f", global.getSurfaceTotaleSimulee()));
                lblResultatPerimetre.setText(String.format(Locale.US, "%.2f", global.getPerimetreTotalSimule()));
                lblResultatPertes.setText(String.valueOf(global.getNombrePertes()));
                lblResultatTauxPerte.setText(String.format(Locale.US, "%.2f %%", global.getTauxPerteGlobal()));

                StringBuilder vues = new StringBuilder();
                for (ResultatVueDTO rv : global.getResultatsParVue()) {
                    vues.append("==================================================\n");
                    vues.append("Vue : ").append(rv.getNomVue())
                            .append(" | Page ").append(rv.getNumeroPage()).append("\n");
                    vues.append("Zones simulées : ").append(rv.getNombreZonesSimulees()).append("\n");
                    vues.append("Blocs complets : ").append(rv.getBlocsComplets()).append("\n");
                    vues.append("Blocs découpés : ").append(rv.getBlocsDecoupes()).append("\n");
                    vues.append("Pertes : ").append(rv.getPertes()).append("\n");
                    vues.append("Blocs à acheter : ").append(rv.getBlocsAAcheter()).append("\n");
                    vues.append(String.format(Locale.US,
                            "Surface : %.2f | Périmètre : %.2f | Taux perte : %.2f %% | Coût : %.2f $\n",
                            rv.getSurfaceSimulee(), rv.getPerimetreSimule(), rv.getTauxPerte(), rv.getCout()));

                    if (!rv.getAvertissements().isEmpty()) {
                        vues.append("Avertissements vue :\n");
                        for (String a : rv.getAvertissements()) {
                            vues.append("• ").append(a).append("\n");
                        }
                    }

                    vues.append("\nDétail des zones de la vue\n");
                    for (ResultatZoneDTO rz : rv.getResultatsZones()) {
                        vues.append("--------------------------------------------------\n");
                        vues.append("Zone : ").append(rz.getNomZone())
                                .append(" [").append(rz.getTypeForme()).append("]\n");

                        vues.append(String.format(Locale.US, "%s : %.2f | %s : %.2f",
                                rz.getLabelDimension1(), rz.getDimension1(),
                                rz.getLabelDimension2(), rz.getDimension2()));

                        if (rz.getLabelDimension3() != null && !rz.getLabelDimension3().isBlank()) {
                            vues.append(String.format(Locale.US, " | %s : %.2f",
                                    rz.getLabelDimension3(), rz.getDimension3()));
                        }

                        vues.append("\n");
                        vues.append(String.format(Locale.US,
                                "Surface : %.2f | Périmètre : %.2f | Taux perte : %.2f %%\n",
                                rz.getSurfaceApprox(), rz.getPerimetre(), rz.getTauxPerte()));
                        vues.append("Blocs complets : ").append(rz.getBlocsComplets()).append("\n");
                        vues.append("Blocs découpés : ").append(rz.getBlocsDecoupes()).append("\n");
                        vues.append("Pertes : ").append(rz.getPertes()).append("\n");
                        vues.append("Blocs à acheter : ").append(rz.getBlocsAAcheter()).append("\n");
                        vues.append(String.format(Locale.US, "Coût : %.2f $\n", rz.getCout()));

                        if (!rz.getAvertissements().isEmpty()) {
                            vues.append("Avertissements zone :\n");
                            for (String a : rz.getAvertissements()) {
                                vues.append("• ").append(a).append("\n");
                            }
                        }
                    }
                    vues.append("\n");
                }

                txtDetailsVue.setText(vues.toString());
                txtDetailsVue.setCaretPosition(0);

                StringBuilder zones = new StringBuilder();
                for (ResultatVueDTO rv : global.getResultatsParVue()) {
                    zones.append("### ").append(rv.getNomVue()).append(" (page ").append(rv.getNumeroPage()).append(")\n");
                    for (ResultatZoneDTO rz : rv.getResultatsZones()) {
                        zones.append("- ").append(rz.getNomZone())
                                .append(" | ").append(rz.getTypeForme())
                                .append(String.format(Locale.US,
                                        " | Surface %.2f | Périmètre %.2f | Blocs %d | Coût %.2f $\n",
                                        rz.getSurfaceApprox(),
                                        rz.getPerimetre(),
                                        rz.getBlocsAAcheter(),
                                        rz.getCout()));
                    }
                    zones.append("\n");
                }
                txtDetailsZone.setText(zones.toString());
                txtDetailsZone.setCaretPosition(0);

                StringBuilder synthese = new StringBuilder();
                synthese.append("RÉSULTAT GLOBAL DU PROJET\n");
                synthese.append("Pages simulées : ").append(global.getNombrePagesSimulees()).append("\n");
                synthese.append("Zones simulées : ").append(global.getNombreZonesSimulees()).append("\n");
                synthese.append("Blocs complets : ").append(global.getNombreBlocsComplets()).append("\n");
                synthese.append("Blocs découpés : ").append(global.getNombreBlocsDecoupes()).append("\n");
                synthese.append("Pertes : ").append(global.getNombrePertes()).append("\n");
                synthese.append("Blocs à acheter : ").append(global.getNombreBlocsAAcheter()).append("\n");
                synthese.append(String.format(Locale.US, "Surface totale simulée : %.2f\n", global.getSurfaceTotaleSimulee()));
                synthese.append(String.format(Locale.US, "Périmètre total simulé : %.2f\n", global.getPerimetreTotalSimule()));
                synthese.append(String.format(Locale.US, "Taux de perte global : %.2f %%\n", global.getTauxPerteGlobal()));
                synthese.append(String.format(Locale.US, "Coût global : %.2f $\n", global.getCoutTotal()));

                if (estimationVueCourante != null) {
                    synthese.append("\nDernière simulation exécutée :\n");
                    synthese.append(estimationVueCourante.getDescription());
                }

                txtResultats.setText(synthese.toString());
                txtResultats.setCaretPosition(0);

                if (estimationVueCourante != null) {
                    List<domaine.PlacementBloc> tousLesPlacements = new ArrayList<>();
                    for (ResultatZoneDTO rz : estimationVueCourante.getResultatsParZone()) {
                        tousLesPlacements.addAll(rz.getPlacements());
                    }
                    panneauPlan.setPlacementsSimulationCourante(tousLesPlacements);
                }

            } else {
                lblResultatResume.setText("Aucun résultat");
                lblResultatCout.setText("0.00 $");
                lblResultatBlocs.setText("0");
                lblResultatPages.setText("0");
                lblResultatZones.setText("0");
                lblResultatSurface.setText("0.00");
                lblResultatPerimetre.setText("0.00");
                lblResultatPertes.setText("0");
                lblResultatTauxPerte.setText("0.00 %");
                txtDetailsVue.setText("");
                txtDetailsZone.setText("");
                txtResultats.setText("Aucune simulation disponible.");
                panneauPlan.effacerPlacementsSimulationCourante();
            }

            setStatus("Simulation terminée.");
            log("Simulation exécutée.");
            rafraichir();
        } catch (Exception ex) {
            setStatus("Erreur simulation : " + ex.getMessage());
            log("Erreur simulation : " + ex.getMessage());
        }
    }

    private void actionSupprimerVueCourante() {
        String idVue = controleur.getIdVueCourante();
        if (idVue == null) {
            setStatus("Aucune vue courante à supprimer.");
            log("Aucune vue courante à supprimer.");
            return;
        }

        boolean ok = controleur.supprimerVue(idVue);
        if (ok) {
            log("Vue supprimée : " + idVue);
            setStatus("Vue supprimée : " + idVue);
            rechargerListeVues();
            panneauPlan.setMode(JPanelPlan.MODE_PLAN);
            panneauPlan.effacerPlacementsSimulationCourante();
            rafraichir();
        } else {
            setStatus("Suppression impossible.");
            log("Suppression impossible pour la vue : " + idVue);
        }
    }

    private void actionBasculerModeRognage() {
        if (controleur.obtenirVueCourante() == null) {
            setStatus("Aucune vue sélectionnée.");
            log("Aucune vue sélectionnée.");
            return;
        }

        if (JPanelPlan.MODE_ROGNAGE.equals(panneauPlan.getMode())) {
            panneauPlan.setMode(JPanelPlan.MODE_PLAN);
            setStatus("Mode plan activé.");
            log("Mode plan activé.");
        } else {
            panneauPlan.setMode(JPanelPlan.MODE_ROGNAGE);
            setStatus("Mode rognage activé. Glisse sur le plan pour définir une zone.");
            log("Mode rognage activé.");
        }
    }

    private void actionAnnulerRognage() {
        boolean ok = controleur.annulerRognageVueCourante();
        if (ok) {
            panneauPlan.effacerRectangleTemporaire();
            panneauPlan.setMode(JPanelPlan.MODE_PLAN);
            panneauPlan.effacerPlacementsSimulationCourante();
            setStatus("Rognage annulé.");
            log("Rognage annulé.");
            rafraichir();
        } else {
            setStatus("Aucun rognage à annuler.");
            log("Aucun rognage à annuler.");
        }
    }

    private void actionRetour() {
        boolean ok = controleur.annulerDerniereAction();
        if (ok) {
            rechargerListeVues();
            panneauPlan.effacerPlacementsSimulationCourante();
            panneauPlan.repaint();
            setStatus("Dernière action annulée.");
            log("Dernière action annulée.");
            rafraichir();
        } else {
            setStatus("Aucune action à annuler.");
            log("Aucune action à annuler.");
        }
    }

    private void actionRetablir() {
        boolean ok = controleur.retablirDerniereAction();
        if (ok) {
            rechargerListeVues();
            panneauPlan.effacerPlacementsSimulationCourante();
            panneauPlan.repaint();
            setStatus("Dernière action rétablie.");
            log("Dernière action rétablie.");
            rafraichir();
        } else {
            setStatus("Aucune action à rétablir.");
            log("Aucune action à rétablir.");
        }
    }

    private void actionAppliquerEchelle() {
        if (controleur.obtenirVueCourante() == null) {
            setStatus("Aucune vue sélectionnée.");
            log("Aucune vue sélectionnée.");
            return;
        }

        String texte = champEchelle.getText().trim();

        try {
            boolean ok = controleur.definirEchelleVueCourante(texte);
            if (ok) {
                panneauPlan.effacerPlacementsSimulationCourante();
                setStatus("Échelle appliquée : " + texte);
                log("Échelle appliquée à la vue courante : " + texte);
                rechargerListeVues();
                synchroniserComboEchelleAvecChamp();
                rafraichir();
            } else {
                setStatus("Impossible d'appliquer l'échelle.");
                log("Impossible d'appliquer l'échelle : " + texte);
            }
        } catch (IllegalArgumentException ex) {
            setStatus("Échelle invalide : " + ex.getMessage());
            log("Échelle invalide : " + ex.getMessage());
        }
    }

    private void actionRenommerVue() {
        if (controleur.obtenirVueCourante() == null) {
            setStatus("Aucune vue sélectionnée.");
            log("Aucune vue sélectionnée.");
            return;
        }

        String nouveauNom = champNomVue.getText().trim();

        if (nouveauNom.isEmpty()) {
            setStatus("Le nom de la vue ne peut pas être vide.");
            log("Tentative de renommage avec nom vide.");
            return;
        }

        boolean ok = controleur.renommerVueCourante(nouveauNom);
        if (ok) {
            setStatus("Vue renommée : " + nouveauNom);
            log("Vue renommée : " + nouveauNom);
            rechargerListeVues();
            rafraichir();
        } else {
            setStatus("Impossible de renommer la vue.");
            log("Impossible de renommer la vue.");
        }
    }

    private void actionDemarrerCreationZone() {
        String type = (String) comboTypeZone.getSelectedItem();
        String forme = (String) comboFormeZone.getSelectedItem();

        panneauPlan.configurerCreationZone(type, forme);
        setStatus("Création prête : " + type + " / " + forme);
        log("Création préparée : " + type + " / " + forme);
    }

    private void actionSupprimerZoneSelectionnee() {
        try {
            boolean ok = controleur.supprimerZoneSelectionnee();
            if (ok) {
                panneauPlan.effacerPlacementsSimulationCourante();
                setStatus("Zone supprimée.");
                log("Zone supprimée.");
                rafraichir();
            } else {
                setStatus("Aucune zone sélectionnée.");
                log("Aucune zone sélectionnée.");
            }
        } catch (Exception ex) {
            setStatus("Erreur suppression zone : " + ex.getMessage());
            log("Erreur suppression zone : " + ex.getMessage());
        }
    }

    private void actionRenommerZoneSelectionnee() {
        String nouveauNom = champNomZone.getText().trim();

        if (nouveauNom.isEmpty()) {
            setStatus("Le nom de la zone ne peut pas être vide.");
            log("Tentative de renommage de zone avec nom vide.");
            return;
        }

        try {
            boolean ok = controleur.renommerZoneSelectionnee(nouveauNom);
            if (ok) {
                setStatus("Zone renommée : " + nouveauNom);
                log("Zone renommée : " + nouveauNom);
                rafraichir();
            } else {
                setStatus("Impossible de renommer la zone.");
                log("Impossible de renommer la zone.");
            }
        } catch (Exception ex) {
            setStatus("Erreur renommage zone : " + ex.getMessage());
            log("Erreur renommage zone : " + ex.getMessage());
        }
    }

    private void actionAppliquerDimensionsZone() {
        try {
            ZoneDTO zone = controleur.obtenirZoneSelectionnee();
            if (zone == null) {
                setStatus("Aucune zone sélectionnée.");
                log("Aucune zone sélectionnée.");
                return;
            }

            double x = parseDoubleChamp(champXZone);
            double y = parseDoubleChamp(champYZone);

            boolean ok;

            if ("RECTANGLE".equals(zone.getTypeForme())) {
                double longueur = parseDoubleChamp(champDimension1Zone);
                double largeur = parseDoubleChamp(champDimension2Zone);

                ok = controleur.modifierZoneRectangleSelectionnee(
                        champNomZone.getText().trim(),
                        x, y,
                        longueur, largeur
                );

            } else if ("TRIANGLE".equals(zone.getTypeForme())) {
                double base = parseDoubleChamp(champDimension1Zone);
                double hauteur = parseDoubleChamp(champDimension2Zone);

                ok = controleur.modifierZoneTriangleSelectionnee(
                        champNomZone.getText().trim(),
                        x, y,
                        base, hauteur
                );

            } else if ("TRIANGLE_TRONQUE".equals(zone.getTypeForme())) {
                double grandeBase = parseDoubleChamp(champDimension1Zone);
                double petiteBase = parseDoubleChamp(champDimension2Zone);
                double hauteur = parseDoubleChamp(champDimension3Zone);

                ok = controleur.modifierZoneTriangleTronqueSelectionnee(
                        champNomZone.getText().trim(),
                        x, y,
                        grandeBase, petiteBase, hauteur
                );

            } else {
                setStatus("Type de forme non supporté.");
                log("Type de forme non supporté.");
                return;
            }

            if (ok) {
                panneauPlan.effacerPlacementsSimulationCourante();
                setStatus("Zone mise à jour.");
                log("Zone mise à jour.");
                rafraichir();
            } else {
                setStatus("Impossible de modifier cette zone.");
                log("Impossible de modifier cette zone.");
            }

        } catch (NumberFormatException ex) {
            setStatus("Valeurs numériques invalides pour la zone.");
            log("Valeurs numériques invalides pour la zone.");
        } catch (Exception ex) {
            setStatus("Erreur modification zone : " + ex.getMessage());
            log("Erreur modification zone : " + ex.getMessage());
        }
    }

    private void actionAppliquerParametresBloc() {
        try {
            double longueurBloc = parseDoubleChamp(champLongueurBloc);
            double hauteurBloc = parseDoubleChamp(champHauteurBloc);
            double prixBloc = parseDoubleChamp(champPrixBloc);

            boolean ok = controleur.definirParametresSimulationBloc(longueurBloc, hauteurBloc, prixBloc);
            if (ok) {
                panneauPlan.effacerPlacementsSimulationCourante();
                setStatus("Paramètres des blocs mis à jour.");
                log("Paramètres blocs mis à jour.");
                rafraichir();
            } else {
                setStatus("Paramètres de blocs invalides.");
                log("Paramètres de blocs invalides.");
            }
        } catch (NumberFormatException ex) {
            setStatus("Valeurs numériques invalides pour les blocs.");
            log("Valeurs numériques invalides pour les blocs.");
        } catch (Exception ex) {
            setStatus("Erreur paramètres blocs : " + ex.getMessage());
            log("Erreur paramètres blocs : " + ex.getMessage());
        }
    }

    public void appliquerRognageDepuisPanel(Rectangle rectangle) {
        if (rectangle == null || !rectangle.estValide()) {
            setStatus("Zone de rognage invalide.");
            log("Zone de rognage invalide.");
            return;
        }

        boolean ok = controleur.rognerVueCourante(
                rectangle.getX(),
                rectangle.getY(),
                rectangle.getLargeur(),
                rectangle.getHauteur()
        );

        if (ok) {
            panneauPlan.effacerPlacementsSimulationCourante();
            setStatus("Rognage appliqué.");
            log("Rognage appliqué : " + rectangle);
            panneauPlan.setMode(JPanelPlan.MODE_PLAN);
            rafraichir();
        } else {
            setStatus("Impossible d'appliquer le rognage.");
            log("Impossible d'appliquer le rognage.");
        }
    }

    private void rechargerListeVues() {
        modeleMiniatures.clear();

        List<VueDTO> vues = controleur.obtenirVuesActives();
        for (VueDTO vue : vues) {
            modeleMiniatures.addElement(vue);
        }

        VueDTO courante = controleur.obtenirVueCourante();
        if (courante != null) {
            for (int i = 0; i < modeleMiniatures.size(); i++) {
                if (modeleMiniatures.getElementAt(i).getId().equals(courante.getId())) {
                    listeMiniatures.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void synchroniserComboEchelleAvecChamp() {
        String valeur = champEchelle.getText().trim();
        boolean trouve = false;

        for (int i = 0; i < comboEchelle.getItemCount(); i++) {
            String item = comboEchelle.getItemAt(i);
            if (item.equals(valeur)) {
                comboEchelle.setSelectedItem(item);
                trouve = true;
                break;
            }
        }

        if (!trouve) {
            comboEchelle.setSelectedItem("Personnalisée");
        }
    }

    public void rafraichir() {
        lblProjet.setText(controleur.aUnProjetCharge() ? controleur.getNomProjet() : "Aucun");
        lblVue.setText(controleur.getDescriptionVueCourante());
        lblZone.setText(controleur.getDescriptionZoneSelectionnee());
        lblEstimation.setText(controleur.getDescriptionDerniereEstimation());

        lblNbVues.setText(String.valueOf(controleur.getNombreVuesActives()));
        lblNbRognees.setText(String.valueOf(controleur.getNombreVuesRognees()));
        lblNbAvecEchelle.setText(String.valueOf(controleur.getNombreVuesAvecEchelle()));
        lblNbPretes.setText(String.valueOf(controleur.getNombreVuesPretes()));

        lblAide.setText("<html><body style='width:320px'>" + controleur.getMessageAideVueCourante() + "</body></html>");
        lblProchaineEtape.setText(controleur.getProchaineEtapeVueCourante());

        int progression = controleur.getPourcentageProgressionProjet();
        barreProgression.setValue(progression);
        barreProgression.setString(progression + "%");
        lblTexteProgression.setText(controleur.getTexteProgressionProjet());

        if (progression >= 80) {
            barreProgression.setForeground(VERT);
        } else if (progression >= 40) {
            barreProgression.setForeground(BLEU);
        } else {
            barreProgression.setForeground(ORANGE);
        }

        boolean vueDisponible = controleur.obtenirVueCourante() != null;
        btnEstimer.setEnabled(vueDisponible);
        btnSupprimerVue.setEnabled(vueDisponible);
        btnModeRognage.setEnabled(vueDisponible);
        btnAnnulerRognage.setEnabled(vueDisponible);
        btnRetour.setEnabled(controleur.peutAnnuler());
        btnRetablir.setEnabled(controleur.peutRetablir());
        btnZoomPlus.setEnabled(vueDisponible);
        btnZoomMoins.setEnabled(vueDisponible);
        btnZoomReset.setEnabled(vueDisponible);
        btnRafraichir.setEnabled(true);
        btnAppliquerEchelle.setEnabled(vueDisponible);
        btnRenommerVue.setEnabled(vueDisponible);
        btnSauvegarderProjet.setEnabled(controleur.aUnProjetCharge());
        btnExporterVuePNG.setEnabled(vueDisponible);
        btnExporterProjetPNG.setEnabled(controleur.aUnProjetCharge());
        btnChargerProjetSauvegarde.setEnabled(true);
        champEchelle.setEnabled(vueDisponible);
        comboEchelle.setEnabled(vueDisponible);
        champNomVue.setEnabled(vueDisponible);

        if (vueDisponible) {
            champEchelle.setText(controleur.obtenirEchelleVueCouranteTexte());
            champNomVue.setText(controleur.obtenirNomVueCourante());
            synchroniserComboEchelleAvecChamp();
        } else {
            champEchelle.setText("");
            champNomVue.setText("");
            comboEchelle.setSelectedItem("Personnalisée");
            lblCoordonnees.setText("Impérial : —");
            lblCoordonneesPixels.setText("Pixels : —");
        }

        try {
            ZoneDTO zone = controleur.obtenirZoneSelectionnee();
            boolean zoneDisponible = zone != null;

            btnRenommerZone.setEnabled(zoneDisponible);
            btnSupprimerZone.setEnabled(zoneDisponible);
            btnAppliquerDimensionsZone.setEnabled(zoneDisponible);

            champNomZone.setEnabled(zoneDisponible);
            champXZone.setEnabled(zoneDisponible);
            champYZone.setEnabled(zoneDisponible);
            champDimension1Zone.setEnabled(zoneDisponible);
            champDimension2Zone.setEnabled(zoneDisponible);
            champDimension3Zone.setEnabled(zoneDisponible);

            if (zoneDisponible) {
                champNomZone.setText(zone.getNom());
                champXZone.setText(format2(zone.getX()));
                champYZone.setText(format2(zone.getY()));

                if ("RECTANGLE".equals(zone.getTypeForme())) {
                    lblDimension1Zone.setText("Longueur :");
                    lblDimension2Zone.setText("Largeur :");
                    lblDimension3Zone.setText("— :");

                    champDimension1Zone.setText(format2(zone.getLargeur()));
                    champDimension2Zone.setText(format2(zone.getHauteur()));
                    champDimension3Zone.setText("");
                    champDimension3Zone.setEnabled(false);

                } else if ("TRIANGLE".equals(zone.getTypeForme())) {
                    lblDimension1Zone.setText("Base :");
                    lblDimension2Zone.setText("Hauteur :");
                    lblDimension3Zone.setText("— :");

                    champDimension1Zone.setText(format2(zone.getLargeur()));
                    champDimension2Zone.setText(format2(zone.getHauteur()));
                    champDimension3Zone.setText("");
                    champDimension3Zone.setEnabled(false);

                } else if ("TRIANGLE_TRONQUE".equals(zone.getTypeForme())) {
                    lblDimension1Zone.setText("Grande base :");
                    lblDimension2Zone.setText("Petite base :");
                    lblDimension3Zone.setText("Hauteur :");

                    champDimension1Zone.setText(format2(zone.getLargeur()));
                    champDimension2Zone.setText(format2(zone.getLargeur() * 0.5));
                    champDimension3Zone.setText(format2(zone.getHauteur()));
                    champDimension3Zone.setEnabled(true);

                } else {
                    lblDimension1Zone.setText("Dimension 1 :");
                    lblDimension2Zone.setText("Dimension 2 :");
                    lblDimension3Zone.setText("Dimension 3 :");

                    champDimension1Zone.setText(format2(zone.getLargeur()));
                    champDimension2Zone.setText(format2(zone.getHauteur()));
                    champDimension3Zone.setText("");
                    champDimension3Zone.setEnabled(false);
                }
            } else {
                champNomZone.setText("");
                champXZone.setText("");
                champYZone.setText("");
                champDimension1Zone.setText("");
                champDimension2Zone.setText("");
                champDimension3Zone.setText("");

                lblDimension1Zone.setText("Dimension 1 :");
                lblDimension2Zone.setText("Dimension 2 :");
                lblDimension3Zone.setText("Dimension 3 :");
            }
        } catch (Exception ignored) {
        }

        try {
            champLongueurBloc.setText(format2(controleur.getLargeurBlocSimulation()));
            champHauteurBloc.setText(format2(controleur.getHauteurBlocSimulation()));
            champPrixBloc.setText(format2(controleur.getPrixBlocSimulation()));
        } catch (Exception ignored) {
        }

        panneauPlan.repaint();
    }

    private void basculerTheme(boolean dark) {
        try {
            darkMode = dark;
            if (darkMode) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            SwingUtilities.updateComponentTreeUI(this);
            log("Thème : " + (darkMode ? "Sombre" : "Clair"));
        } catch (Exception e) {
            setStatus("Erreur thème : " + e.getMessage());
            log("Erreur thème : " + e.getMessage());
        }
    }

    private JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORD_CARTE, 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        p.setBackground(FOND_CARTE);

        JLabel titre = new JLabel(title);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 14f));
        titre.setForeground(TEXTE_PRINCIPAL);
        p.add(titre, BorderLayout.NORTH);

        return p;
    }

    private JPanel ligneInfo(String label, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);

        JLabel l = new JLabel(label + " : ");
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        l.setForeground(TEXTE_PRINCIPAL);

        value.setForeground(TEXTE_SECONDAIRE);

        row.add(l, BorderLayout.WEST);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    private JTextField champCourt(String texteInitial, int colonnes) {
        JTextField champ = new JTextField(texteInitial, colonnes);
        champ.setMaximumSize(new Dimension(92, 30));
        champ.setPreferredSize(new Dimension(92, 30));
        champ.setMinimumSize(new Dimension(70, 30));
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORD_CARTE, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return champ;
    }

    private JTextField champNomCompact() {
        JTextField champ = new JTextField();
        champ.setMaximumSize(new Dimension(150, 30));
        champ.setPreferredSize(new Dimension(150, 30));
        champ.setMinimumSize(new Dimension(110, 30));
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORD_CARTE, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return champ;
    }

    private JButton boutonCompact(String texte) {
        JButton b = boutonSecondary(texte);
        b.setPreferredSize(new Dimension(96, 30));
        b.setMaximumSize(new Dimension(96, 30));
        return b;
    }

    private JButton boutonAuto(String texte) {
        JButton b = boutonSecondary(texte);
        Dimension d = b.getPreferredSize();
        b.setPreferredSize(new Dimension(Math.max(58, d.width), 30));
        return b;
    }

    private JPanel sousCarte(String titre) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 240, 245), 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(lblTitre.getFont().deriveFont(Font.BOLD, 13f));
        lblTitre.setForeground(TEXTE_PRINCIPAL);
        p.add(lblTitre, BorderLayout.NORTH);

        return p;
    }

    private JPanel ligneChampCompacte(String label, JComponent champ) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(74, 24));
        l.setForeground(TEXTE_PRINCIPAL);

        row.add(l);
        row.add(champ);
        return row;
    }

    private JPanel ligneChampCompacteLabel(JLabel label, JComponent champ) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);

        label.setPreferredSize(new Dimension(90, 24));
        label.setForeground(TEXTE_PRINCIPAL);

        row.add(label);
        row.add(champ);
        return row;
    }

    private JPanel ligneNomSeule(String label, JTextField champ) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(52, 24));
        l.setForeground(TEXTE_PRINCIPAL);

        row.add(l);
        row.add(champ);
        return row;
    }

    private JButton boutonPrimary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", "default");
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setFocusPainted(false);
        b.setBackground(BLEU);
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        return b;
    }

    private JButton boutonSecondary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", "toolBarButton");
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
        b.setFocusPainted(false);
        b.setBackground(new Color(248, 250, 252));
        b.setForeground(TEXTE_PRINCIPAL);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORD_CARTE, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return b;
    }

    private double parseDoubleChamp(JTextField champ) {
        return Double.parseDouble(champ.getText().trim().replace(",", "."));
    }

    private String format2(double valeur) {
        return format2.format(valeur);
    }

    private void setStatus(String msg) {
        status.setText(msg);
    }

    private void log(String msg) {
        String t = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        journal.append("[" + t + "] " + msg + "\n");
        journal.setCaretPosition(journal.getDocument().getLength());
    }

    private class MiniatureRenderer extends JPanel implements ListCellRenderer<VueDTO> {
        private final JLabel lblImage = new JLabel();
        private final JLabel lblTitre = new JLabel();
        private final JLabel lblInfos = new JLabel();

        public MiniatureRenderer() {
            setLayout(new BorderLayout(10, 6));
            setBorder(new EmptyBorder(8, 8, 8, 8));
            setOpaque(true);

            lblImage.setHorizontalAlignment(SwingConstants.CENTER);
            lblImage.setVerticalAlignment(SwingConstants.CENTER);
            lblImage.setPreferredSize(new Dimension(90, 90));

            lblTitre.setFont(lblTitre.getFont().deriveFont(Font.BOLD, 13f));
            lblTitre.setForeground(TEXTE_PRINCIPAL);

            lblInfos.setFont(lblInfos.getFont().deriveFont(11f));
            lblInfos.setForeground(TEXTE_SECONDAIRE);

            JPanel texte = new JPanel();
            texte.setLayout(new BoxLayout(texte, BoxLayout.Y_AXIS));
            texte.setOpaque(false);
            texte.add(lblTitre);
            texte.add(Box.createVerticalStrut(4));
            texte.add(lblInfos);

            add(lblImage, BorderLayout.WEST);
            add(texte, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends VueDTO> list,
                VueDTO value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            if (value != null) {
                lblTitre.setText(value.getNom());
                lblInfos.setText("<html>Page " + value.getNumeroPage()
        + " • " + value.getStatutTexte()
        + "</html>");

                if (value.getMiniature() != null) {
                    Image image = value.getMiniature().getScaledInstance(82, 82, Image.SCALE_SMOOTH);
                    lblImage.setIcon(new ImageIcon(image));
                    lblImage.setText("");
                } else {
                    lblImage.setIcon(null);
                    lblImage.setText("—");
                }
            } else {
                lblTitre.setText("");
                lblInfos.setText("");
                lblImage.setIcon(null);
                lblImage.setText("");
            }

            if (isSelected) {
                setBackground(BLEU_CLAIR);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BLEU, 1, true),
                        new EmptyBorder(8, 8, 8, 8)
                ));
            } else {
                setBackground(Color.WHITE);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORD_CARTE, 1, true),
                        new EmptyBorder(8, 8, 8, 8)
                ));
            }

            return this;
        }
    }
    
    private void actionFermerProjet() {
    if (!controleur.aUnProjetCharge()) {
        setStatus("Aucun projet à fermer.");
        log("Aucun projet à fermer.");
        return;
    }

    controleur.fermerProjet();
    modeleMiniatures.clear();
    panneauPlan.effacerPlacementsSimulationCourante();
    panneauPlan.effacerRectangleTemporaire();
    panneauPlan.setMode(JPanelPlan.MODE_PLAN);

    txtResultats.setText("");
    txtDetailsVue.setText("");
    txtDetailsZone.setText("");

    lblResultatResume.setText("Aucun résultat");
    lblResultatCout.setText("0.00 $");
    lblResultatBlocs.setText("0");
    lblResultatPages.setText("0");
    lblResultatZones.setText("0");
    lblResultatSurface.setText("0.00");
    lblResultatPerimetre.setText("0.00");
    lblResultatPertes.setText("0");
    lblResultatTauxPerte.setText("0.00 %");

    setStatus("Projet fermé.");
    log("Projet fermé.");
    rafraichir();
}
}