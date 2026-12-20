package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Consistent rounded input fields and dropdown styling across all forms.
 */
public final class InputStyler {

    private InputStyler() {
    }

    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner() && placeholder != null && !placeholder.isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x9E, 0x9E, 0xA6));
                    g2.setFont(AppTheme.FONT_BODY);
                    int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                    g2.drawString(placeholder, 12, y);
                    g2.dispose();
                }
            }
        };
        styleTextComponent(field);
        return field;
    }

    public static void styleTextComponent(JTextField field) {
        field.setFont(AppTheme.FONT_BODY);
        field.setForeground(AppTheme.TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(220, 38));
        field.setBorder(roundedFieldBorder());
    }

    public static JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        styleTextComponent(pf);
        return pf;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(AppTheme.FONT_BODY);
        cb.setForeground(AppTheme.TEXT_DARK);
        cb.setBackground(Color.WHITE);
        cb.setPreferredSize(new Dimension(220, 38));
        cb.setBorder(BorderFactory.createLineBorder(new Color(0xE6, 0xC8, 0xCD), 1, true));
        return cb;
    }

    public static Border roundedFieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE6, 0xC8, 0xCD), 1, true),
                new EmptyBorder(6, 11, 6, 11));
    }

    public static void applySize(Component c, int width, int height) {
        c.setPreferredSize(new Dimension(width, height));
        c.setMinimumSize(new Dimension(width, height));
    }
}
