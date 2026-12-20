package com.blooddonor.ui.shared;

import com.blooddonor.dao.CampDAO;
import com.blooddonor.model.DonationCamp;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StatusBadge;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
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
 * Upcoming Donation Camps view matching Reference Images 1 & 2.
 */
public class UpcomingCampsPanel extends JPanel {

    private final CampDAO campDAO = new CampDAO();
    private final JPanel listPanel;

    public UpcomingCampsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(6, 22, 22, 22));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = new JLabel("Upcoming Donation Camps");
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_DARK);
        hdr.add(title, BorderLayout.WEST);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(hdr, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        listPanel.removeAll();
        try {
            List<DonationCamp> camps = campDAO.getUpcomingCamps(0);
            if (camps.isEmpty()) {
                RoundedPanel empty = new RoundedPanel(16, Color.WHITE);
                empty.setLayout(new BorderLayout());
                empty.setContentPadding(28, 24, 28, 24);
                JLabel msg = new JLabel("No upcoming donation camps scheduled yet.", SwingConstants.CENTER);
                msg.setFont(AppTheme.FONT_BODY);
                msg.setForeground(AppTheme.TEXT_MUTED);
                empty.add(msg, BorderLayout.CENTER);
                listPanel.add(empty);
            } else {
                for (DonationCamp camp : camps) {
                    listPanel.add(buildCampCard(camp));
                    listPanel.add(Box.createVerticalStrut(14));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading camps: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildCampCard(DonationCamp camp) {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE);
        card.setLayout(new BorderLayout(20, 0));
        card.setContentPadding(18, 18, 18, 18);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));

        JLabel photo = new JLabel(new ImageIcon(AssetManager.getCampPhoto(camp.getImagePath(), 250, 185)));
        card.add(photo, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(camp.getCampName());
        name.setFont(AppTheme.FONT_SUBTITLE);
        name.setForeground(AppTheme.TEXT_DARK);
        name.setAlignmentX(LEFT_ALIGNMENT);

        JPanel dateRow = iconLine(VectorIcons.Kind.CAMP, ValidationUtil.formatDisplayDate(camp.getCampDate()));
        JPanel timeRow = iconLine(VectorIcons.Kind.CLOCK, camp.getCampTime());
        JPanel locRow = iconLine(VectorIcons.Kind.LOCATION, camp.getLocation() + ", " + camp.getCity());

        StatusBadge statusBadge = StatusBadge.forStatus(camp.getStatus());
        statusBadge.setAlignmentX(LEFT_ALIGNMENT);

        boolean alreadyRegistered = false;
        if (SessionManager.getCurrentUser() != null) {
            try {
                alreadyRegistered = campDAO.isUserRegistered(camp.getCampId(), SessionManager.getCurrentUser().getUserId());
            } catch (SQLException ignored) {
            }
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton registerBtn = alreadyRegistered
                ? RoundedButton.successGreen("Registered")
                : RoundedButton.primaryRed("Register Now \u2192");
        registerBtn.setPreferredSize(new Dimension(170, 38));
        registerBtn.setEnabled(!alreadyRegistered && "Registration Open".equalsIgnoreCase(camp.getStatus()));
        registerBtn.addActionListener(e -> {
            if (SessionManager.getCurrentUser() == null) {
                return;
            }
            try {
                boolean ok = campDAO.registerUserForCamp(camp.getCampId(), SessionManager.getCurrentUser().getUserId());
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Registered successfully for " + camp.getCampName() + "!");
                    refreshData();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        RoundedButton detailsBtn = RoundedButton.outlineGray("View Camp Details");
        detailsBtn.setPreferredSize(new Dimension(160, 38));
        detailsBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Camp: " + camp.getCampName()
                + "\nDate: " + ValidationUtil.formatDisplayDate(camp.getCampDate())
                + "\nTime: " + camp.getCampTime()
                + "\nLocation: " + camp.getLocation() + ", " + camp.getCity()
                + "\nStatus: " + camp.getStatus()
                + "\nRegistered Participants: " + camp.getRegisteredCount()
                + "\n\n" + (camp.getDescription() == null ? "" : camp.getDescription()),
                "Camp Details", JOptionPane.INFORMATION_MESSAGE));

        btnRow.add(registerBtn);
        btnRow.add(detailsBtn);

        right.add(name);
        right.add(Box.createVerticalStrut(8));
        right.add(dateRow);
        right.add(Box.createVerticalStrut(4));
        right.add(timeRow);
        right.add(Box.createVerticalStrut(4));
        right.add(locRow);
        right.add(Box.createVerticalStrut(10));
        right.add(statusBadge);
        right.add(Box.createVerticalStrut(12));
        right.add(btnRow);

        card.add(right, BorderLayout.CENTER);
        return card;
    }

    private JPanel iconLine(VectorIcons.Kind kind, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.add(new JLabel(VectorIcons.create(kind, 15, AppTheme.PRIMARY_RED)));
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_BODY);
        l.setForeground(AppTheme.TEXT_DARK);
        p.add(l);
        return p;
    }
}
