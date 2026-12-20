package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Pill-shaped colored status badge (Active, Available to Donate, Pending, In Progress, Completed, Emergency).
 */
public class StatusBadge extends JLabel {

    private Color pillBg;
    private Color pillFg;

    public StatusBadge(String text, Color pillBg, Color pillFg) {
        super(text, SwingConstants.CENTER);
        this.pillBg = pillBg;
        this.pillFg = pillFg;
        setFont(AppTheme.FONT_SMALL_BOLD);
        setForeground(pillFg);
        setOpaque(false);
        setBorder(new EmptyBorder(4, 11, 4, 11));
    }

    public static StatusBadge forStatus(String status) {
        if (status == null) {
            return new StatusBadge("-", AppTheme.BORDER_GRAY, AppTheme.TEXT_MUTED);
        }
        String s = status.trim();
        return switch (s) {
            case "Active", "Available to Donate", "Completed", "Registration Open", "Camp" ->
                    new StatusBadge(s, new Color(0xDC, 0xF7, 0xE6), AppTheme.SUCCESS_GREEN);
            case "Pending" ->
                    new StatusBadge(s, AppTheme.AMBER_BG, AppTheme.AMBER_TEXT);
            case "In Progress", "Awareness" ->
                    new StatusBadge(s, new Color(0xDC, 0xED, 0xFF), AppTheme.INFO_BLUE);
            case "Emergency", "Unavailable", "Inactive", "Cancelled", "Closed" ->
                    new StatusBadge(s, new Color(0xFF, 0xE0, 0xE4), AppTheme.PRIMARY_RED);
            case "Blood Seeker", "Administrator" ->
                    new StatusBadge(s, new Color(0xFF, 0xE8, 0xEC), AppTheme.DARK_RED);
            default ->
                    new StatusBadge(s, new Color(0xF1, 0xF1, 0xF5), AppTheme.TEXT_DARK);
        };
    }

    public void updateStatus(String status) {
        StatusBadge styled = forStatus(status);
        setText(styled.getText());
        this.pillBg = styled.pillBg;
        this.pillFg = styled.pillFg;
        setForeground(pillFg);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pillBg);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
        g2.dispose();
        super.paintComponent(g);
    }
}
