package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Rounded KPI stat card used across Donor, Seeker, and Admin home dashboards.
 */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel;
    private final JLabel titleLabel;

    public StatCard(Icon icon, String title, String initialValue, Color valueColor) {
        super(16, AppTheme.WHITE);
        setLayout(new BorderLayout());
        setContentPadding(14, 14, 14, 14);
        setPreferredSize(new Dimension(175, 118));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setAlignmentX(CENTER_ALIGNMENT);

        titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(AppTheme.FONT_SMALL_BOLD);
        titleLabel.setForeground(AppTheme.TEXT_MUTED);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        valueLabel = new JLabel(initialValue, SwingConstants.CENTER);
        valueLabel.setFont(AppTheme.FONT_KPI);
        valueLabel.setForeground(valueColor);
        valueLabel.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(Box.createVerticalGlue());
        inner.add(iconLbl);
        inner.add(Box.createVerticalStrut(6));
        inner.add(titleLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(valueLabel);
        inner.add(Box.createVerticalGlue());

        add(inner, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
