package com.blooddonor.ui.shared;

import com.blooddonor.dao.AnnouncementDAO;
import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.dao.CampDAO;
import com.blooddonor.model.Announcement;
import com.blooddonor.model.BloodRequest;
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
import java.awt.Component;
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
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Announcements view matching the 3-column Emergency / Camp / Awareness cards in Reference Images 1 & 2.
 */
public class AnnouncementsPanel extends JPanel {

    private final AnnouncementDAO announcementDAO = new AnnouncementDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final CampDAO campDAO = new CampDAO();
    private final JPanel cardsRow;
    private final Runnable onNavigateToCamps;

    public AnnouncementsPanel(Runnable onNavigateToCamps) {
        this.onNavigateToCamps = onNavigateToCamps;
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(6, 22, 22, 22));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = new JLabel("Important Announcements");
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_DARK);

        JButton refreshBtn = new JButton("Refresh \u2192");
        refreshBtn.setFont(AppTheme.FONT_SMALL_BOLD);
        refreshBtn.setForeground(AppTheme.PRIMARY_RED);
        refreshBtn.setContentAreaFilled(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> refreshData());

        hdr.add(title, BorderLayout.WEST);
        hdr.add(refreshBtn, BorderLayout.EAST);

        cardsRow = new JPanel(new GridLayout(0, 3, 16, 16));
        cardsRow.setOpaque(false);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(cardsRow, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(hdr, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        cardsRow.removeAll();
        try {
            List<Announcement> items = announcementDAO.getRecentAnnouncements(12);
            if (!items.isEmpty()) {
                for (Announcement a : items) {
                    cardsRow.add(buildAnnouncementCard(a));
                }
            } else {
                // Dynamically compose cards from live emergency requests, upcoming camps, and awareness info
                BloodRequest urgent = requestDAO.getLatestUrgentRequest();
                if (urgent != null) {
                    Announcement a = new Announcement();
                    a.setTitle("Urgent Blood Required");
                    a.setCategory("Emergency");
                    a.setBloodGroup(urgent.getBloodGroup());
                    a.setLocation(urgent.getHospitalName() + ", " + urgent.getCity());
                    a.setDetails("Patient " + urgent.getPatientName() + " needs " + urgent.getUnitsRequired() + " unit(s) of " + urgent.getBloodGroup() + ".");
                    a.setPostedDate(urgent.getCreatedAt() == null ? LocalDate.now() : urgent.getCreatedAt().toLocalDate());
                    cardsRow.add(buildAnnouncementCard(a));
                }
                List<DonationCamp> camps = campDAO.getUpcomingCamps(2);
                for (DonationCamp c : camps) {
                    Announcement a = new Announcement();
                    a.setTitle("Blood Donation Camp");
                    a.setCategory("Camp");
                    a.setLocation(c.getLocation() + ", " + c.getCity());
                    a.setDetails(c.getCampName() + "\n" + ValidationUtil.formatDisplayDate(c.getCampDate()) + " | " + c.getCampTime());
                    a.setPostedDate(c.getCampDate());
                    a.setCampId(c.getCampId());
                    cardsRow.add(buildAnnouncementCard(a));
                }
                Announcement awareness = new Announcement();
                awareness.setTitle("Donation Awareness");
                awareness.setCategory("Awareness");
                awareness.setDetails("Be a Hero! Donate Blood and Save Lives.\nA single whole-blood donation can help save up to 3 lives.");
                awareness.setPostedDate(LocalDate.now());
                cardsRow.add(buildAnnouncementCard(awareness));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load announcements: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        cardsRow.revalidate();
        cardsRow.repaint();
    }

    private JPanel buildAnnouncementCard(Announcement a) {
        String cat = a.getCategory() == null ? "Awareness" : a.getCategory();
        Color bg = switch (cat) {
            case "Emergency" -> AppTheme.SOFT_PINK_CARD;
            case "Camp" -> AppTheme.MINT_BG;
            default -> AppTheme.BLUE_BG;
        };
        Color border = switch (cat) {
            case "Emergency" -> AppTheme.BORDER_LIGHT;
            case "Camp" -> AppTheme.MINT_BORDER;
            default -> AppTheme.BLUE_BORDER;
        };

        RoundedPanel card = new RoundedPanel(18, bg);
        card.setBorderColor(border);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(18, 16, 18, 16);

        StatusBadge badge = StatusBadge.forStatus(cat);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        VectorIcons.Kind iconKind = switch (cat) {
            case "Emergency" -> VectorIcons.Kind.WARNING;
            case "Camp" -> VectorIcons.Kind.CAMP;
            default -> VectorIcons.Kind.INFO;
        };
        Color iconColor = switch (cat) {
            case "Emergency" -> AppTheme.PRIMARY_RED;
            case "Camp" -> AppTheme.SUCCESS_GREEN;
            default -> AppTheme.INFO_BLUE;
        };

        JLabel icon = new JLabel(VectorIcons.create(iconKind, 34, iconColor));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(a.getTitle(), SwingConstants.CENTER);
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        StringBuilder bodyHtml = new StringBuilder("<html><div style='text-align:center;'>");
        if (a.getBloodGroup() != null && !a.getBloodGroup().isBlank()) {
            bodyHtml.append("<b>Blood Group : ").append(a.getBloodGroup()).append("</b><br>");
        }
        if (a.getLocation() != null && !a.getLocation().isBlank()) {
            bodyHtml.append("Location : ").append(a.getLocation()).append("<br>");
        }
        if (a.getDetails() != null && !a.getDetails().isBlank()) {
            bodyHtml.append(a.getDetails().replace("\n", "<br>"));
        }
        if (a.getPostedDate() != null) {
            bodyHtml.append("<br><span style='color:#66666E;'>Posted : ")
                    .append(ValidationUtil.formatDisplayDate(a.getPostedDate())).append("</span>");
        }
        bodyHtml.append("</div></html>");

        JLabel body = new JLabel(bodyHtml.toString(), SwingConstants.CENTER);
        body.setFont(AppTheme.FONT_SMALL);
        body.setForeground(AppTheme.TEXT_DARK);
        body.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton btn;
        if ("Emergency".equals(cat)) {
            btn = RoundedButton.primaryRed("View Details");
            btn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                    a.getTitle() + "\n"
                    + (a.getBloodGroup() != null ? "Blood Group: " + a.getBloodGroup() + "\n" : "")
                    + (a.getLocation() != null ? "Location: " + a.getLocation() + "\n" : "")
                    + a.getDetails(),
                    "Urgent Blood Alert", JOptionPane.INFORMATION_MESSAGE));
        } else if ("Camp".equals(cat)) {
            btn = RoundedButton.successGreen("Register Now");
            btn.addActionListener(e -> {
                if (a.getCampId() != null && SessionManager.getCurrentUser() != null) {
                    try {
                        boolean registered = campDAO.registerUserForCamp(a.getCampId(), SessionManager.getCurrentUser().getUserId());
                        JOptionPane.showMessageDialog(this,
                                registered ? "Successfully registered for the blood donation camp!" : "You are already registered for this camp.",
                                "Camp Registration", JOptionPane.INFORMATION_MESSAGE);
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else if (onNavigateToCamps != null) {
                    onNavigateToCamps.run();
                }
            });
        } else {
            btn = RoundedButton.infoBlue("Read More");
            btn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                    "<html><body style='width:320px;'><b>" + a.getTitle() + "</b><br><br>"
                    + a.getDetails().replace("\n", "<br>")
                    + "<br><br>Healthy adults aged 18–65 weighing over 50 kg can donate blood safely every 90 days.</body></html>",
                    "Blood Donation Awareness", JOptionPane.INFORMATION_MESSAGE,
                    new ImageIcon(AssetManager.getBloodDrop(44, 52))));
        }
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 38));
        btn.setPreferredSize(new Dimension(170, 38));

        card.add(badge);
        card.add(Box.createVerticalStrut(10));
        card.add(icon);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(body);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(14));
        card.add(btn);
        return card;
    }
}
