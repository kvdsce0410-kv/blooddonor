package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Anti-aliased vector UI icons painted with Java2D so no emojis are used anywhere.
 */
public final class VectorIcons {

    public enum Kind {
        HOME, PROFILE, SEARCH, BLOOD_DROP, ANNOUNCEMENT, CAMP, SETTINGS, LOGOUT,
        BELL, DONORS, HEART, WARNING, PHONE, LOCATION, LOCK, SHIELD, TRASH, EDIT,
        CAMERA, CLOCK, CHECK, STOCK, REPORT, PLUS, INFO, EYE, TOGGLE
    }

    private VectorIcons() {
    }

    public static Icon create(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color color;

        VectorIcon(Kind kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(color);
            float stroke = Math.max(1.5f, size / 11f);
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double s = size;

            switch (kind) {
                case HOME -> {
                    GeneralPath roof = new GeneralPath();
                    roof.moveTo(s * 0.14, s * 0.48);
                    roof.lineTo(s * 0.50, s * 0.16);
                    roof.lineTo(s * 0.86, s * 0.48);
                    g2.draw(roof);
                    GeneralPath body = new GeneralPath();
                    body.moveTo(s * 0.24, s * 0.43);
                    body.lineTo(s * 0.24, s * 0.84);
                    body.lineTo(s * 0.76, s * 0.84);
                    body.lineTo(s * 0.76, s * 0.43);
                    g2.draw(body);
                    g2.draw(new RoundRectangle2D.Double(s * 0.42, s * 0.57, s * 0.16, s * 0.27, 2, 2));
                }
                case PROFILE -> {
                    g2.fill(new Ellipse2D.Double(s * 0.32, s * 0.14, s * 0.36, s * 0.36));
                    g2.fill(new Arc2D.Double(s * 0.16, s * 0.54, s * 0.68, s * 0.48, 0, 180, Arc2D.PIE));
                }
                case SEARCH -> {
                    g2.draw(new Ellipse2D.Double(s * 0.16, s * 0.16, s * 0.50, s * 0.50));
                    g2.draw(new Line2D.Double(s * 0.59, s * 0.59, s * 0.84, s * 0.84));
                }
                case BLOOD_DROP -> {
                    GeneralPath drop = new GeneralPath();
                    drop.moveTo(s * 0.50, s * 0.12);
                    drop.curveTo(s * 0.76, s * 0.44, s * 0.82, s * 0.58, s * 0.82, s * 0.68);
                    drop.curveTo(s * 0.82, s * 0.84, s * 0.68, s * 0.90, s * 0.50, s * 0.90);
                    drop.curveTo(s * 0.32, s * 0.90, s * 0.18, s * 0.84, s * 0.18, s * 0.68);
                    drop.curveTo(s * 0.18, s * 0.58, s * 0.24, s * 0.44, s * 0.50, s * 0.12);
                    drop.closePath();
                    g2.fill(drop);
                }
                case ANNOUNCEMENT -> {
                    GeneralPath horn = new GeneralPath();
                    horn.moveTo(s * 0.18, s * 0.42);
                    horn.lineTo(s * 0.68, s * 0.22);
                    horn.lineTo(s * 0.68, s * 0.72);
                    horn.lineTo(s * 0.18, s * 0.56);
                    horn.closePath();
                    g2.fill(horn);
                    g2.draw(new Line2D.Double(s * 0.30, s * 0.58, s * 0.36, s * 0.82));
                    g2.draw(new Arc2D.Double(s * 0.66, s * 0.33, s * 0.20, s * 0.28, -55, 110, Arc2D.OPEN));
                }
                case CAMP -> {
                    g2.draw(new RoundRectangle2D.Double(s * 0.14, s * 0.22, s * 0.72, s * 0.64, s * 0.12, s * 0.12));
                    g2.draw(new Line2D.Double(s * 0.14, s * 0.40, s * 0.86, s * 0.40));
                    g2.draw(new Line2D.Double(s * 0.33, s * 0.14, s * 0.33, s * 0.28));
                    g2.draw(new Line2D.Double(s * 0.67, s * 0.14, s * 0.67, s * 0.28));
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.52, s * 0.50, s * 0.74));
                    g2.draw(new Line2D.Double(s * 0.39, s * 0.63, s * 0.61, s * 0.63));
                }
                case SETTINGS -> {
                    g2.draw(new Ellipse2D.Double(s * 0.34, s * 0.34, s * 0.32, s * 0.32));
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        g2.draw(new Line2D.Double(
                                s * 0.5 + Math.cos(a) * s * 0.24,
                                s * 0.5 + Math.sin(a) * s * 0.24,
                                s * 0.5 + Math.cos(a) * s * 0.38,
                                s * 0.5 + Math.sin(a) * s * 0.38));
                    }
                }
                case LOGOUT -> {
                    g2.draw(new RoundRectangle2D.Double(s * 0.16, s * 0.18, s * 0.42, s * 0.64, 3, 3));
                    g2.draw(new Line2D.Double(s * 0.44, s * 0.50, s * 0.84, s * 0.50));
                    g2.draw(new Line2D.Double(s * 0.68, s * 0.34, s * 0.84, s * 0.50));
                    g2.draw(new Line2D.Double(s * 0.68, s * 0.66, s * 0.84, s * 0.50));
                }
                case BELL -> {
                    GeneralPath bell = new GeneralPath();
                    bell.moveTo(s * 0.24, s * 0.68);
                    bell.lineTo(s * 0.30, s * 0.34);
                    bell.curveTo(s * 0.32, s * 0.18, s * 0.68, s * 0.18, s * 0.70, s * 0.34);
                    bell.lineTo(s * 0.76, s * 0.68);
                    bell.closePath();
                    g2.draw(bell);
                    g2.draw(new Line2D.Double(s * 0.16, s * 0.68, s * 0.84, s * 0.68));
                    g2.fill(new Ellipse2D.Double(s * 0.43, s * 0.72, s * 0.14, s * 0.14));
                }
                case DONORS -> {
                    g2.fill(new Ellipse2D.Double(s * 0.36, s * 0.18, s * 0.28, s * 0.28));
                    g2.fill(new Arc2D.Double(s * 0.26, s * 0.50, s * 0.48, s * 0.38, 0, 180, Arc2D.PIE));
                    g2.fill(new Ellipse2D.Double(s * 0.14, s * 0.26, s * 0.20, s * 0.20));
                    g2.fill(new Arc2D.Double(s * 0.08, s * 0.52, s * 0.32, s * 0.28, 0, 180, Arc2D.PIE));
                    g2.fill(new Ellipse2D.Double(s * 0.66, s * 0.26, s * 0.20, s * 0.20));
                    g2.fill(new Arc2D.Double(s * 0.60, s * 0.52, s * 0.32, s * 0.28, 0, 180, Arc2D.PIE));
                }
                case HEART -> {
                    GeneralPath h = new GeneralPath();
                    h.moveTo(s * 0.50, s * 0.84);
                    h.curveTo(s * 0.12, s * 0.60, s * 0.12, s * 0.24, s * 0.34, s * 0.22);
                    h.curveTo(s * 0.44, s * 0.21, s * 0.50, s * 0.32, s * 0.50, s * 0.32);
                    h.curveTo(s * 0.50, s * 0.32, s * 0.56, s * 0.21, s * 0.66, s * 0.22);
                    h.curveTo(s * 0.88, s * 0.24, s * 0.88, s * 0.60, s * 0.50, s * 0.84);
                    h.closePath();
                    g2.fill(h);
                }
                case WARNING -> {
                    GeneralPath tri = new GeneralPath();
                    tri.moveTo(s * 0.50, s * 0.16);
                    tri.lineTo(s * 0.88, s * 0.82);
                    tri.lineTo(s * 0.12, s * 0.82);
                    tri.closePath();
                    g2.fill(tri);
                    g2.setColor(AppTheme.WHITE);
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.38, s * 0.50, s * 0.58));
                    g2.fill(new Ellipse2D.Double(s * 0.46, s * 0.66, s * 0.08, s * 0.08));
                }
                case PHONE -> {
                    g2.draw(new RoundRectangle2D.Double(s * 0.28, s * 0.14, s * 0.44, s * 0.72, 6, 6));
                    g2.fill(new Ellipse2D.Double(s * 0.46, s * 0.72, s * 0.08, s * 0.08));
                }
                case LOCATION -> {
                    GeneralPath pin = new GeneralPath();
                    pin.moveTo(s * 0.50, s * 0.88);
                    pin.curveTo(s * 0.24, s * 0.58, s * 0.22, s * 0.38, s * 0.28, s * 0.26);
                    pin.curveTo(s * 0.38, s * 0.12, s * 0.62, s * 0.12, s * 0.72, s * 0.26);
                    pin.curveTo(s * 0.78, s * 0.38, s * 0.76, s * 0.58, s * 0.50, s * 0.88);
                    pin.closePath();
                    g2.fill(pin);
                    g2.setColor(Color.WHITE);
                    g2.fill(new Ellipse2D.Double(s * 0.40, s * 0.28, s * 0.20, s * 0.20));
                }
                case LOCK -> {
                    g2.draw(new Arc2D.Double(s * 0.30, s * 0.16, s * 0.40, s * 0.36, 0, 180, Arc2D.OPEN));
                    g2.fill(new RoundRectangle2D.Double(s * 0.22, s * 0.42, s * 0.56, s * 0.42, 6, 6));
                }
                case SHIELD -> {
                    GeneralPath sh = new GeneralPath();
                    sh.moveTo(s * 0.50, s * 0.14);
                    sh.lineTo(s * 0.82, s * 0.26);
                    sh.lineTo(s * 0.78, s * 0.58);
                    sh.curveTo(s * 0.72, s * 0.76, s * 0.50, s * 0.88, s * 0.50, s * 0.88);
                    sh.curveTo(s * 0.50, s * 0.88, s * 0.28, s * 0.76, s * 0.22, s * 0.58);
                    sh.lineTo(s * 0.18, s * 0.26);
                    sh.closePath();
                    g2.fill(sh);
                }
                case TRASH -> {
                    g2.draw(new Line2D.Double(s * 0.20, s * 0.28, s * 0.80, s * 0.28));
                    g2.draw(new Line2D.Double(s * 0.38, s * 0.18, s * 0.62, s * 0.18));
                    g2.draw(new RoundRectangle2D.Double(s * 0.26, s * 0.28, s * 0.48, s * 0.56, 4, 4));
                    g2.draw(new Line2D.Double(s * 0.42, s * 0.42, s * 0.42, s * 0.72));
                    g2.draw(new Line2D.Double(s * 0.58, s * 0.42, s * 0.58, s * 0.72));
                }
                case EDIT -> {
                    g2.draw(new Line2D.Double(s * 0.22, s * 0.78, s * 0.72, s * 0.24));
                    g2.draw(new Line2D.Double(s * 0.22, s * 0.78, s * 0.34, s * 0.76));
                    g2.draw(new Line2D.Double(s * 0.62, s * 0.18, s * 0.78, s * 0.32));
                }
                case CAMERA -> {
                    g2.fill(new RoundRectangle2D.Double(s * 0.16, s * 0.30, s * 0.68, s * 0.48, 6, 6));
                    g2.fill(new RoundRectangle2D.Double(s * 0.36, s * 0.20, s * 0.28, s * 0.14, 4, 4));
                    g2.setColor(Color.WHITE);
                    g2.fill(new Ellipse2D.Double(s * 0.38, s * 0.42, s * 0.24, s * 0.24));
                }
                case CLOCK -> {
                    g2.draw(new Ellipse2D.Double(s * 0.16, s * 0.16, s * 0.68, s * 0.68));
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.50, s * 0.50, s * 0.30));
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.50, s * 0.68, s * 0.56));
                }
                case CHECK -> {
                    g2.draw(new Line2D.Double(s * 0.20, s * 0.54, s * 0.42, s * 0.74));
                    g2.draw(new Line2D.Double(s * 0.42, s * 0.74, s * 0.82, s * 0.28));
                }
                case STOCK -> {
                    g2.draw(new RoundRectangle2D.Double(s * 0.26, s * 0.22, s * 0.48, s * 0.64, 8, 8));
                    g2.draw(new Line2D.Double(s * 0.42, s * 0.14, s * 0.58, s * 0.14));
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.40, s * 0.50, s * 0.66));
                    g2.draw(new Line2D.Double(s * 0.38, s * 0.53, s * 0.62, s * 0.53));
                }
                case REPORT -> {
                    g2.fill(new RoundRectangle2D.Double(s * 0.18, s * 0.54, s * 0.16, s * 0.30, 3, 3));
                    g2.fill(new RoundRectangle2D.Double(s * 0.42, s * 0.36, s * 0.16, s * 0.48, 3, 3));
                    g2.fill(new RoundRectangle2D.Double(s * 0.66, s * 0.20, s * 0.16, s * 0.64, 3, 3));
                }
                case PLUS -> {
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.20, s * 0.50, s * 0.80));
                    g2.draw(new Line2D.Double(s * 0.20, s * 0.50, s * 0.80, s * 0.50));
                }
                case INFO -> {
                    g2.fill(new Ellipse2D.Double(s * 0.14, s * 0.14, s * 0.72, s * 0.72));
                    g2.setColor(Color.WHITE);
                    g2.fill(new Ellipse2D.Double(s * 0.46, s * 0.28, s * 0.08, s * 0.08));
                    g2.draw(new Line2D.Double(s * 0.50, s * 0.44, s * 0.50, s * 0.70));
                }
                case EYE -> {
                    g2.draw(new Arc2D.Double(s * 0.14, s * 0.24, s * 0.72, s * 0.52, 0, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Double(s * 0.14, s * 0.24, s * 0.72, s * 0.52, 180, 180, Arc2D.OPEN));
                    g2.fill(new Ellipse2D.Double(s * 0.40, s * 0.40, s * 0.20, s * 0.20));
                }
                case TOGGLE -> {
                    g2.draw(new RoundRectangle2D.Double(s * 0.14, s * 0.30, s * 0.72, s * 0.40, s * 0.40, s * 0.40));
                    g2.fill(new Ellipse2D.Double(s * 0.52, s * 0.36, s * 0.28, s * 0.28));
                }
            }
            g2.dispose();
        }
    }
}
