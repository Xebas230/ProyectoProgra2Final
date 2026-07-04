package interfaz;

import javax.swing.*;
import java.awt.*;

public class UIStyle {
    public static Font primaryFont = new Font("SansSerif", Font.PLAIN, 14);
    public static final Color PRIMARY = Color.decode("#276174");
    public static final Color ACCENT = Color.decode("#33C58E");
    public static final Color LIGHT = Color.decode("#FFFFFF");

    public static void apply() {
        // Try to prefer a nicer system font if available
        try {
            Font f = new Font("Segoe UI", Font.PLAIN, 14);
            primaryFont = f;
        } catch (Exception ignored) {}

        UIManager.put("Label.font", primaryFont);
        UIManager.put("Button.font", primaryFont.deriveFont(Font.BOLD, 13f));
        UIManager.put("TextField.font", primaryFont);
        UIManager.put("PasswordField.font", primaryFont);
        UIManager.put("TextArea.font", primaryFont);
        UIManager.put("TitledBorder.font", primaryFont);
    }

    public static Font getPrimaryFont(float size) {
        return primaryFont.deriveFont(size);
    }
}
