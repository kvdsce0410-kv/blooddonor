package com.blooddonor.ui.components;

import com.blooddonor.dao.NotificationDAO;
import com.blooddonor.model.NotificationItem;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.theme.AppTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Consistent top title bar with page icon, title, and interactive notification bell popover.
 */
public class TopHeaderBar extends JPanel {

    private final JLabel iconLabel;
    private final JLabel titleLabel;
    private final JButton bellButton;

    public TopHeaderBar(Icon icon, String title) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 22, 10, 22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        iconLabel = new JLabel(icon);
        titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.FONT_TITLE);
        titleLabel.setForeground(AppTheme.TEXT_DARK);
        left.add(iconLabel);
        left.add(titleLabel);

        bellButton = new JButton(VectorIcons.create(VectorIcons.Kind.BELL, 20, AppTheme.TEXT_DARK));
        bellButton.setContentAreaFilled(false);
        bellButton.setBorderPainted(false);
        bellButton.setFocusPainted(false);
        bellButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bellButton.setToolTipText("View Recent Notifications");
        bellButton.addActionListener(e -> openNotificationsPopup());

        add(left, BorderLayout.WEST);
        add(bellButton, BorderLayout.EAST);
    }

    public void setHeader(Icon icon, String title) {
        iconLabel.setIcon(icon);
        titleLabel.setText(title);
    }

    private void openNotificationsPopup() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Notifications",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 360);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(AppTheme.LIGHT_PINK_BG);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel hdr = new JLabel("Recent Notifications");
        hdr.setFont(AppTheme.FONT_SUBTITLE);
        hdr.setForeground(AppTheme.TEXT_DARK);
        root.add(hdr, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new javax.swing.BoxLayout(listPanel, javax.swing.BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        try {
            NotificationDAO dao = new NotificationDAO();
            Integer uid = SessionManager.getCurrentUser() == null ? null : SessionManager.getCurrentUser().getUserId();
            List<NotificationItem> items = dao.getRecentNotifications(uid, 12);
            if (items.isEmpty()) {
                JLabel empty = new JLabel("No notifications yet.");
                empty.setFont(AppTheme.FONT_BODY);
                empty.setForeground(AppTheme.TEXT_MUTED);
                listPanel.add(empty);
            } else {
                for (NotificationItem item : items) {
                    RoundedPanel card = new RoundedPanel(12, Color.WHITE);
                    card.setLayout(new BorderLayout(4, 4));
                    card.setContentPadding(10, 12, 10, 12);
                    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

                    JLabel t = new JLabel(item.getTitle());
                    t.setFont(AppTheme.FONT_BODY_BOLD);
                    t.setForeground(AppTheme.PRIMARY_RED);

                    JLabel m = new JLabel("<html>" + item.getMessage() + "</html>");
                    m.setFont(AppTheme.FONT_SMALL);
                    m.setForeground(AppTheme.TEXT_DARK);

                    card.add(t, BorderLayout.NORTH);
                    card.add(m, BorderLayout.CENTER);
                    listPanel.add(card);
                    listPanel.add(javax.swing.Box.createVerticalStrut(8));
                }
                dao.markAllRead(uid);
            }
        } catch (SQLException ex) {
            JLabel err = new JLabel("Could not load notifications: " + ex.getMessage());
            err.setForeground(AppTheme.PRIMARY_RED);
            listPanel.add(err);
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        root.add(scroll, BorderLayout.CENTER);

        RoundedButton closeBtn = RoundedButton.primaryRed("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        foot.setOpaque(false);
        foot.add(closeBtn);
        root.add(foot, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }
}
