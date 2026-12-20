package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * Pill/rounded button matching the glossy red, green, blue, and white outline buttons in the UI references.
 */
public class RoundedButton extends JButton {

    private Color baseColor;
    private Color hoverColor;
    private Color gradientTop;
    private Color gradientBottom;
    private Color outlineColor;
    private int cornerRadius = 18;
    private boolean hovered = false;

    public RoundedButton(String text) {
        this(text, AppTheme.PRIMARY_RED, AppTheme.DARK_RED, AppTheme.WHITE);
    }

    public RoundedButton(String text, Color baseColor, Color hoverColor, Color fgColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.gradientTop = baseColor;
        this.gradientBottom = hoverColor;
        setForeground(fgColor);
        setFont(AppTheme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 18, 9, 18));
        setIconTextGap(8);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public static RoundedButton primaryRed(String text) {
        return new RoundedButton(text, AppTheme.PRIMARY_RED, AppTheme.DARK_RED, Color.WHITE);
    }

    public static RoundedButton successGreen(String text) {
        return new RoundedButton(text, new Color(0x1C, 0x9F, 0x50), AppTheme.SUCCESS_GREEN, Color.WHITE);
    }

    public static RoundedButton infoBlue(String text) {
        return new RoundedButton(text, new Color(0x28, 0x87, 0xE6), AppTheme.INFO_BLUE, Color.WHITE);
    }

    public static RoundedButton outlinePink(String text) {
        RoundedButton btn = new RoundedButton(text, Color.WHITE, new Color(0xFF, 0xF0, 0xF2), AppTheme.PRIMARY_RED);
        btn.setOutlineColor(AppTheme.BORDER_LIGHT);
        return btn;
    }

    public static RoundedButton outlineGray(String text) {
        RoundedButton btn = new RoundedButton(text, Color.WHITE, new Color(0xF5, 0xF5, 0xF7), AppTheme.TEXT_DARK);
        btn.setOutlineColor(new Color(0xDC, 0xDC, 0xE2));
        return btn;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setOutlineColor(Color outlineColor) {
        this.outlineColor = outlineColor;
        repaint();
    }

    public void setColors(Color base, Color hover, Color fg) {
        this.baseColor = base;
        this.hoverColor = hover;
        this.gradientTop = base;
        this.gradientBottom = hover;
        setForeground(fg);
        repaint();
    }

    public void setButtonFont(Font font) {
        setFont(font);
    }

    public void setButtonIcon(Icon icon) {
        setIcon(icon);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth() - 1;
        int h = getHeight() - 1;
        RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w, h, cornerRadius, cornerRadius);

        if (!isEnabled()) {
            g2.setColor(new Color(0xDC, 0xDC, 0xE0));
            g2.fill(shape);
        } else if (outlineColor != null) {
            g2.setColor(hovered ? hoverColor : baseColor);
            g2.fill(shape);
            g2.setColor(outlineColor);
            g2.draw(shape);
        } else {
            Color c1 = hovered ? hoverColor : gradientTop;
            Color c2 = hovered ? baseColor.darker() : gradientBottom;
            g2.setPaint(new GradientPaint(0, 0, c1, 0, h, c2));
            g2.fill(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
