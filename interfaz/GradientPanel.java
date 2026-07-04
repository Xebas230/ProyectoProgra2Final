package interfaz;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.LinearGradientPaint;

public class GradientPanel extends JPanel {
    private Color c1 = Color.decode("#EAD6EE");
    private Color c2 = Color.decode("#A0F1EA");
    private Color c3 = Color.decode("#A0F1EA");

    public GradientPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        float[] dist = {0.0f, 0.5f, 1.0f};
        Color[] colors = {c1, c2, c3};
        LinearGradientPaint lgp = new LinearGradientPaint(0, 0, w, 0, dist, colors, CycleMethod.NO_CYCLE);
        g2.setPaint(lgp);
        g2.fillRect(0, 0, w, h);
        g2.dispose();
        super.paintComponent(g);
    }
}
