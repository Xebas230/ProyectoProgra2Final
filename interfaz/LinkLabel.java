package interfaz;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.font.TextAttribute;
import java.util.HashMap;
import java.util.Map;

public class LinkLabel extends JLabel {
    private ActionListener actionListener;
    private Color linkColor;
    private Color hoverColor;
    private Color visitedColor;
    private boolean isVisited;
    private Font originalFont;
    private Font underlinedFont;

    public LinkLabel(String text, Color linkColor, Color hoverColor) {
        super(text);
        this.linkColor = linkColor;
        this.hoverColor = hoverColor;
        this.visitedColor = linkColor;
        this.isVisited = false;
        
        setupFont();
        setupUI();
        setupListeners();
    }

    private void setupFont() {
        originalFont = getFont();
        Map<TextAttribute, Object> attributes = new HashMap<>(originalFont.getAttributes());
        attributes.put(TextAttribute.UNDERLINE, -1);
        underlinedFont = new Font(attributes);
    }

    private void setupUI() {
        setForeground(linkColor);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(originalFont);
    }

    private void setupListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setForeground(hoverColor);
                setFont(underlinedFont);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setForeground(isVisited ? visitedColor : linkColor);
                setFont(originalFont);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (actionListener != null) {
                    isVisited = true;
                    setForeground(visitedColor);
                    actionListener.actionPerformed(new ActionEvent(LinkLabel.this, ActionEvent.ACTION_PERFORMED, "link_clicked"));
                }
            }
        });
    }

    public void addActionListener(ActionListener listener) {
        this.actionListener = listener;
    }

    public void setLinkColor(Color color) {
        this.linkColor = color;
        if (!isVisited) {
            setForeground(color);
        }
    }

    public void setHoverColor(Color color) {
        this.hoverColor = color;
    }

    public void setVisitedColor(Color color) {
        this.visitedColor = color;
    }

    public void resetVisitedState() {
        this.isVisited = false;
        setForeground(linkColor);
    }
}
