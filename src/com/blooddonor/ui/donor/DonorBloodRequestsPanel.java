package com.blooddonor.ui.donor;

import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.dao.DonationDAO;
import com.blooddonor.model.BloodRequest;
import com.blooddonor.model.DonationRecord;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StatusBadge;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.shared.BloodRequestDialogs;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/**
 * Donor Blood Requests panel matching Reference Image 1 (+ New Request, Urgent Hero card
 * with 3D blood bag + heart, Recent Requests with Pending / In Progress / Completed pills).
 */
public class DonorBloodRequestsPanel extends JPanel {

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    private final JLabel patientVal = new JLabel("-");
    private final JLabel bgVal = new JLabel("-");
    private final JLabel hospitalVal = new JLabel("-");
    private final JLabel unitsVal = new JLabel("-");
    private final RoundedButton pledgeBtn;
    private final JPanel recentGrid;

    private BloodRequest featuredRequest;
    private int recentLimit = 6;

    public DonorBloodRequestsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 20, 22));

        // Top action bar
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRow.setOpaque(false);
        RoundedButton newReqBtn = RoundedButton.primaryRed("+ New Request");
        newReqBtn.setPreferredSize(new Dimension(150, 38));
        newReqBtn.addActionListener(e -> BloodRequestDialogs.showNewRequestDialog(this, this::refreshData));
        topRow.add(newReqBtn);

        // Urgent Hero Card
        RoundedPanel urgentHero = new RoundedPanel(18, AppTheme.SOFT_PINK_CARD);
        urgentHero.setGradient(new Color(0xFF, 0xF3, 0xF5), new Color(0xFF, 0xE5, 0xE9));
        urgentHero.setLayout(new BorderLayout(16, 0));
        urgentHero.setContentPadding(18, 22, 18, 22);

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        JPanel heroHdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        heroHdr.setOpaque(false);
        heroHdr.setAlignmentX(LEFT_ALIGNMENT);
        heroHdr.add(new JLabel(VectorIcons.create(VectorIcons.Kind.WARNING, 18, AppTheme.PRIMARY_RED)));
        JLabel heroTitle = new JLabel("Urgent Blood Request \u2014 Help Save a Life!");
        heroTitle.setFont(AppTheme.FONT_SUBTITLE);
        heroTitle.setForeground(AppTheme.DARK_RED);
        heroHdr.add(heroTitle);

        heroLeft.add(heroHdr);
        heroLeft.add(Box.createVerticalStrut(10));
        heroLeft.add(infoPair("Patient Name :", patientVal));
        heroLeft.add(infoPair("Blood Group :", bgVal));
        heroLeft.add(infoPair("Hospital :", hospitalVal));
        heroLeft.add(infoPair("Units Required :", unitsVal));
        heroLeft.add(Box.createVerticalStrut(10));

        pledgeBtn = RoundedButton.primaryRed("Respond / Fulfill Request");
        pledgeBtn.setAlignmentX(LEFT_ALIGNMENT);
        pledgeBtn.setPreferredSize(new Dimension(210, 36));
        pledgeBtn.setMaximumSize(new Dimension(220, 36));
        pledgeBtn.addActionListener(e -> handleRespondToRequest(featuredRequest));
        heroLeft.add(pledgeBtn);

        JLabel bagImg = new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(155, 155)));

        urgentHero.add(heroLeft, BorderLayout.CENTER);
        urgentCardAttachRight(urgentHero, bagImg);

        // Recent Requests Section
        JPanel recHdr = new JPanel(new BorderLayout());
        recHdr.setOpaque(false);
        JLabel recTitle = new JLabel("Recent Requests");
        recTitle.setFont(AppTheme.FONT_SUBTITLE);
        recTitle.setForeground(AppTheme.TEXT_DARK);
        JButton viewAllBtn = new JButton("View All \u2192");
        viewAllBtn.setFont(AppTheme.FONT_SMALL_BOLD);
        viewAllBtn.setForeground(AppTheme.PRIMARY_RED);
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> {
            recentLimit = recentLimit == 6 ? 30 : 6;
            viewAllBtn.setText(recentLimit == 6 ? "View All \u2192" : "Show Less");
            refreshData();
        });
        recHdr.add(recTitle, BorderLayout.WEST);
        recHdr.add(viewAllBtn, BorderLayout.EAST);

        recentGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        recentGrid.setOpaque(false);

        JPanel bodyStack = new JPanel();
        bodyStack.setOpaque(false);
        bodyStack.setLayout(new BoxLayout(bodyStack, BoxLayout.Y_AXIS));
        urgentHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        recHdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        bodyStack.add(urgentHero);
        bodyStack.add(Box.createVerticalStrut(18));
        bodyStack.add(recHdr);
        bodyStack.add(Box.createVerticalStrut(10));
        bodyStack.add(recentGrid);

        JScrollPane scroll = new JScrollPane(bodyStack);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topRow, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void urgentCardAttachRight(RoundedPanel hero, JLabel img) {
        hero.add(img, BorderLayout.EAST);
    }

    private JPanel infoPair(String key, JLabel valLbl) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel k = new JLabel(key);
        k.setFont(AppTheme.FONT_BODY_BOLD);
        k.setForeground(AppTheme.TEXT_DARK);
        k.setPreferredSize(new Dimension(115, 20));
        valLbl.setFont(AppTheme.FONT_BODY);
        valLbl.setForeground(AppTheme.TEXT_DARK);
        p.add(k);
        p.add(valLbl);
        return p;
    }

    public void refreshData() {
        recentGrid.removeAll();
        try {
            featuredRequest = requestDAO.getLatestUrgentRequest();
            if (featuredRequest != null) {
                patientVal.setText(featuredRequest.getPatientName());
                bgVal.setText(featuredRequest.getBloodGroup());
                hospitalVal.setText(featuredRequest.getHospitalName() + ", " + featuredRequest.getCity());
                unitsVal.setText(featuredRequest.getUnitsRequired() + " Unit(s)");
                pledgeBtn.setEnabled(true);
            } else {
                patientVal.setText("No active urgent request");
                bgVal.setText("-");
                hospitalVal.setText("-");
                unitsVal.setText("-");
                pledgeBtn.setEnabled(false);
            }

            List<BloodRequest> list = requestDAO.getRecentRequests(recentLimit);
            if (list.isEmpty()) {
                recentGrid.setLayout(new BorderLayout());
                RoundedPanel empty = new RoundedPanel(14, Color.WHITE);
                empty.setContentPadding(22, 20, 22, 20);
                empty.add(new JLabel("No blood requests found in the database yet."));
                recentGrid.add(empty);
            } else {
                recentGrid.setLayout(new GridLayout(0, 3, 14, 14));
                for (BloodRequest r : list) {
                    recentGrid.add(buildRecentCard(r));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading blood requests: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        recentGrid.revalidate();
        recentGrid.repaint();
    }

    private JPanel buildRecentCard(BloodRequest r) {
        RoundedPanel card = new RoundedPanel(14, Color.WHITE);
        card.setLayout(new BorderLayout(10, 6));
        card.setContentPadding(12, 14, 12, 14);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(r.getPatientName());
        name.setFont(AppTheme.FONT_BODY_BOLD);
        name.setForeground(AppTheme.TEXT_DARK);
        JLabel meta = new JLabel(r.getBloodGroup() + " \u2022 " + r.getUnitsRequired() + " Unit" + (r.getUnitsRequired() > 1 ? "s" : ""));
        meta.setFont(AppTheme.FONT_SMALL);
        meta.setForeground(AppTheme.TEXT_MUTED);
        left.add(name);
        left.add(meta);

        StatusBadge badge = StatusBadge.forStatus(r.getStatus());
        card.add(left, BorderLayout.CENTER);
        card.add(badge, BorderLayout.EAST);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                handleRespondToRequest(r);
            }
        });
        return card;
    }

    private void handleRespondToRequest(BloodRequest r) {
        if (r == null) {
            return;
        }
        User u = SessionManager.getCurrentUser();
        if (u == null) {
            return;
        }
        String[] options = {"Mark In Progress (Pledge)", "Mark Completed (Log Donation)", "Close"};
        int choice = JOptionPane.showOptionDialog(this,
                "Request Code: " + r.getRequestCode()
                + "\nPatient: " + r.getPatientName()
                + "\nBlood Group: " + r.getBloodGroup()
                + "\nHospital: " + r.getHospitalName() + ", " + r.getCity()
                + "\nUnits: " + r.getUnitsRequired()
                + "\nCurrent Status: " + r.getStatus(),
                "Blood Request Details",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        try {
            if (choice == 0) {
                requestDAO.updateStatus(r.getRequestId(), "In Progress");
                JOptionPane.showMessageDialog(this, "Request marked as In Progress. Thank you for pledging!");
                refreshData();
            } else if (choice == 1) {
                requestDAO.updateStatus(r.getRequestId(), "Completed");
                DonationRecord dr = new DonationRecord();
                dr.setDonorUserId(u.getUserId());
                dr.setRequestId(r.getRequestId());
                dr.setBloodGroup(r.getBloodGroup());
                dr.setUnits(r.getUnitsRequired());
                dr.setDonationDate(LocalDate.now());
                dr.setLocation(r.getHospitalName() + ", " + r.getCity());
                donationDAO.recordDonation(dr);
                JOptionPane.showMessageDialog(this, "Request marked Completed and donation recorded!");
                refreshData();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
