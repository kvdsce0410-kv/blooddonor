package com.blooddonor.ui.donor;

import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.dao.CampDAO;
import com.blooddonor.dao.DonationDAO;
import com.blooddonor.dao.DonorDAO;
import com.blooddonor.model.BloodRequest;
import com.blooddonor.model.DonationCamp;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StatCard;
import com.blooddonor.ui.components.StatusBadge;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.List;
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
 * Blood Donor home view matching Reference Image 1.
 */
public class DonorHomePanel extends JPanel {

    private final DonorDAO donorDAO = new DonorDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();
    private final CampDAO campDAO = new CampDAO();

    private final JLabel welcomeTitle;
    private final StatCard totalDonorsCard;
    private final StatCard bloodRequestsCard;
    private final StatCard donationsCard;
    private final StatCard upcomingCampsCard;

    private final JLabel urgentInfoLabel;
    private final RoundedButton viewDetailsBtn;
    private final JLabel campInfoLabel;
    private final RoundedButton registerCampBtn;

    private BloodRequest latestUrgent;
    private DonationCamp nextCamp;

    public DonorHomePanel(Consumer<String> onNavigate) {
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
        welcomeTitle.setIcon(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(24), 22, 22)));
        welcomeTitle.setHorizontalTextPosition(SwingConstants.LEFT);
        welcomeTitle.setIconTextGap(10);

        JLabel welcomeSub = new JLabel("Together we can save lives");
        welcomeSub.setFont(AppTheme.FONT_BODY);
        welcomeSub.setForeground(AppTheme.TEXT_MUTED);

        heroLeft.add(welcomeTitle);
        heroLeft.add(Box.createVerticalStrut(4));
        heroLeft.add(welcomeSub);

        JPanel heroRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        heroRight.setOpaque(false);
        heroRight.add(new JLabel(new ImageIcon(AssetManager.getBloodDrop(64, 76))));
        JLabel heroTag = new JLabel("<html><span style='color:#B80016;'>Donate Blood<br>Save Lives</span></html>");
        heroTag.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heroRight.add(heroTag);

        heroRow.add(heroLeft, BorderLayout.WEST);
        heroRow.add(heroRight, BorderLayout.EAST);

        // 4 KPI Cards Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 14));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));

        totalDonorsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.DONORS, 28, AppTheme.PRIMARY_RED),
                "Total Donors", "0", AppTheme.SUCCESS_GREEN);
        bloodRequestsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 28, AppTheme.PRIMARY_RED),
                "Blood Requests", "0", AppTheme.TEXT_DARK);
        donationsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.HEART, 28, AppTheme.PRIMARY_RED),
                "Donations", "0", AppTheme.TEXT_DARK);
        upcomingCampsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.CAMP, 28, AppTheme.PRIMARY_RED),
                "Upcoming Camps", "0", AppTheme.TEXT_DARK);

        kpiRow.add(totalDonorsCard);
        kpiRow.add(bloodRequestsCard);
        kpiRow.add(donationsCard);
        kpiRow.add(upcomingCampsCard);

        // Important Announcements Section
        JPanel annHdr = new JPanel(new BorderLayout());
        annHdr.setOpaque(false);
        annHdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel annTitle = new JLabel("Important Announcements");
        annTitle.setFont(AppTheme.FONT_SUBTITLE);
        annTitle.setForeground(AppTheme.TEXT_DARK);

        JButton viewAllBtn = new JButton("View All \u2192");
        viewAllBtn.setFont(AppTheme.FONT_SMALL_BOLD);
        viewAllBtn.setForeground(AppTheme.PRIMARY_RED);
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> onNavigate.accept("Announcements"));

        annHdr.add(annTitle, BorderLayout.WEST);
        annHdr.add(viewAllBtn, BorderLayout.EAST);

        // Two side-by-side Announcement Highlight Cards
        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 16, 16));
        cardsRow.setOpaque(false);
        cardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

        // Left: Urgent Blood Required
        RoundedPanel urgentCard = new RoundedPanel(18, AppTheme.SOFT_PINK_CARD);
        urgentCard.setBorderColor(AppTheme.BORDER_LIGHT);
        urgentCard.setLayout(new BorderLayout(8, 10));
        urgentCard.setContentPadding(16, 18, 16, 18);

        JPanel urgentTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        urgentTop.setOpaque(false);
        urgentTop.add(new JLabel(VectorIcons.create(VectorIcons.Kind.WARNING, 18, AppTheme.PRIMARY_RED)));
        JLabel uTitle = new JLabel("Urgent Blood Required");
        uTitle.setFont(AppTheme.FONT_SUBTITLE);
        uTitle.setForeground(AppTheme.TEXT_DARK);
        urgentTop.add(uTitle);
        urgentTop.add(new StatusBadge("Emergency", AppTheme.PRIMARY_RED, Color.WHITE));

        urgentInfoLabel = new JLabel("Checking urgent requests...");
        urgentInfoLabel.setFont(AppTheme.FONT_BODY);
        urgentInfoLabel.setForeground(AppTheme.TEXT_DARK);

        viewDetailsBtn = RoundedButton.primaryRed("View Details");
        viewDetailsBtn.setPreferredSize(new Dimension(200, 38));
        viewDetailsBtn.addActionListener(e -> {
            if (latestUrgent != null) {
                JOptionPane.showMessageDialog(this,
                        "Patient: " + latestUrgent.getPatientName()
                        + "\nBlood Group: " + latestUrgent.getBloodGroup()
                        + "\nHospital: " + latestUrgent.getHospitalName() + ", " + latestUrgent.getCity()
                        + "\nUnits Required: " + latestUrgent.getUnitsRequired()
                        + "\nRequired Date: " + ValidationUtil.formatDisplayDate(latestUrgent.getRequiredDate())
                        + "\nStatus: " + latestUrgent.getStatus(),
                        "Urgent Blood Request", JOptionPane.INFORMATION_MESSAGE);
            } else {
                onNavigate.accept("Blood Requests");
            }
        });

        urgentCard.add(urgentTop, BorderLayout.NORTH);
        urgentCard.add(urgentInfoLabel, BorderLayout.CENTER);
        urgentCard.add(viewDetailsBtn, BorderLayout.SOUTH);

        // Right: Upcoming Camp
        RoundedPanel campCard = new RoundedPanel(18, AppTheme.MINT_BG);
        campCard.setBorderColor(AppTheme.MINT_BORDER);
        campCard.setLayout(new BorderLayout(8, 10));
        campCard.setContentPadding(16, 18, 16, 18);

        JPanel campTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        campTop.setOpaque(false);
        campTop.add(new JLabel(VectorIcons.create(VectorIcons.Kind.CAMP, 18, AppTheme.SUCCESS_GREEN)));
        JLabel cTitle = new JLabel("Upcoming Camp");
        cTitle.setFont(AppTheme.FONT_SUBTITLE);
        cTitle.setForeground(AppTheme.TEXT_DARK);
        campTop.add(cTitle);

        campInfoLabel = new JLabel("Checking upcoming camps...");
        campInfoLabel.setFont(AppTheme.FONT_BODY);
        campInfoLabel.setForeground(AppTheme.TEXT_DARK);

        registerCampBtn = RoundedButton.successGreen("Register Now");
        registerCampBtn.setPreferredSize(new Dimension(200, 38));
        registerCampBtn.addActionListener(e -> handleQuickCampRegister(onNavigate));

        campCard.add(campTop, BorderLayout.NORTH);
        campCard.add(campInfoLabel, BorderLayout.CENTER);
        campCard.add(registerCampBtn, BorderLayout.SOUTH);

        cardsRow.add(urgentCard);
        cardsRow.add(campCard);

        // Footer Banner
        RoundedPanel footerBanner = new RoundedPanel(16, Color.WHITE) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                PinkWaveHeaderPanel.paintEcg(g2, getWidth() - 160, getHeight() / 2 + 2, 130, 12);
                g2.dispose();
            }
        };
        footerBanner.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footerBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JLabel h1 = new JLabel(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(22), 20, 20)));
        JLabel bannerTxt = new JLabel("Your one donation can save up to 3 lives");
        bannerTxt.setFont(AppTheme.FONT_BODY_BOLD);
        bannerTxt.setForeground(AppTheme.TEXT_DARK);
        JLabel h2 = new JLabel(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(22), 20, 20)));
        footerBanner.add(h1);
        footerBanner.add(bannerTxt);
        footerBanner.add(h2);

        content.add(heroRow);
        content.add(Box.createVerticalStrut(12));
        content.add(kpiRow);
        content.add(Box.createVerticalStrut(18));
        content.add(annHdr);
        content.add(Box.createVerticalStrut(10));
        content.add(cardsRow);
        content.add(Box.createVerticalStrut(16));
        content.add(footerBanner);
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        User u = SessionManager.getCurrentUser();
        if (u != null) {
            welcomeTitle.setText("<html>Welcome back,<br>" + u.getFullName() + "!</html>");
        }
        try {
            totalDonorsCard.setValue(String.valueOf(donorDAO.countTotalDonors()));
            bloodRequestsCard.setValue(String.valueOf(requestDAO.countAllActiveOrTotal()));
            donationsCard.setValue(String.valueOf(donationDAO.countTotalDonations()));
            upcomingCampsCard.setValue(String.valueOf(campDAO.countUpcomingCamps()));

            latestUrgent = requestDAO.getLatestUrgentRequest();
            if (latestUrgent != null) {
                urgentInfoLabel.setText("<html><b>Blood Group : " + latestUrgent.getBloodGroup() + "</b><br>"
                        + "Location : " + latestUrgent.getHospitalName() + ", " + latestUrgent.getCity() + "</html>");
                viewDetailsBtn.setText("View Details");
            } else {
                urgentInfoLabel.setText("<html>No active emergency blood requests at the moment.<br>Check Blood Requests to view history or raise a request.</html>");
                viewDetailsBtn.setText("Open Blood Requests");
            }

            List<DonationCamp> camps = campDAO.getUpcomingCamps(1);
            nextCamp = camps.isEmpty() ? null : camps.get(0);
            if (nextCamp != null) {
                campInfoLabel.setText("<html><b>" + ValidationUtil.formatDisplayDate(nextCamp.getCampDate())
                        + " \u2022 " + nextCamp.getCampTime() + "</b><br>"
                        + nextCamp.getLocation() + ", " + nextCamp.getCity() + "</html>");
                boolean registered = u != null && campDAO.isUserRegistered(nextCamp.getCampId(), u.getUserId());
                registerCampBtn.setText(registered ? "Registered" : "Register Now");
                registerCampBtn.setEnabled(!registered);
            } else {
                campInfoLabel.setText("<html>No upcoming camps scheduled yet.<br>Admins can publish new camps anytime.</html>");
                registerCampBtn.setText("View Camps");
                registerCampBtn.setEnabled(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database load error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleQuickCampRegister(Consumer<String> onNavigate) {
        User u = SessionManager.getCurrentUser();
        if (nextCamp == null) {
            onNavigate.accept("Upcoming Camps");
            return;
        }
        if (u == null) {
            return;
        }
        try {
            boolean ok = campDAO.registerUserForCamp(nextCamp.getCampId(), u.getUserId());
            JOptionPane.showMessageDialog(this,
                    ok ? "Registered successfully for " + nextCamp.getCampName() + "!" : "Already registered for this camp.");
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
