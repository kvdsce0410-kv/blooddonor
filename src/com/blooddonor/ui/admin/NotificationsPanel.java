package com.blooddonor.ui.admin;

import com.blooddonor.dao.NotificationDAO;
import com.blooddonor.model.NotificationItem;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Admin Notifications screen matching Reference Image 3 (3D red notification bell,
 * Urgent Blood Request / Donation Camp Alert / System Update cards, View All Notifications).
 */
public class NotificationsPanel extends JPanel {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final JLabel bellLabel = new JLabel();
    private final JPanel listPanel = new JPanel();
    private int currentLimit = 8;

    public NotificationsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 22, 22));

        // Top 3D Bell Hero
        RoundedPanel bellHero = new RoundedPanel(18, Color.WHITE) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                PinkWaveHeaderPanel.paintEcg(g2, getWidth() - 250, getHeight() / 2, 220, 18);
                g2.dispose();
            }
        };
        bellHero.setLayout(new BorderLayout(16, 0));
        bellHero.setContentPadding(14, 22, 14, 22);
        bellHero.setPreferredSize(new Dimension(760, 140));

        bellLabel.setIcon(new ImageIcon(AssetManager.getNotificationBell3D(105, 0)));

        JPanel centerText = new JPanel();
        centerText.setOpaque(false);
        centerText.setLayout(new BoxLayout(centerText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("System & Emergency Notifications");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_DARK);
        JLabel sub = new JLabel("Real-time alerts for urgent blood requests, camp schedules, and platform updates.");
        sub.setFont(AppTheme.FONT_BODY);
        sub.setForeground(AppTheme.TEXT_MUTED);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBtns.setOpaque(false);
        topBtns.setAlignmentX(LEFT_ALIGNMENT);
        RoundedButton markReadBtn = RoundedButton.outlinePink("Mark All Read");
        markReadBtn.setPreferredSize(new Dimension(145, 34));
        markReadBtn.addActionListener(e -> {
            try {
                notificationDAO.markAllRead(null);
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        topBtns.add(markReadBtn);

        centerText.add(Box.createVerticalGlue());
        centerText.add(title);
        centerText.add(Box.createVerticalStrut(4));
        centerText.add(sub);
        centerText.add(Box.createVerticalStrut(10));
        centerText.add(topBtns);
        centerText.add(Box.createVerticalGlue());

        bellHero.add(bellLabel, BorderLayout.WEST);
        bellHero.add(centerText, BorderLayout.CENTER);

        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        RoundedButton viewAllBtn = RoundedButton.primaryRed("View All Notifications \u2192");
        viewAllBtn.setPreferredSize(new Dimension(240, 42));
        viewAllBtn.addActionListener(e -> {
            currentLimit = currentLimit == 8 ? 100 : 8;
            viewAllBtn.setText(currentLimit == 8 ? "View All Notifications \u2192" : "Show Recent Only");
            refreshData();
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(viewAllBtn, BorderLayout.CENTER);

        add(bellHero, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refreshData() {
        listPanel.removeAll();
        try {
            int unread = notificationDAO.countUnread(null);
            bellLabel.setIcon(new ImageIcon(AssetManager.getNotificationBell3D(105, unread)));

            List<NotificationItem> items = notificationDAO.getRecentNotifications(null, currentLimit);
            if (items.isEmpty()) {
                RoundedPanel empty = new RoundedPanel(16, Color.WHITE);
                empty.setLayout(new BorderLayout());
                empty.setContentPadding(28, 22, 28, 22);
                JLabel msg = new JLabel("No notifications recorded yet.", SwingConstants.CENTER);
                msg.setFont(AppTheme.FONT_BODY);
                msg.setForeground(AppTheme.TEXT_MUTED);
                empty.add(msg, BorderLayout.CENTER);
                listPanel.add(empty);
            } else {
                for (NotificationItem item : items) {
                    listPanel.add(buildNotificationCard(item));
                    listPanel.add(Box.createVerticalStrut(10));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading notifications: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildNotificationCard(NotificationItem item) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setLayout(new BorderLayout(14, 0));
        card.setContentPadding(14, 18, 14, 18);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        VectorIcons.Kind kind = switch (item.getCategory()) {
            case "Urgent Blood Request" -> VectorIcons.Kind.BLOOD_DROP;
            case "Donation Camp Alert" -> VectorIcons.Kind.ANNOUNCEMENT;
            default -> VectorIcons.Kind.INFO;
        };
        JLabel icon = new JLabel(VectorIcons.create(kind, 24, AppTheme.PRIMARY_RED));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(item.getTitle() + (item.isRead() ? "" : "  [New]"));
        title.setFont(AppTheme.FONT_BODY_BOLD);
        title.setForeground(AppTheme.TEXT_DARK);
        JLabel msg = new JLabel(item.getMessage());
        msg.setFont(AppTheme.FONT_SMALL);
        msg.setForeground(AppTheme.TEXT_MUTED);
        center.add(title);
        center.add(Box.createVerticalStrut(3));
        center.add(msg);

        String dateStr = item.getCreatedAt() == null ? "" : TS_FMT.format(item.getCreatedAt());
        JLabel dateLbl = new JLabel(dateStr);
        dateLbl.setFont(AppTheme.FONT_SMALL);
        dateLbl.setForeground(AppTheme.TEXT_MUTED);

        card.add(icon, BorderLayout.WEST);
        card.add(center, BorderLayout.CENTER);
        card.add(dateLbl, BorderLayout.EAST);
        return card;
    }
}
