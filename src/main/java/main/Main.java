import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.FenetrePrincipale;

public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup(); // thème moderne
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ScrollBar.thumbArc", 999);

        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale f = new FenetrePrincipale();
            f.initialiserUI();
            f.setVisible(true);
        });
    }
}