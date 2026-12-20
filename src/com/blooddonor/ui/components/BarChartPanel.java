package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

/**
 * Glossy red bar chart with trend line overlay matching the Admin Report screen.
 */
public class BarChartPanel extends JPanel {

    private Map<String, Integer> series = new LinkedHashMap<>();

    public BarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(480, 250));
    }

    public void setSeries(Map<String, Integer> series) {
        this.series = series == null ? new LinkedHashMap<>() : new LinkedHashMap<>(series);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padL = 44;
        int padR = 24;
        int padT = 26;
        int padB = 42;
        int plotW = Math.max(40, w - padL - padR);
        int plotH = Math.max(40, h - padT - padB);

        // Baseline and horizontal guides
        g2.setColor(new Color(0xF3, 0xDF, 0xE2));
        for (int i = 0; i <= 4; i++) {
            int gy = padT + (plotH * i) / 4;
            g2.drawLine(padL, gy, padL + plotW, gy);
        }

        if (series.isEmpty()) {
            g2.setFont(AppTheme.FONT_BODY);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.drawString("No data records available for this report yet.", padL + 20, padT + plotH / 2);
            g2.dispose();
            return;
        }

        int maxVal = 1;
        for (int v : series.values()) {
            if (v > maxVal) {
                maxVal = v;
            }
        }

        int n = series.size();
        int slotW = plotW / Math.max(1, n);
        int barW = Math.min(38, Math.max(16, (int) (slotW * 0.54)));

        GeneralPath trendPath = new GeneralPath();
        int idx = 0;
        FontMetrics fm = g2.getFontMetrics(AppTheme.FONT_SMALL_BOLD);

        for (Map.Entry<String, Integer> entry : series.entrySet()) {
            int val = entry.getValue();
            int barH = (int) Math.round(((double) val / maxVal) * (plotH - 12));
            int bx = padL + idx * slotW + (slotW - barW) / 2;
            int by = padT + plotH - barH;

            // Glossy red 3D bar
            g2.setPaint(new GradientPaint(bx, by, new Color(0xFF, 0x4A, 0x5A), bx, by + Math.max(1, barH), AppTheme.DARK_RED));
            g2.fill(new RoundRectangle2D.Double(bx, by, barW, Math.max(4, barH), 8, 8));

            // Value above bar
            g2.setFont(AppTheme.FONT_SMALL_BOLD);
            g2.setColor(AppTheme.TEXT_DARK);
            String valStr = String.valueOf(val);
            g2.drawString(valStr, bx + (barW - fm.stringWidth(valStr)) / 2, Math.max(14, by - 6));

            // Category label
            g2.setFont(AppTheme.FONT_SMALL);
            g2.setColor(AppTheme.TEXT_MUTED);
            String key = entry.getKey();
            int kw = g2.getFontMetrics().stringWidth(key);
            g2.drawString(key, bx + (barW - kw) / 2, padT + plotH + 18);

            double cx = bx + barW / 2.0;
            double cy = by - 2;
            if (idx == 0) {
                trendPath.moveTo(cx, cy);
            } else {
                trendPath.lineTo(cx, cy);
            }
            idx++;
        }

        // Red trend line & nodes matching Admin Report reference
        if (series.size() > 1) {
            g2.setColor(new Color(0xE5, 0x09, 0x20, 170));
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(trendPath);

            idx = 0;
            for (Integer val : series.values()) {
                int barH = (int) Math.round(((double) val / maxVal) * (plotH - 12));
                int bx = padL + idx * slotW + (slotW - barW) / 2;
                int by = padT + plotH - barH;
                double cx = bx + barW / 2.0;
                double cy = by - 2;
                g2.setColor(AppTheme.PRIMARY_RED);
                g2.fill(new Ellipse2D.Double(cx - 4, cy - 4, 8, 8));
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(cx - 2, cy - 2, 4, 4));
                idx++;
            }
        }

        g2.dispose();
    }
}
