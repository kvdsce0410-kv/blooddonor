package com.blooddonor.ui.shared;

import com.blooddonor.dao.DonorDAO;
import com.blooddonor.model.DonorProfile;
import com.blooddonor.ui.components.CircularAvatarLabel;
import com.blooddonor.ui.components.InputStyler;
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
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Find Blood Donors panel matching Reference Images 1 & 2.
 */
public class FindDonorsPanel extends JPanel {

    private final DonorDAO donorDAO = new DonorDAO();
    private final JComboBox<String> bloodGroupCombo;
    private final JTextField cityField;
    private final JPanel cardsGrid;
    private int currentLimit = 6;

    public FindDonorsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(6, 22, 22, 22));

        // Search filter bar
        RoundedPanel searchBar = new RoundedPanel(16, Color.WHITE);
        searchBar.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchBar.setContentPadding(8, 12, 8, 12);

        List<String> bgOptions = new ArrayList<>();
        bgOptions.add("Select Blood Group");
        for (String bg : ValidationUtil.BLOOD_GROUPS) {
            bgOptions.add(bg);
        }
        bloodGroupCombo = InputStyler.createComboBox(bgOptions.toArray(new String[0]));
        bloodGroupCombo.setPreferredSize(new Dimension(210, 38));

        cityField = InputStyler.createTextField("Enter City");
        cityField.setPreferredSize(new Dimension(280, 38));

        RoundedButton searchBtn = RoundedButton.primaryRed("Search");
        searchBtn.setPreferredSize(new Dimension(120, 38));
        searchBtn.addActionListener(e -> {
            currentLimit = 24;
            loadDonors();
        });

        searchBar.add(bloodGroupCombo);
        searchBar.add(cityField);
        searchBar.add(searchBtn);

        // Available Donors Header
        JPanel sectionHdr = new JPanel(new BorderLayout());
        sectionHdr.setOpaque(false);
        JLabel title = new JLabel("Available Donors");
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_DARK);

        JButton viewAllBtn = new JButton("View All \u2192");
        viewAllBtn.setFont(AppTheme.FONT_SMALL_BOLD);
        viewAllBtn.setForeground(AppTheme.PRIMARY_RED);
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> {
            bloodGroupCombo.setSelectedIndex(0);
            cityField.setText("");
            currentLimit = 0;
            loadDonors();
        });
        sectionHdr.add(title, BorderLayout.WEST);
        sectionHdr.add(viewAllBtn, BorderLayout.EAST);

        JPanel topBlock = new JPanel(new BorderLayout(0, 14));
        topBlock.setOpaque(false);
        topBlock.add(searchBar, BorderLayout.NORTH);
        topBlock.add(sectionHdr, BorderLayout.SOUTH);

        cardsGrid = new JPanel(new GridLayout(0, 3, 16, 16));
        cardsGrid.setOpaque(false);

        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setOpaque(false);
        gridHolder.add(cardsGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridHolder);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topBlock, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        loadDonors();
    }

    private void loadDonors() {
        cardsGrid.removeAll();
        try {
            String bg = (String) bloodGroupCombo.getSelectedItem();
            String city = cityField.getText();
            List<DonorProfile> donors = donorDAO.searchAvailableDonors(bg, city, currentLimit);
            if (donors.isEmpty()) {
                cardsGrid.setLayout(new BorderLayout());
                RoundedPanel emptyCard = new RoundedPanel(16, Color.WHITE);
                emptyCard.setContentPadding(30, 24, 30, 24);
                emptyCard.setLayout(new BorderLayout());
                JLabel msg = new JLabel("No matching available donors found in the database.", SwingConstants.CENTER);
                msg.setFont(AppTheme.FONT_BODY);
                msg.setForeground(AppTheme.TEXT_MUTED);
                emptyCard.add(msg, BorderLayout.CENTER);
                cardsGrid.add(emptyCard);
            } else {
                cardsGrid.setLayout(new GridLayout(0, 3, 16, 16));
                for (DonorProfile dp : donors) {
                    cardsGrid.add(buildDonorCard(dp));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load donors: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel buildDonorCard(DonorProfile dp) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(18, 16, 18, 16);

        CircularAvatarLabel avatar = new CircularAvatarLabel(76);
        avatar.setInitials(dp.getUser().getFullName());
        avatar.setAvatarImage(AssetManager.getAvatar(dp.getUser().getProfileImage(), dp.getUser().getGender()));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = new JLabel(dp.getUser().getFullName(), SwingConstants.CENTER);
        name.setFont(AppTheme.FONT_SUBTITLE);
        name.setForeground(AppTheme.TEXT_DARK);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        StatusBadge bgBadge = new StatusBadge(dp.getBloodGroup(), AppTheme.PRIMARY_RED, Color.WHITE);
        bgBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel locRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        locRow.setOpaque(false);
        locRow.add(new JLabel(VectorIcons.create(VectorIcons.Kind.LOCATION, 14, AppTheme.PRIMARY_RED)));
        JLabel cityLbl = new JLabel(dp.getUser().getCity());
        cityLbl.setFont(AppTheme.FONT_SMALL);
        cityLbl.setForeground(AppTheme.TEXT_MUTED);
        locRow.add(cityLbl);

        RoundedButton contactBtn = RoundedButton.primaryRed("Contact");
        contactBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.PHONE, 14, Color.WHITE));
        contactBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        contactBtn.setMaximumSize(new Dimension(180, 36));
        contactBtn.setPreferredSize(new Dimension(170, 36));
        contactBtn.addActionListener(e -> showContactDialog(dp));

        card.add(avatar);
        card.add(Box.createVerticalStrut(10));
        card.add(name);
        card.add(Box.createVerticalStrut(6));
        card.add(bgBadge);
        card.add(Box.createVerticalStrut(8));
        card.add(locRow);
        card.add(Box.createVerticalStrut(12));
        card.add(contactBtn);
        return card;
    }

    private void showContactDialog(DonorProfile dp) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Donor Contact Details",
                JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(390, 310);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(AppTheme.LIGHT_PINK_BG);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(16, 18, 16, 18);

        JLabel title = new JLabel(dp.getUser().getFullName() + " (" + dp.getBloodGroup() + ")");
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.PRIMARY_RED);

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(infoLine("Donor ID:", dp.getDonorCode()));
        card.add(infoLine("Mobile:", dp.getUser().getMobile()));
        card.add(infoLine("Email:", dp.getUser().getEmail()));
        card.add(infoLine("Location:", dp.getUser().getCity() + ", " + dp.getUser().getState()));
        card.add(infoLine("Status:", dp.getAvailabilityStatus()));

        root.add(card, BorderLayout.CENTER);

        RoundedButton closeBtn = RoundedButton.primaryRed("Close");
        closeBtn.addActionListener(e -> dlg.dispose());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        foot.setOpaque(false);
        foot.add(closeBtn);
        root.add(foot, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private JPanel infoLine(String key, String val) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel k = new JLabel(key);
        k.setFont(AppTheme.FONT_SMALL_BOLD);
        k.setForeground(AppTheme.TEXT_MUTED);
        JLabel v = new JLabel(val == null ? "-" : val);
        v.setFont(AppTheme.FONT_BODY_BOLD);
        v.setForeground(AppTheme.TEXT_DARK);
        p.add(k, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }
}
