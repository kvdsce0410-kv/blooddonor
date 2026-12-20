package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Reusable rounded card panel with soft drop shadow, optional gradient tint, and crisp border.
 */
public class RoundedPanel extends JPanel {

    private int cornerRadius = 16;
    private Color fillColor = AppTheme.WHITE;
    private Color gradientEndColor = null;
    private Color borderColor = AppTheme.BORDER_LIGHT;
    private boolean showShadow = true;
    private int shadowSize = 4;

    public RoundedPanel() {
        this(16, AppTheme.WHITE);
    }

    public RoundedPanel(int cornerRadius, Color fillColor) {
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout, int cornerRadius, Color fillColor) {
        super(layout);
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        setOpaque(false);
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setGradient(Color start, Color end) {
        this.fillColor = start;
        this.gradientEndColor = end;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setShowShadow(boolean showShadow) {
        this.showShadow = showShadow;
        repaint();
    }

    public void setContentPadding(int top, int left, int bottom, int right) {
        int s = showShadow ? shadowSize : 0;
        setBorder(new EmptyBorder(top + 1, left + 1, bottom + s + 1, right + s + 1));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int s = showShadow ? shadowSize : 0;
        int w = getWidth() - s - 1;
        int h = getHeight() - s - 1;

        if (w > 0 && h > 0) {
            if (showShadow) {
                for (int i = s; i >= 1; i--) {
                    int alpha = Math.max(4, 16 - i * 3);
                    g2.setColor(new Color(180, 70, 85, alpha));
                    g2.fill(new RoundRectangle2D.Double(i * 0.5, i * 0.9, w, h, cornerRadius, cornerRadius));
                }
            }

            RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w, h, cornerRadius, cornerRadius);
            if (gradientEndColor != null) {
                g2.setPaint(new GradientPaint(0, 0, fillColor, w, h, gradientEndColor));
            } else {
                g2.setColor(fillColor);
            }
            g2.fill(shape);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(shape);
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Insets getInsets() {
        Insets ins = super.getInsets();
        if (ins.top == 0 && ins.left == 0 && ins.bottom == 0 && ins.right == 0 && showShadow) {
            return new Insets(2, 2, shadowSize + 2, shadowSize + 2);
        }
        return ins;
    }
}
