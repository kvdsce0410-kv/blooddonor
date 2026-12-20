package com.blooddonor.ui.seeker;

import com.blooddonor.dao.SeekerDAO;
import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.SeekerProfile;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Blood Seeker My Profile panel matching Reference Image 2.
 */
public class SeekerProfilePanel extends JPanel {

    private final SeekerDAO seekerDAO = new SeekerDAO();
    private final UserDAO userDAO = new UserDAO();
    private final Runnable onUserUpdated;

    private final CircularAvatarLabel avatar = new CircularAvatarLabel(110);
    private final JLabel nameLabel = new JLabel();
    private final JLabel userIdLabel = new JLabel();
    private final JLabel headerEmailLabel = new JLabel();

    private final JLabel dobVal = new JLabel();
    private final JLabel genderVal = new JLabel();
    private final JLabel mobileVal = new JLabel();
    private final JLabel emailVal = new JLabel();

    private final JLabel addressVal = new JLabel();
    private final JLabel cityVal = new JLabel();
    private final JLabel stateVal = new JLabel();
    private final JLabel pinVal = new JLabel();

    private final JLabel totalRequestsVal = new JLabel("0");
    private final JLabel lastRequestVal = new JLabel("No Requests");

    private SeekerProfile currentProfile;

    public SeekerProfilePanel(Runnable onUserUpdated) {
        this.onUserUpdated = onUserUpdated;
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 20, 22));

        JPanel rootStack = new JPanel();
        rootStack.setOpaque(false);
        rootStack.setLayout(new BoxLayout(rootStack, BoxLayout.Y_AXIS));

        // Hero Profile Card
        RoundedPanel heroCard = new RoundedPanel(18, Color.WHITE);
        heroCard.setLayout(new BorderLayout(20, 0));
        heroCard.setContentPadding(18, 22, 18, 22);
        heroCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        avatar.setShowCameraBadge(true);
        avatar.setToolTipText("Click to change profile picture");
        avatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                chooseProfilePhoto();
            }
        });

        JPanel heroInfo = new JPanel();
        heroInfo.setOpaque(false);
        heroInfo.setLayout(new BoxLayout(heroInfo, BoxLayout.Y_AXIS));

        nameLabel.setFont(AppTheme.FONT_TITLE);
        nameLabel.setForeground(AppTheme.TEXT_DARK);
        nameLabel.setAlignmentX(LEFT_ALIGNMENT);

        StatusBadge seekerBadge = StatusBadge.forStatus("Blood Seeker");
        seekerBadge.setAlignmentX(LEFT_ALIGNMENT);

        userIdLabel.setFont(AppTheme.FONT_BODY);
        userIdLabel.setForeground(AppTheme.TEXT_MUTED);
        userIdLabel.setAlignmentX(LEFT_ALIGNMENT);

        headerEmailLabel.setFont(AppTheme.FONT_BODY);
        headerEmailLabel.setForeground(AppTheme.TEXT_MUTED);
        headerEmailLabel.setAlignmentX(LEFT_ALIGNMENT);

        heroInfo.add(nameLabel);
        heroInfo.add(Box.createVerticalStrut(6));
        heroInfo.add(seekerBadge);
        heroInfo.add(Box.createVerticalStrut(8));
        heroInfo.add(userIdLabel);
        heroInfo.add(Box.createVerticalStrut(2));
        heroInfo.add(headerEmailLabel);

        JPanel heroRight = new JPanel();
        heroRight.setOpaque(false);
        heroRight.setLayout(new BoxLayout(heroRight, BoxLayout.Y_AXIS));
        JLabel dropHeart = new JLabel(new ImageIcon(AssetManager.getBloodDrop(60, 70)));
        dropHeart.setAlignmentX(RIGHT_ALIGNMENT);
        RoundedButton editBtn = RoundedButton.primaryRed("Edit Profile");
        editBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.EDIT, 14, Color.WHITE));
        editBtn.setPreferredSize(new Dimension(138, 36));
        editBtn.setMaximumSize(new Dimension(145, 36));
        editBtn.setAlignmentX(RIGHT_ALIGNMENT);
        editBtn.addActionListener(e -> openEditProfileDialog());
        heroRight.add(dropHeart);
        heroRight.add(Box.createVerticalStrut(8));
        heroRight.add(editBtn);

        heroCard.add(avatar, BorderLayout.WEST);
        heroCard.add(heroInfo, BorderLayout.CENTER);
        heroCard.add(heroRight, BorderLayout.EAST);

        // Lower Grid
        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, 16, 16));
        lowerGrid.setOpaque(false);

        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));

        RoundedPanel personalCard = buildSectionCard(VectorIcons.Kind.PROFILE, "Personal Details");
        addDetailRow(personalCard, "Date of Birth :", dobVal);
        addDetailRow(personalCard, "Gender :", genderVal);
        addDetailRow(personalCard, "Mobile :", mobileVal);
        addDetailRow(personalCard, "Email :", emailVal);

        RoundedPanel addressCard = buildSectionCard(VectorIcons.Kind.LOCATION, "Address");
        addDetailRow(addressCard, "Street :", addressVal);
        addDetailRow(addressCard, "City :", cityVal);
        addDetailRow(addressCard, "State :", stateVal);
        addDetailRow(addressCard, "PIN Code :", pinVal);

        leftCol.add(personalCard);
        leftCol.add(Box.createVerticalStrut(14));
        leftCol.add(addressCard);

        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        RoundedPanel summaryCard = new RoundedPanel(18, Color.WHITE);
        summaryCard.setLayout(new BorderLayout(10, 10));
        summaryCard.setContentPadding(18, 20, 18, 20);

        JPanel sumHdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sumHdr.setOpaque(false);
        sumHdr.add(new JLabel(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 18, AppTheme.PRIMARY_RED)));
        JLabel sumTitle = new JLabel("Request Summary");
        sumTitle.setFont(AppTheme.FONT_SUBTITLE);
        sumTitle.setForeground(AppTheme.TEXT_DARK);
        sumHdr.add(sumTitle);

        JPanel sumCenter = new JPanel(new BorderLayout());
        sumCenter.setOpaque(false);
        JPanel countBox = new JPanel();
        countBox.setOpaque(false);
        countBox.setLayout(new BoxLayout(countBox, BoxLayout.Y_AXIS));
        totalRequestsVal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        totalRequestsVal.setForeground(AppTheme.TEXT_DARK);
        totalRequestsVal.setAlignmentX(CENTER_ALIGNMENT);
        JLabel reqCap = new JLabel("Total Requests", SwingConstants.CENTER);
        reqCap.setFont(AppTheme.FONT_SMALL);
        reqCap.setForeground(AppTheme.TEXT_MUTED);
        reqCap.setAlignmentX(CENTER_ALIGNMENT);
        countBox.add(Box.createVerticalGlue());
        countBox.add(totalRequestsVal);
        countBox.add(reqCap);
        countBox.add(Box.createVerticalGlue());

        sumCenter.add(countBox, BorderLayout.CENTER);
        sumCenter.add(new JLabel(new ImageIcon(AssetManager.getBloodDrop(56, 66))), BorderLayout.EAST);

        summaryCard.add(sumHdr, BorderLayout.NORTH);
        summaryCard.add(sumCenter, BorderLayout.CENTER);

        RoundedPanel lastReqCard = new RoundedPanel(18, Color.WHITE);
        lastReqCard.setLayout(new BorderLayout(10, 10));
        lastReqCard.setContentPadding(18, 20, 18, 20);

        JPanel lrHdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lrHdr.setOpaque(false);
        lrHdr.add(new JLabel(VectorIcons.create(VectorIcons.Kind.CAMP, 18, AppTheme.PRIMARY_RED)));
        JLabel lrTitle = new JLabel("Last Request");
        lrTitle.setFont(AppTheme.FONT_SUBTITLE);
        lrTitle.setForeground(AppTheme.TEXT_DARK);
        lrHdr.add(lrTitle);

        lastRequestVal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lastRequestVal.setForeground(AppTheme.TEXT_DARK);
        lastRequestVal.setHorizontalAlignment(SwingConstants.CENTER);

        lastReqCard.add(lrHdr, BorderLayout.NORTH);
        lastReqCard.add(lastRequestVal, BorderLayout.CENTER);

        rightCol.add(summaryCard);
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(lastReqCard);
        rightCol.add(Box.createVerticalGlue());

        lowerGrid.add(leftCol);
        lowerGrid.add(rightCol);

        rootStack.add(heroCard);
        rootStack.add(Box.createVerticalStrut(14));
        rootStack.add(lowerGrid);

        JScrollPane scroll = new JScrollPane(rootStack);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private RoundedPanel buildSectionCard(VectorIcons.Kind icon, String title) {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(16, 20, 16, 20);

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hdr.setOpaque(false);
        hdr.setAlignmentX(LEFT_ALIGNMENT);
        hdr.add(new JLabel(VectorIcons.create(icon, 18, AppTheme.PRIMARY_RED)));
        JLabel t = new JLabel(title);
        t.setFont(AppTheme.FONT_SUBTITLE);
        t.setForeground(AppTheme.TEXT_DARK);
        hdr.add(t);

        card.add(hdr);
        card.add(Box.createVerticalStrut(10));
        return card;
    }

    private void addDetailRow(JPanel card, String key, JLabel valLabel) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel k = new JLabel(key);
        k.setFont(AppTheme.FONT_BODY);
        k.setForeground(AppTheme.TEXT_MUTED);
        k.setPreferredSize(new Dimension(115, 22));
        valLabel.setFont(AppTheme.FONT_BODY_BOLD);
        valLabel.setForeground(AppTheme.TEXT_DARK);
        row.add(k, BorderLayout.WEST);
        row.add(valLabel, BorderLayout.CENTER);
        card.add(row);
        card.add(Box.createVerticalStrut(4));
    }

    public void refreshData() {
        User u = SessionManager.getCurrentUser();
        if (u == null) {
            return;
        }
        try {
            currentProfile = seekerDAO.findByUserId(u.getUserId());
            if (currentProfile == null) {
                return;
            }
            User pu = currentProfile.getUser();
            SessionManager.setCurrentUser(pu);

            avatar.setInitials(pu.getFullName());
            avatar.setAvatarImage(AssetManager.getAvatar(pu.getProfileImage(), pu.getGender()));
            nameLabel.setText(pu.getFullName());
            userIdLabel.setText("User ID : " + currentProfile.getSeekerCode());
            headerEmailLabel.setText("Email : " + pu.getEmail());

            dobVal.setText(ValidationUtil.formatNumericDate(pu.getDob()));
            genderVal.setText(pu.getGender());
            mobileVal.setText(pu.getMobile());
            emailVal.setText(pu.getEmail());

            addressVal.setText(pu.getAddress() == null ? "-" : pu.getAddress());
            cityVal.setText(pu.getCity());
            stateVal.setText(pu.getState());
            pinVal.setText(pu.getPinCode());

            totalRequestsVal.setText(String.valueOf(currentProfile.getTotalRequests()));
            lastRequestVal.setText(currentProfile.getLastRequestDate() == null
                    ? "No Requests Yet"
                    : ValidationUtil.formatDisplayDate(currentProfile.getLastRequestDate()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading seeker profile: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chooseProfilePhoto() {
        if (currentProfile == null) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Image Files (PNG, JPG)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                userDAO.updateProfileImage(currentProfile.getUserId(), file.getAbsolutePath());
                refreshData();
                if (onUserUpdated != null) {
                    onUserUpdated.run();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openEditProfileDialog() {
        if (currentProfile == null) {
            return;
        }
        User u = currentProfile.getUser();
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Edit Seeker Profile",
                JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(470, 510);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JTextField nameF = InputStyler.createTextField("Full Name");
        nameF.setText(u.getFullName());
        JTextField dobF = InputStyler.createTextField("YYYY-MM-DD");
        dobF.setText(u.getDob() == null ? "" : u.getDob().toString());
        JComboBox<String> genderC = InputStyler.createComboBox(new String[]{"Female", "Male", "Other"});
        genderC.setSelectedItem(u.getGender());
        JTextField mobileF = InputStyler.createTextField("Mobile");
        mobileF.setText(u.getMobile());
        JTextField addrF = InputStyler.createTextField("Address");
        addrF.setText(u.getAddress());
        JTextField cityF = InputStyler.createTextField("City");
        cityF.setText(u.getCity());
        JTextField stateF = InputStyler.createTextField("State");
        stateF.setText(u.getState());
        JTextField pinF = InputStyler.createTextField("PIN Code");
        pinF.setText(u.getPinCode());
        JTextField hospF = InputStyler.createTextField("Hospital Name");
        hospF.setText(currentProfile.getHospitalName());

        int r = 0;
        addField(p, g, r++, "Full Name", nameF);
        addField(p, g, r++, "Date of Birth (YYYY-MM-DD)", dobF);
        addField(p, g, r++, "Gender", genderC);
        addField(p, g, r++, "Mobile", mobileF);
        addField(p, g, r++, "Address", addrF);
        addField(p, g, r++, "City", cityF);
        addField(p, g, r++, "State", stateF);
        addField(p, g, r++, "PIN Code", pinF);
        addField(p, g, r++, "Hospital Name", hospF);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        RoundedButton cancel = RoundedButton.outlineGray("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        RoundedButton save = RoundedButton.primaryRed("Save Changes");
        save.addActionListener(e -> {
            LocalDate dob = ValidationUtil.parseFlexibleDate(dobF.getText());
            if (ValidationUtil.isBlank(nameF.getText()) || dob == null
                    || !ValidationUtil.isValidMobile(mobileF.getText())
                    || ValidationUtil.isBlank(cityF.getText())
                    || !ValidationUtil.isValidPinCode(pinF.getText())) {
                JOptionPane.showMessageDialog(dlg, "Please enter valid Name, DOB, Mobile, City, and PIN Code.");
                return;
            }
            u.setFullName(nameF.getText().trim());
            u.setDob(dob);
            u.setGender((String) genderC.getSelectedItem());
            u.setMobile(mobileF.getText().trim());
            u.setAddress(addrF.getText().trim());
            u.setCity(cityF.getText().trim());
            u.setState(stateF.getText().trim());
            u.setPinCode(pinF.getText().trim());
            currentProfile.setHospitalName(hospF.getText().trim());

            try {
                userDAO.updateProfile(u);
                seekerDAO.updateSeekerDetails(currentProfile);
                SessionManager.setCurrentUser(u);
                refreshData();
                if (onUserUpdated != null) {
                    onUserUpdated.run();
                }
                dlg.dispose();
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(cancel);
        btns.add(save);

        g.gridx = 0;
        g.gridy = r;
        g.gridwidth = 2;
        g.insets = new Insets(12, 4, 4, 4);
        p.add(btns, g);

        JScrollPane sp = new JScrollPane(p);
        sp.setBorder(BorderFactory.createEmptyBorder());
        dlg.setContentPane(sp);
        dlg.setVisible(true);
    }

    private void addField(JPanel p, GridBagConstraints base, int row, String label, java.awt.Component comp) {
        GridBagConstraints l = (GridBagConstraints) base.clone();
        l.gridx = 0;
        l.gridy = row;
        l.weightx = 0.38;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL_BOLD);
        lbl.setForeground(AppTheme.TEXT_DARK);
        p.add(lbl, l);

        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 0.62;
        p.add(comp, c);
    }
}
