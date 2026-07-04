package interfaz;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.*;

public class SidebarMenu extends JPanel {
    private static final int EXPANDED_WIDTH = 200;
    private static final int COLLAPSED_WIDTH = 50;
    private static final int ITEM_HEIGHT = 50;

    private JButton toggleButton;
    private JPanel menuItemsPanel;
    private boolean isExpanded = true;
    private Map<String, MenuItem> menuItems = new LinkedHashMap<>();
    private Map<String, JButton> itemButtons = new LinkedHashMap<>();
    private String selectedItemId;
    private Map<String, ActionListener> itemListeners = new HashMap<>();

    public SidebarMenu() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.PRIMARY);
        setPreferredSize(new Dimension(EXPANDED_WIDTH, 400));

        createToggleButton();
        createMenuPanel();
        add(toggleButton, BorderLayout.NORTH);
        add(new JScrollPane(menuItemsPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);
    }

    private void createToggleButton() {
        toggleButton = new JButton("☰");
        toggleButton.setFont(UIStyle.getPrimaryFont(18));
        toggleButton.setPreferredSize(new Dimension(EXPANDED_WIDTH, 40));
        toggleButton.setBackground(UIStyle.PRIMARY);
        toggleButton.setForeground(UIStyle.LIGHT);
        toggleButton.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        toggleButton.setFocusPainted(false);
        toggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleButton.addActionListener(e -> toggleSidebar());
    }

    private void createMenuPanel() {
        menuItemsPanel = new JPanel();
        menuItemsPanel.setLayout(new BoxLayout(menuItemsPanel, BoxLayout.Y_AXIS));
        menuItemsPanel.setBackground(UIStyle.PRIMARY);
        menuItemsPanel.setOpaque(true);
    }

    public void addMenuItem(String id, String label, String icon, ActionListener listener) {
        MenuItem item = new MenuItem(id, label, icon);
        menuItems.put(id, item);
        itemListeners.put(id, listener);

        JButton itemButton = createItemButton(id, item);
        itemButtons.put(id, itemButton);
        menuItemsPanel.add(itemButton);
        menuItemsPanel.add(Box.createVerticalStrut(5));
    }

    private JButton createItemButton(String id, MenuItem item) {
        JButton btn = new JButton();
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, ITEM_HEIGHT));
        btn.setPreferredSize(new Dimension(EXPANDED_WIDTH, ITEM_HEIGHT));
        btn.setBackground(UIStyle.PRIMARY);
        btn.setForeground(UIStyle.LIGHT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(true);
        btn.setFont(UIStyle.getPrimaryFont(12));

        updateButtonDisplay(btn, item);

        btn.addActionListener(e -> {
            selectMenuItem(id, btn);
            ActionListener listener = itemListeners.get(id);
            if (listener != null) {
                listener.actionPerformed(e);
            }
        });

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!id.equals(selectedItemId)) {
                    btn.setBackground(new Color(39, 97, 116, 200));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!id.equals(selectedItemId)) {
                    btn.setBackground(UIStyle.PRIMARY);
                }
            }
        });

        return btn;
    }

    private void updateButtonDisplay(JButton btn, MenuItem item) {
        if (isExpanded) {
            btn.setText(item.icon + "  " + item.label);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            btn.setText(item.icon);
            btn.setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    private void selectMenuItem(String id, JButton btn) {
        // Deseleccionar anterior
        if (selectedItemId != null && itemButtons.containsKey(selectedItemId)) {
            itemButtons.get(selectedItemId).setBackground(UIStyle.PRIMARY);
        }
        selectedItemId = id;
        btn.setBackground(UIStyle.ACCENT);
    }

    private void toggleSidebar() {
        isExpanded = !isExpanded;

        int newWidth = isExpanded ? EXPANDED_WIDTH : COLLAPSED_WIDTH;
        setPreferredSize(new Dimension(newWidth, getHeight()));
        toggleButton.setPreferredSize(new Dimension(newWidth, 40));

        // Actualizar todos los botones
        for (String id : itemButtons.keySet()) {
            JButton btn = itemButtons.get(id);
            MenuItem item = menuItems.get(id);
            btn.setPreferredSize(new Dimension(newWidth, ITEM_HEIGHT));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, ITEM_HEIGHT));
            updateButtonDisplay(btn, item);
        }

        menuItemsPanel.revalidate();
        menuItemsPanel.repaint();
        SwingUtilities.getWindowAncestor(this).revalidate();
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void clearMenu() {
        menuItems.clear();
        itemButtons.clear();
        itemListeners.clear();
        menuItemsPanel.removeAll();
        selectedItemId = null;
    }

    private static class MenuItem {
        String id;
        String label;
        String icon;

        MenuItem(String id, String label, String icon) {
            this.id = id;
            this.label = label;
            this.icon = icon;
        }
    }
}
