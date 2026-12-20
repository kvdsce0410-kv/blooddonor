package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.GeneralPath;
import javax.swing.JPanel;

/**
 * Soft light-pink watercolor wave background with optional ECG heartbeat line,
 * matching the signature look across Donor, Seeker, and Admin screens.
 */
public class PinkWaveHeaderPanel extends JPanel {

    private boolean drawEcgLine = false;
    private boolean topToBottomWash = false;

    public PinkWaveHeaderPanel() {
        setOpaque(true);
        setBackground(AppTheme.LIGHT_PINK_BG);
    }

    public PinkWaveHeaderPanel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(AppTheme.LIGHT_PINK_BG);
    }

    public void setDrawEcgLine(boolean drawEcgLine) {
        this.drawEcgLine = drawEcgLine;
        repaint();
    }

    public void setTopToBottomWash(boolean topToBottomWash) {
        this.topToBottomWash = topToBottomWash;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Soft white-to-pink ambient gradient wash
        Color start = topToBottomWash ? new Color(0xFF, 0xFA, 0xFB) : new Color(0xFF, 0xF7, 0xF8);
        Color end = new Color(0xFF, 0xEB, 0xEE);
        g2.setPaint(new GradientPaint(0, 0, start, w, h, end));
        g2.fillRect(0, 0, w, h);

        // Decorative translucent pink ribbon waves matching the reference backgrounds
        g2.setColor(new Color(0xFB, 0xD2, 0xD8, 90));
        GeneralPath wave1 = new GeneralPath();
        wave1.moveTo(w * 0.45, 0);
        wave1.curveTo(w * 0.65, h * 0.25, w * 0.85, h * 0.05, w, h * 0.35);
        wave1.lineTo(w, 0);
        wave1.closePath();
        g2.fill(wave1);

        g2.setColor(new Color(0xF9, 0xC6, 0xCE, 70));
        GeneralPath wave2 = new GeneralPath();
        wave2.moveTo(0, h * 0.72);
        wave2.curveTo(w * 0.30, h * 0.58, w * 0.65, h * 0.95, w, h * 0.68);
        wave2.lineTo(w, h);
        wave2.lineTo(0, h);
        wave2.closePath();
        g2.fill(wave2);

        if (drawEcgLine) {
            paintEcg(g2, (int) (w * 0.55), (int) (h * 0.52), (int) (w * 0.42), 26);
        }

        g2.dispose();
    }

    public static void paintEcg(Graphics2D g2, int startX, int baselineY, int width, int amp) {
        g2.setColor(new Color(0xE5, 0x09, 0x20, 150));
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        GeneralPath p = new GeneralPath();
        p.moveTo(startX, baselineY);
        double step = width / 12.0;
        p.lineTo(startX + step * 2.0, baselineY);
        p.lineTo(startX + step * 2.6, baselineY - amp * 0.25);
        p.lineTo(startX + step * 3.2, baselineY);
        p.lineTo(startX + step * 3.6, baselineY + amp * 0.28);
        p.lineTo(startX + step * 4.2, baselineY - amp);
        p.lineTo(startX + step * 4.8, baselineY + amp * 0.55);
        p.lineTo(startX + step * 5.3, baselineY);
        p.lineTo(startX + step * 6.2, baselineY - amp * 0.22);
        p.lineTo(startX + step * 7.0, baselineY);
        p.lineTo(startX + width, baselineY);
        g2.draw(p);
    }
}
