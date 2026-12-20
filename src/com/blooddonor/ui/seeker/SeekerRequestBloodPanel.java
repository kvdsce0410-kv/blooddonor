package com.blooddonor.ui.seeker;

import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.model.BloodRequest;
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
 * Seeker "Request Blood" view matching Reference Image 2 (+ New Request, Urgent hero card
 * with 3D blood bag + heart, Recent Requests row).
 */
public class SeekerRequestBloodPanel extends JPanel {

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();

    private final JLabel patientVal = new JLabel("-");
    private final JLabel bgVal = new JLabel("-");
    private final JLabel hospitalVal = new JLabel("-");
    private final JLabel unitsVal = new JLabel("-");
    private final JPanel recentGrid;
    private final Runnable onViewAllMyRequests;

    public SeekerRequestBloodPanel(Runnable onViewAllMyRequests) {
        this.onViewAllMyRequests = onViewAllMyRequests;
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 20, 22));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRow.setOpaque(false);
        RoundedButton newReqBtn = RoundedButton.primaryRed("+ New Request");
        newReqBtn.setPreferredSize(new Dimension(150, 38));
        newReqBtn.addActionListener(e -> BloodRequestDialogs.showNewRequestDialog(this, this::refreshData));
        topRow.add(newReqBtn);

        RoundedPanel urgentHero = new RoundedPanel(18, AppTheme.SOFT_PINK_CARD);
        urgentHero.setGradient(new Color(0xFF, 0xF3, 0xF5), new Color(0xFF, 0xE5, 0xE9));
        urgentHero.setLayout(new BorderLayout(16, 0));
        urgentHero.setContentPadding(18, 22, 18, 22);
        urgentHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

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

        urgentHero.add(heroLeft, BorderLayout.CENTER);
        urgentHero.add(new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(150, 150))), BorderLayout.EAST);

        JPanel recHdr = new JPanel(new BorderLayout());
        recHdr.setOpaque(false);
        recHdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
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
            if (onViewAllMyRequests != null) {
                onViewAllMyRequests.run();
            }
        });
        recHdr.add(recTitle, BorderLayout.WEST);
        recHdr.add(viewAllBtn, BorderLayout.EAST);

        recentGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        recentGrid.setOpaque(false);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(urgentHero);
        stack.add(Box.createVerticalStrut(18));
        stack.add(recHdr);
        stack.add(Box.createVerticalStrut(10));
        stack.add(recentGrid);

        JScrollPane scroll = new JScrollPane(stack);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topRow, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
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
            BloodRequest urgent = requestDAO.getLatestUrgentRequest();
            if (urgent != null) {
                patientVal.setText(urgent.getPatientName());
                bgVal.setText(urgent.getBloodGroup());
                hospitalVal.setText(urgent.getHospitalName() + ", " + urgent.getCity());
                unitsVal.setText(urgent.getUnitsRequired() + " Unit(s)");
            } else {
                patientVal.setText("No active urgent request");
                bgVal.setText("-");
                hospitalVal.setText("-");
                unitsVal.setText("-");
            }

            List<BloodRequest> list = requestDAO.getRecentRequests(6);
            if (list.isEmpty()) {
                recentGrid.setLayout(new BorderLayout());
                RoundedPanel empty = new RoundedPanel(14, Color.WHITE);
                empty.setContentPadding(20, 20, 20, 20);
                empty.add(new JLabel("No blood requests created yet. Click '+ New Request' above to submit one."));
                recentGrid.add(empty);
            } else {
                recentGrid.setLayout(new GridLayout(0, 3, 14, 14));
                for (BloodRequest r : list) {
                    RoundedPanel card = new RoundedPanel(14, Color.WHITE);
                    card.setLayout(new BorderLayout(10, 6));
                    card.setContentPadding(12, 14, 12, 14);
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
                    card.add(left, BorderLayout.CENTER);
                    card.add(StatusBadge.forStatus(r.getStatus()), BorderLayout.EAST);
                    recentGrid.add(card);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading requests: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        recentGrid.revalidate();
        recentGrid.repaint();
    }
}
