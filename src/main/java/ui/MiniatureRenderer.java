package ui;

import dto.VueDTO;

import javax.swing.*;
import java.awt.*;

public class MiniatureRenderer extends JPanel implements ListCellRenderer<VueDTO> {

    private static final Color TEXTE_PRINCIPAL = new Color(15, 23, 42);
    private static final Color TEXTE_SECONDAIRE = new Color(71, 85, 105);
    private static final Color BLEU = new Color(37, 99, 235);
    private static final Color BLEU_CLAIR = new Color(219, 234, 254);
    private static final Color VERT = new Color(22, 163, 74);
    private static final Color VERT_CLAIR = new Color(220, 252, 231);
    private static final Color ORANGE = new Color(234, 88, 12);
    private static final Color ORANGE_CLAIR = new Color(255, 237, 213);
    private static final Color BORD = new Color(226, 232, 240);

    private final JLabel imageLabel = new JLabel();
    private final JLabel texteLabel = new JLabel();

    public MiniatureRenderer() {
        setLayout(new BorderLayout(12, 8));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        add(imageLabel, BorderLayout.WEST);
        add(texteLabel, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    @Override
    public Component getListCellRendererComponent(
            JList<? extends VueDTO> list,
            VueDTO value,
            int index,
            boolean isSelected,
            boolean cellHasFocus
    ) {
        if (value == null) {
            texteLabel.setText("");
            imageLabel.setIcon(null);
            return this;
        }

        if (value.getMiniature() != null) {
            Image image = value.getMiniature().getScaledInstance(76, 76, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(image));
        } else {
            imageLabel.setIcon(null);
        }

        String badgeFond = value.isPrete() ? "#DCFCE7" : "#FFEDD5";
        String badgeTexte = value.isPrete() ? "#166534" : "#C2410C";
        String statut = value.getStatutTexte();
        String echelleTexte = value.isEchelleDefinie() ? "Échelle : " + value.getEchelle() : "Échelle non définie";
        String rognageTexte = value.isRognee() ? "Rognée" : "Originale";

        texteLabel.setText(
                "<html><div style='padding:2px;width:240px'>" +
                        "<div style='font-weight:700;color:#0F172A;font-size:13px'>" + value.getNom() + "</div>" +
                        "<div style='color:#475569;font-size:11px;margin-top:2px'>Page " + value.getNumeroPage() + "</div>" +
                        "<div style='color:#475569;font-size:11px;margin-top:4px'>" + rognageTexte + "</div>" +
                        "<div style='color:#475569;font-size:11px;margin-top:2px'>" + echelleTexte + "</div>" +
                        "<div style='margin-top:6px'>" +
                        "<span style='background:" + badgeFond + ";color:" + badgeTexte +
                        ";padding:4px 8px;border-radius:8px;font-weight:700;font-size:11px'>" +
                        statut +
                        "</span></div></div></html>"
        );

        if (isSelected) {
            setBackground(BLEU_CLAIR);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BLEU, 2, true),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
        } else {
            setBackground(value.isPrete() ? VERT_CLAIR : Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORD, 1, true),
                    BorderFactory.createEmptyBorder(9, 9, 9, 9)
            ));
        }

        setOpaque(true);
        return this;
    }
}