package edu.college.sms.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

final class UiStyles {
    static final Color NAVY = new Color(22, 36, 58);
    static final Color BLUE = new Color(39, 104, 214);
    static final Color TEXT = new Color(45, 55, 72);
    static final Color MUTED = new Color(112, 124, 142);
    static final Color BACKGROUND = new Color(245, 247, 251);
    static final Color BORDER = new Color(224, 230, 238);

    private UiStyles() {
    }

    static void configureDefaults() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", new Color(222, 234, 252));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
    }

    static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        button.setBackground(primary ? BLUE : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setOpaque(true);
    }

    static void styleInput(JComponent component) {
        component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }
}
