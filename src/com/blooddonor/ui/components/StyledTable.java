package com.blooddonor.ui.components;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

/**
 * Cleanly styled JTable matching the rounded, airy tables in the reference screenshots.
 */
public class StyledTable extends JTable {

    public StyledTable(TableModel model) {
        super(model);
        setFont(AppTheme.FONT_BODY);
        setForeground(AppTheme.TEXT_DARK);
        setBackground(AppTheme.WHITE);
        setRowHeight(40);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(new Color(0xF3, 0xE6, 0xE8));
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(AppTheme.SOFT_PINK_CARD);
        setSelectionForeground(AppTheme.TEXT_DARK);
        setFillsViewportHeight(true);

        JTableHeader header = getTableHeader();
        header.setFont(AppTheme.FONT_BODY_BOLD);
        header.setForeground(AppTheme.TEXT_MUTED);
        header.setBackground(new Color(0xFF, 0xF7, 0xF8));
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);

        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xFF, 0xFA, 0xFB));
                }
                return lbl;
            }
        });
    }

    public static DefaultTableCellRenderer badgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                String text = value == null ? "" : value.toString();
                StatusBadge badge = StatusBadge.forStatus(text);
                badge.setHorizontalAlignment(SwingConstants.CENTER);
                return badge;
            }
        };
    }
}
