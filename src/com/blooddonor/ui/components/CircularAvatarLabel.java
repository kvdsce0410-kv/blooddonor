package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.JLabel;

/**
 * Circular clipped profile avatar with soft border and optional camera edit badge.
 */
public class CircularAvatarLabel extends JLabel {

    private int diameter;
    private BufferedImage avatarImage;
    private boolean showCameraBadge = false;
    private String initials = "U";

    public CircularAvatarLabel(int diameter) {
        this.diameter = diameter;
        setPreferredSize(new Dimension(diameter + 8, diameter + 8));
        setMinimumSize(new Dimension(diameter + 8, diameter + 8));
        setMaximumSize(new Dimension(diameter + 8, diameter + 8));
    }

    public void setAvatarImage(Image img) {
        if (img == null) {
            this.avatarImage = null;
        } else {
            // Convert to BufferedImage first so we can use multi-step HQ scaling
            int iw = img.getWidth(null);
            int ih = img.getHeight(null);
            if (iw <= 0 || ih <= 0) {
                this.avatarImage = null;
                repaint();
                return;
            }

            // Cover-crop: scale so the smaller dimension fills the circle, then centre-crop
            double scale = Math.max((double) diameter / iw, (double) diameter / ih);
            int sw = (int) Math.round(iw * scale);
            int sh = (int) Math.round(ih * scale);

            // Multi-step downscale for crisp result when shrinking large images
            java.awt.image.BufferedImage src;
            if (img instanceof java.awt.image.BufferedImage) {
                src = (java.awt.image.BufferedImage) img;
            } else {
                src = new java.awt.image.BufferedImage(iw, ih, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                Graphics2D tmp = src.createGraphics();
                tmp.drawImage(img, 0, 0, null);
                tmp.dispose();
            }

            // Downscale in halving steps for maximum sharpness
            java.awt.image.BufferedImage scaled = multiStepScale(src, sw, sh);

            // Clip into circle
            java.awt.image.BufferedImage bi = new java.awt.image.BufferedImage(diameter, diameter, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = bi.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,  RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,      RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
            g2.setClip(new Ellipse2D.Double(0, 0, diameter, diameter));
            g2.drawImage(scaled, (diameter - sw) / 2, (diameter - sh) / 2, null);
            g2.dispose();
            this.avatarImage = bi;
        }
        repaint();
    }

    private static java.awt.image.BufferedImage multiStepScale(java.awt.image.BufferedImage src, int tw, int th) {
        int cw = src.getWidth(), ch = src.getHeight();
        java.awt.image.BufferedImage current = src;
        while (cw > tw * 2 || ch > th * 2) {
            int nw = Math.max(tw, cw / 2);
            int nh = Math.max(th, ch / 2);
            java.awt.image.BufferedImage step = new java.awt.image.BufferedImage(nw, nh, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = step.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(current, 0, 0, nw, nh, null);
            g2.dispose();
            current = step; cw = nw; ch = nh;
        }
        if (cw == tw && ch == th) return current;
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(tw, th, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(current, 0, 0, tw, th, null);
        g2.dispose();
        return out;
    }

    public void setInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            this.initials = "U";
        } else {
            String[] parts = name.trim().split("\\s+");
            this.initials = parts.length >= 2
                    ? ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase()
                    : ("" + parts[0].charAt(0)).toUpperCase();
        }
        repaint();
    }

    public void setShowCameraBadge(boolean showCameraBadge) {
        this.showCameraBadge = showCameraBadge;
        if (showCameraBadge) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        if (avatarImage != null) {
            g2.drawImage(avatarImage, x, y, null);
        } else {
            g2.setColor(AppTheme.SIDEBAR_ACTIVE_BG);
            g2.fill(new Ellipse2D.Double(x, y, diameter, diameter));
            g2.setColor(AppTheme.PRIMARY_RED);
            g2.setFont(AppTheme.FONT_TITLE);
            int sw = g2.getFontMetrics().stringWidth(initials);
            int sh = g2.getFontMetrics().getAscent();
            g2.drawString(initials, x + (diameter - sw) / 2, y + (diameter + sh) / 2 - 2);
        }

        g2.setColor(new Color(0xF2, 0xD4, 0xD8));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(x, y, diameter, diameter));

        if (showCameraBadge) {
            int badgeSize = Math.max(24, diameter / 4);
            int bx = x + diameter - badgeSize + 2;
            int by = y + diameter - badgeSize + 2;
            g2.setColor(AppTheme.PRIMARY_RED);
            g2.fill(new Ellipse2D.Double(bx, by, badgeSize, badgeSize));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Double(bx, by, badgeSize, badgeSize));
            VectorIcons.create(VectorIcons.Kind.CAMERA, badgeSize - 10, Color.WHITE)
                    .paintIcon(this, g2, bx + 5, by + 5);
        }
        g2.dispose();
    }
}
