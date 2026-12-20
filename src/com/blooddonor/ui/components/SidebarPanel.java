package com.blooddonor.ui.components;

import com.blooddonor.model.User;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Reusable branded sidebar matching the exact layout of all 3 reference dashboards:
 * Blood drop logo + "Blood Donor Finder", circular avatar + Online status, menu items, and red Logout button.
 */
public class SidebarPanel extends JPanel {

    public static final class NavItem {
        public final String key;
        public final String label;
        public final VectorIcons.Kind icon;

        public NavItem(String key, String label, VectorIcons.Kind icon) {
            this.key = key;
            this.label = label;
            this.icon = icon;
        }
    }

    private final Map<String, NavRow> rows = new LinkedHashMap<>();
    private final CircularAvatarLabel avatarLabel;
    private final JLabel nameLabel;
    private final Consumer<String> onNavigate;
    private final Runnable onLogout;
    private String activeKey;

    public SidebarPanel(List<NavItem> items, User user, Consumer<String> onNavigate, Runnable onLogout) {
        this.onNavigate = onNavigate;
        this.onLogout = onLogout;

        setPreferredSize(new Dimension(222, 720));
        setBackground(AppTheme.WHITE);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0xF3, 0xDF, 0xE3)));

        // Top Brand + Avatar
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(new EmptyBorder(18, 16, 12, 16));

        JPanel brandRow = new JPanel();
        brandRow.setOpaque(false);
        brandRow.setLayout(new BoxLayout(brandRow, BoxLayout.X_AXIS));
        brandRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel dropLogo = new JLabel(new ImageIcon(AssetManager.getBloodDrop(34, 40)));
        JLabel brandText = new JLabel("<html><b>Blood Donor</b><br><b>Finder</b></html>");
        brandText.setFont(AppTheme.FONT_SECTION);
        brandText.setForeground(AppTheme.TEXT_DARK);
        brandRow.add(dropLogo);
        brandRow.add(Box.createHorizontalStrut(8));
        brandRow.add(brandText);

        avatarLabel = new CircularAvatarLabel(74);
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameLabel = new JLabel("", SwingConstants.CENTER);
        nameLabel.setFont(AppTheme.FONT_BODY_BOLD);
        nameLabel.setForeground(AppTheme.TEXT_DARK);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel onlineRow = new JPanel();
        onlineRow.setOpaque(false);
        onlineRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel dot = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.SUCCESS_GREEN);
                g2.fill(new Ellipse2D.Double(0, 3, 8, 8));
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(10, 14);
            }
        };
        JLabel onlineTxt = new JLabel("Online");
        onlineTxt.setFont(AppTheme.FONT_SMALL);
        onlineTxt.setForeground(AppTheme.TEXT_MUTED);
        onlineRow.add(dot);
        onlineRow.add(onlineTxt);

        topPanel.add(brandRow);
        topPanel.add(Box.createVerticalStrut(14));
        topPanel.add(avatarLabel);
        topPanel.add(Box.createVerticalStrut(8));
        topPanel.add(nameLabel);
        topPanel.add(Box.createVerticalStrut(2));
        topPanel.add(onlineRow);

        // Navigation menu items
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(4, 12, 10, 12));

        for (NavItem item : items) {
            if ("Logout".equalsIgnoreCase(item.key)) {
                // Admin lists Logout in the 10-item menu as well as the bottom red button
                NavRow row = new NavRow(item);
                row.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        onLogout.run();
                    }
                });
                rows.put(item.key, row);
                menuPanel.add(row);
                menuPanel.add(Box.createVerticalStrut(4));
            } else {
                NavRow row = new NavRow(item);
                row.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        setActiveItem(item.key);
                        onNavigate.accept(item.key);
                    }
                });
                rows.put(item.key, row);
                menuPanel.add(row);
                menuPanel.add(Box.createVerticalStrut(4));
            }
        }
        menuPanel.add(Box.createVerticalGlue());

        // Bottom Logout button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 16, 18, 16));
        RoundedButton logoutBtn = RoundedButton.primaryRed("Logout");
        logoutBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.LOGOUT, 16, Color.WHITE));
        logoutBtn.setCornerRadius(14);
        logoutBtn.setPreferredSize(new Dimension(188, 40));
        logoutBtn.addActionListener(e -> onLogout.run());
        bottomPanel.add(logoutBtn, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        updateUser(user);
    }

    public void updateUser(User user) {
        if (user == null) {
            return;
        }
        String displayName = "ADMIN".equalsIgnoreCase(user.getRole()) && user.getFullName().toLowerCase().contains("admin")
                ? user.getFullName()
                : user.getFullName();
        nameLabel.setText(displayName);
        avatarLabel.setInitials(user.getFullName());
        avatarLabel.setAvatarImage(AssetManager.getAvatar(user.getProfileImage(), user.getGender()));
    }

    public void setActiveItem(String key) {
        this.activeKey = key;
        for (Map.Entry<String, NavRow> entry : rows.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
    }

    public String getActiveKey() {
        return activeKey;
    }

    private static final class NavRow extends JPanel {
        private final NavItem item;
        private final JLabel iconLbl;
        private final JLabel textLbl;
        private boolean active = false;
        private boolean hovered = false;

        NavRow(NavItem item) {
            this.item = item;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setPreferredSize(new Dimension(196, 38));
            setBorder(new EmptyBorder(7, 12, 7, 12));

            iconLbl = new JLabel(VectorIcons.create(item.icon, 16, AppTheme.DARK_RED));
            textLbl = new JLabel(item.label);
            textLbl.setFont(AppTheme.FONT_BODY);
            textLbl.setForeground(AppTheme.TEXT_DARK);

            add(iconLbl);
            add(Box.createHorizontalStrut(11));
            add(textLbl);
            add(Box.createHorizontalGlue());

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            iconLbl.setIcon(VectorIcons.create(item.icon, 16, active ? AppTheme.PRIMARY_RED : AppTheme.DARK_RED));
            textLbl.setFont(active ? AppTheme.FONT_BODY_BOLD : AppTheme.FONT_BODY);
            textLbl.setForeground(active ? AppTheme.PRIMARY_RED : AppTheme.TEXT_DARK);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? AppTheme.SIDEBAR_ACTIVE_BG : new Color(0xFF, 0xF5, 0xF6));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
