package com.blooddonor.ui.admin;

import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.dao.BloodStockDAO;
import com.blooddonor.dao.CampDAO;
import com.blooddonor.dao.DonorDAO;
import com.blooddonor.dao.SeekerDAO;
import com.blooddonor.model.DonationCamp;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StatCard;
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
import java.awt.GridLayout;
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
 * Admin Dashboard home panel matching Reference Image 3.
 */
public class AdminHomePanel extends JPanel {

    private final DonorDAO donorDAO = new DonorDAO();
    private final SeekerDAO seekerDAO = new SeekerDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final BloodStockDAO stockDAO = new BloodStockDAO();
    private final CampDAO campDAO = new CampDAO();

    private final JLabel welcomeTitle;
    private final StatCard totalDonorsCard;
    private final StatCard totalSeekersCard;
    private final StatCard bloodRequestsCard;
    private final JLabel availableUnitsValue;
    private final JLabel upcomingCampSummary;

    public AdminHomePanel(Consumer<String> onNavigate) {
        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(4, 22, 20, 22));

        // Hero Header
        JPanel heroRow = new JPanel(new BorderLayout(16, 0));
        heroRow.setOpaque(false);
        heroRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        welcomeTitle = new JLabel("Welcome back, Admin!");
        welcomeTitle.setFont(AppTheme.FONT_HERO);
        welcomeTitle.setForeground(AppTheme.TEXT_DARK);

        JPanel subRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        subRow.setOpaque(false);
        subRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Here's what's happening today");
        sub.setFont(AppTheme.FONT_BODY);
        sub.setForeground(AppTheme.TEXT_MUTED);
        subRow.add(sub);
        subRow.add(new JLabel(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(18), 16, 16))));

        heroLeft.add(welcomeTitle);
        heroLeft.add(Box.createVerticalStrut(4));
        heroLeft.add(subRow);

        JLabel heroDrop = new JLabel(new ImageIcon(AssetManager.getBloodDrop(68, 80)));
        heroRow.add(heroLeft, BorderLayout.WEST);
        heroRow.add(heroDrop, BorderLayout.EAST);

        // 3 KPI Cards Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 16));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));

        totalDonorsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.DONORS, 28, AppTheme.PRIMARY_RED),
                "Total Donors", "0", AppTheme.TEXT_DARK);
        totalSeekersCard = new StatCard(VectorIcons.create(VectorIcons.Kind.PROFILE, 28, AppTheme.PRIMARY_RED),
                "Total Seekers", "0", AppTheme.TEXT_DARK);
        bloodRequestsCard = new StatCard(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 28, AppTheme.PRIMARY_RED),
                "Blood Requests", "0", AppTheme.TEXT_DARK);

        kpiRow.add(totalDonorsCard);
        kpiRow.add(totalSeekersCard);
        kpiRow.add(bloodRequestsCard);

        // Available Blood Units Hero Card
        RoundedPanel stockCard = new RoundedPanel(18, Color.WHITE);
        stockCard.setLayout(new BorderLayout(16, 12));
        stockCard.setContentPadding(18, 24, 18, 24);
        stockCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel stockTitle = new JLabel("Available Blood Units");
        stockTitle.setFont(AppTheme.FONT_SUBTITLE);
        stockTitle.setForeground(AppTheme.TEXT_DARK);

        JPanel stockCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 4));
        stockCenter.setOpaque(false);
        stockCenter.add(new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(128, 128))));

        JPanel unitsBox = new JPanel();
        unitsBox.setOpaque(false);
        unitsBox.setLayout(new BoxLayout(unitsBox, BoxLayout.Y_AXIS));
        availableUnitsValue = new JLabel("0", SwingConstants.CENTER);
        availableUnitsValue.setFont(new Font("Segoe UI", Font.BOLD, 38));
        availableUnitsValue.setForeground(AppTheme.TEXT_DARK);
        availableUnitsValue.setAlignmentX(CENTER_ALIGNMENT);
        JLabel unitsLbl = new JLabel("Units", SwingConstants.CENTER);
        unitsLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        unitsLbl.setForeground(AppTheme.TEXT_MUTED);
        unitsLbl.setAlignmentX(CENTER_ALIGNMENT);
        unitsBox.add(availableUnitsValue);
        unitsBox.add(unitsLbl);

        stockCenter.add(unitsBox);

        stockCard.add(stockTitle, BorderLayout.NORTH);
        stockCard.add(stockCenter, BorderLayout.CENTER);

        // Upcoming Camps Strip
        RoundedPanel campsStrip = new RoundedPanel(16, Color.WHITE);
        campsStrip.setLayout(new BorderLayout(12, 8));
        campsStrip.setContentPadding(14, 18, 14, 18);
        campsStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));

        JPanel campsTop = new JPanel(new BorderLayout());
        campsTop.setOpaque(false);
        JLabel campsHdr = new JLabel("Upcoming Camps");
        campsHdr.setFont(AppTheme.FONT_SUBTITLE);
        campsHdr.setForeground(AppTheme.TEXT_DARK);

        JButton viewAllBtn = new JButton("View All \u2192");
        viewAllBtn.setFont(AppTheme.FONT_SMALL_BOLD);
        viewAllBtn.setForeground(AppTheme.PRIMARY_RED);
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> onNavigate.accept("Donation Camps"));

        campsTop.add(campsHdr, BorderLayout.WEST);
        campsTop.add(viewAllBtn, BorderLayout.EAST);

        JPanel campDetailRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        campDetailRow.setOpaque(false);
        campDetailRow.add(new JLabel(VectorIcons.create(VectorIcons.Kind.CAMP, 16, AppTheme.PRIMARY_RED)));
        upcomingCampSummary = new JLabel("Loading upcoming camps...");
        upcomingCampSummary.setFont(AppTheme.FONT_BODY);
        upcomingCampSummary.setForeground(AppTheme.TEXT_DARK);
        campDetailRow.add(upcomingCampSummary);

        campsStrip.add(campsTop, BorderLayout.NORTH);
        campsStrip.add(campDetailRow, BorderLayout.CENTER);

        content.add(heroRow);
        content.add(Box.createVerticalStrut(10));
        content.add(kpiRow);
        content.add(Box.createVerticalStrut(16));
        content.add(stockCard);
        content.add(Box.createVerticalStrut(16));
        content.add(campsStrip);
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
            welcomeTitle.setText("Welcome back, " + u.getFullName() + "!");
        }
        try {
            totalDonorsCard.setValue(String.valueOf(donorDAO.countTotalDonors()));
            totalSeekersCard.setValue(String.valueOf(seekerDAO.countTotalSeekers()));
            bloodRequestsCard.setValue(String.valueOf(requestDAO.countAllActiveOrTotal()));
            availableUnitsValue.setText(String.format("%,d", stockDAO.getTotalUnits()));

            List<DonationCamp> camps = campDAO.getUpcomingCamps(1);
            if (camps.isEmpty()) {
                upcomingCampSummary.setText("No upcoming camps scheduled yet. Open Donation Camps to create one.");
            } else {
                DonationCamp c = camps.get(0);
                upcomingCampSummary.setText(ValidationUtil.formatDisplayDate(c.getCampDate())
                        + " \u2022 " + c.getCampName() + " (" + c.getLocation() + ", " + c.getCity() + ")");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database load error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
