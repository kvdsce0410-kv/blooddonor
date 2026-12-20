package com.blooddonor.ui.seeker;

import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.dao.DonorDAO;
import com.blooddonor.model.BloodRequest;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StatCard;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Blood Seeker home view matching Reference Image 2.
 */
public class SeekerHomePanel extends JPanel {

    private final DonorDAO donorDAO = new DonorDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();

    private final JLabel welcomeTitle;
    private final StatCard availableDonorsCard;
    private final StatCard myRequestsCard;
    private final StatCard completedCard;
    private final StatCard pendingCard;
    private final JLabel updateTextLabel;
    private final JLabel updateDateLabel;

    public SeekerHomePanel(Consumer<String> onNavigate) {
        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(4, 22, 20, 22));

        // Hero Row
        JPanel heroRow = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                PinkWaveHeaderPanel.paintEcg(g2, Math.max(260, getWidth() - 420), getHeight() / 2 + 4, 150, 18);
                g2.dispose();
            }
        };
        heroRow.setOpaque(false);
        heroRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        welcomeTitle = new JLabel("Welcome back!");
        welcomeTitle.setFont(AppTheme.FONT_HERO);
        welcomeTitle.setForeground(AppTheme.TEXT_DARK);

        JPanel subRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        subRow.setOpaque(false);
        subRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subTxt = new JLabel("Every Drop Counts");
        subTxt.setFont(AppTheme.FONT_BODY);
        subTxt.setForeground(AppTheme.TEXT_MUTED);
        subRow.add(subTxt);
        subRow.add(new JLabel(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(18), 16, 16))));

        heroLeft.add(welcomeTitle);
        heroLeft.add(Box.createVerticalStrut(4));
        heroLeft.add(subRow);

        JPanel heroRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        heroRight.setOpaque(false);
        heroRight.add(new JLabel(new ImageIcon(AssetManager.getBloodDrop(64, 76))));
        JLabel heroTag = new JLabel("<html><span style='color:#B80016;'>Find Blood,<br>Save Lives</span></html>");
        heroTag.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heroRight.add(heroTag);

        heroRow.add(heroLeft, BorderLayout.WEST);
        heroRow.add(heroRight, BorderLayout.EAST);

        // 4 KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 14));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));

        availableDonorsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.DONORS, 28, AppTheme.PRIMARY_RED),
                "Available Donors", "0", AppTheme.SUCCESS_GREEN);
        myRequestsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 28, AppTheme.PRIMARY_RED),
                "My Requests", "0", AppTheme.TEXT_DARK);
        completedCard = new StatCard(VectorIcons.create(VectorIcons.Kind.HEART, 28, AppTheme.PRIMARY_RED),
                "Completed", "0", AppTheme.TEXT_DARK);
        pendingCard = new StatCard(VectorIcons.create(VectorIcons.Kind.CLOCK, 28, AppTheme.PRIMARY_RED),
                "Pending", "0", AppTheme.TEXT_DARK);

        kpiRow.add(availableDonorsCard);
        kpiRow.add(myRequestsCard);
        kpiRow.add(completedCard);
        kpiRow.add(pendingCard);

        // Quick Actions Header
        JPanel qaHdr = new JPanel(new BorderLayout());
        qaHdr.setOpaque(false);
        qaHdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel qaTitle = new JLabel("Quick Actions");
        qaTitle.setFont(AppTheme.FONT_SUBTITLE);
        qaTitle.setForeground(AppTheme.TEXT_DARK);
        qaHdr.add(qaTitle, BorderLayout.WEST);

        // Quick Actions Row + Blood Bag Illustration
        JPanel qaRow = new JPanel(new BorderLayout(16, 0));
        qaRow.setOpaque(false);
        qaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

        JPanel qaCards = new JPanel(new GridLayout(1, 2, 16, 16));
        qaCards.setOpaque(false);

        qaCards.add(buildQuickActionCard(
                VectorIcons.Kind.SEARCH,
                "Find Donors",
                "Search for blood donors near you",
                "Search Now \u2192",
                () -> onNavigate.accept("Find Blood Donors")));

        qaCards.add(buildQuickActionCard(
                VectorIcons.Kind.BLOOD_DROP,
                "Request Blood",
                "Need blood? Raise a request",
                "Request Now \u2192",
                () -> onNavigate.accept("Request Blood")));

        JLabel bagImg = new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(155, 160)));
        qaRow.add(qaCards, BorderLayout.CENTER);
        qaRow.add(bagImg, BorderLayout.EAST);

        // Important Updates Bar
        RoundedPanel updatesCard = new RoundedPanel(16, Color.WHITE);
        updatesCard.setLayout(new BorderLayout(8, 8));
        updatesCard.setContentPadding(14, 18, 14, 18);
        updatesCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel updTop = new JPanel(new BorderLayout());
        updTop.setOpaque(false);
        JPanel updLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        updLeft.setOpaque(false);
        updLeft.add(new JLabel(VectorIcons.create(VectorIcons.Kind.ANNOUNCEMENT, 17, AppTheme.PRIMARY_RED)));
        JLabel updHdr = new JLabel("Important Updates");
        updHdr.setFont(AppTheme.FONT_BODY_BOLD);
        updHdr.setForeground(AppTheme.TEXT_DARK);
        updLeft.add(updHdr);

        JButton viewAll = new JButton("View All \u2192");
        viewAll.setFont(AppTheme.FONT_SMALL_BOLD);
        viewAll.setForeground(AppTheme.PRIMARY_RED);
        viewAll.setContentAreaFilled(false);
        viewAll.setBorderPainted(false);
        viewAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAll.addActionListener(e -> onNavigate.accept("Announcements"));

        updTop.add(updLeft, BorderLayout.WEST);
        updTop.add(viewAll, BorderLayout.EAST);

        JPanel updBody = new JPanel(new BorderLayout());
        updBody.setOpaque(false);
        updateTextLabel = new JLabel("Checking latest updates...");
        updateTextLabel.setFont(AppTheme.FONT_BODY);
        updateTextLabel.setForeground(AppTheme.TEXT_DARK);
        updateDateLabel = new JLabel("");
        updateDateLabel.setFont(AppTheme.FONT_SMALL);
        updateDateLabel.setForeground(AppTheme.TEXT_MUTED);
        updBody.add(updateTextLabel, BorderLayout.WEST);
        updBody.add(updateDateLabel, BorderLayout.EAST);

        updatesCard.add(updTop, BorderLayout.NORTH);
        updatesCard.add(updBody, BorderLayout.CENTER);

        content.add(heroRow);
        content.add(Box.createVerticalStrut(12));
        content.add(kpiRow);
        content.add(Box.createVerticalStrut(18));
        content.add(qaHdr);
        content.add(Box.createVerticalStrut(10));
        content.add(qaRow);
        content.add(Box.createVerticalStrut(16));
        content.add(updatesCard);
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildQuickActionCard(VectorIcons.Kind iconKind, String title, String subtitle, String btnText, Runnable action) {
        RoundedPanel card = new RoundedPanel(18, AppTheme.SOFT_PINK_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(18, 18, 18, 18);

        JLabel icon = new JLabel(VectorIcons.create(iconKind, 34, AppTheme.PRIMARY_RED));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(AppTheme.FONT_SUBTITLE);
        t.setForeground(AppTheme.TEXT_DARK);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel s = new JLabel(subtitle, SwingConstants.CENTER);
        s.setFont(AppTheme.FONT_SMALL);
        s.setForeground(AppTheme.TEXT_MUTED);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton btn = RoundedButton.primaryRed(btnText);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(170, 36));
        btn.setPreferredSize(new Dimension(160, 36));
        btn.addActionListener(e -> action.run());

        card.add(Box.createVerticalGlue());
        card.add(icon);
        card.add(Box.createVerticalStrut(8));
        card.add(t);
        card.add(Box.createVerticalStrut(4));
        card.add(s);
        card.add(Box.createVerticalStrut(12));
        card.add(btn);
        card.add(Box.createVerticalGlue());
        return card;
    }

    public void refreshData() {
        User u = SessionManager.getCurrentUser();
        if (u != null) {
            welcomeTitle.setText("<html>Welcome back,<br>" + u.getFullName() + "!</html>");
        }
        try {
            availableDonorsCard.setValue(String.valueOf(donorDAO.countAvailableDonors()));
            if (u != null) {
                myRequestsCard.setValue(String.valueOf(requestDAO.countByUserAndStatus(u.getUserId(), null)));
                completedCard.setValue(String.valueOf(requestDAO.countByUserAndStatus(u.getUserId(), "Completed")));
                pendingCard.setValue(String.valueOf(requestDAO.countByUserAndStatus(u.getUserId(), "Pending")));
            }
            BloodRequest latest = requestDAO.getLatestUrgentRequest();
            if (latest != null) {
                updateTextLabel.setText("<html><span style='color:#E50920;'><b>Emergency:</b></span> Blood Group "
                        + latest.getBloodGroup() + " requested at " + latest.getHospitalName() + ", " + latest.getCity() + "</html>");
                updateDateLabel.setText(latest.getCreatedAt() == null ? "" : ValidationUtil.formatDisplayDate(latest.getCreatedAt().toLocalDate()));
            } else {
                updateTextLabel.setText("All systems active. Search available donors or submit a blood request anytime.");
                updateDateLabel.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database load error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
