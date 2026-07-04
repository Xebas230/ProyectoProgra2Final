package interfaz;

import javax.swing.*;
import java.awt.*;

public class RoundedButton extends JButton {
    private Color bgColor;
    private Color fgColor;

    public RoundedButton(String text) {
        this(text, Color.WHITE, UIStyle.PRIMARY);
    }

    public RoundedButton(String text, Color bg, Color fg) {
        super(text);
        this.bgColor = bg;
        this.fgColor = fg;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(fgColor);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(UIStyle.getPrimaryFont(13f));
        setPreferredSize(new Dimension(150, 28));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        Color base = (bgColor != null) ? bgColor : Color.decode("#1E1B4B");
        // Draw solid rounded background (no gradient)
        g2.setColor(base);
        g2.fillRoundRect(0, 0, w, h, 18, 18);
        // Draw border
        g2.setColor(base.darker());
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w-1, h-1, 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}
