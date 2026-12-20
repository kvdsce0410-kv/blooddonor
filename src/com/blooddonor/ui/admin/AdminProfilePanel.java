package com.blooddonor.ui.admin;

import com.blooddonor.dao.AdminDAO;
import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.AdminProfile;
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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Admin My Profile panel matching Reference Image 3.
 */
public class AdminProfilePanel extends JPanel {

    private final AdminDAO adminDAO = new AdminDAO();
    private final UserDAO userDAO = new UserDAO();
    private final Runnable onUserUpdated;

    private final CircularAvatarLabel avatar = new CircularAvatarLabel(116);
    private final JLabel titleNameLabel = new JLabel("Admin");
    private final JLabel nameVal = new JLabel("-");
    private final JLabel emailVal = new JLabel("-");
    private final JLabel phoneVal = new JLabel("-");
    private final JLabel joinDateVal = new JLabel("-");
    private final StatusBadge statusBadge = StatusBadge.forStatus("Active");

    private AdminProfile currentProfile;

    public AdminProfilePanel(Runnable onUserUpdated) {
        this.onUserUpdated = onUserUpdated;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(4, 22, 22, 22));

        JPanel centerStack = new JPanel();
        centerStack.setOpaque(false);
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));

        avatar.setShowCameraBadge(true);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setToolTipText("Click to change profile picture");
        avatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                chooseProfilePhoto();
            }
        });

        titleNameLabel.setFont(AppTheme.FONT_TITLE);
        titleNameLabel.setForeground(AppTheme.TEXT_DARK);
        titleNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StatusBadge roleBadge = StatusBadge.forStatus("Administrator");
        roleBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Info card
        RoundedPanel infoCard = new RoundedPanel(16, Color.WHITE);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setContentPadding(16, 22, 16, 22);
        infoCard.setMaximumSize(new Dimension(560, 140));
        infoCard.setAlignmentX(Component.CENTER_ALIGNMENT);
        addRow(infoCard, "Name :", nameVal);
        addRow(infoCard, "Email :", emailVal);
        addRow(infoCard, "Phone :", phoneVal);

        // Account Details Card
        RoundedPanel accCard = new RoundedPanel(16, Color.WHITE);
        accCard.setLayout(new BoxLayout(accCard, BoxLayout.Y_AXIS));
        accCard.setContentPadding(16, 22, 16, 22);
        accCard.setMaximumSize(new Dimension(560, 130));
        accCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel accHdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        accHdr.setOpaque(false);
        accHdr.setAlignmentX(LEFT_ALIGNMENT);
        accHdr.add(new JLabel(VectorIcons.create(VectorIcons.Kind.CAMP, 17, AppTheme.PRIMARY_RED)));
        JLabel accTitle = new JLabel("Account Details");
        accTitle.setFont(AppTheme.FONT_SUBTITLE);
        accTitle.setForeground(AppTheme.TEXT_DARK);
        accHdr.add(accTitle);

        accCard.add(accHdr);
        accCard.add(Box.createVerticalStrut(8));
        addRow(accCard, "Date of Join :", joinDateVal);

        JPanel statusRow = new JPanel(new BorderLayout(10, 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(LEFT_ALIGNMENT);
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel stK = new JLabel("Status :");
        stK.setFont(AppTheme.FONT_BODY);
        stK.setForeground(AppTheme.TEXT_MUTED);
        stK.setPreferredSize(new Dimension(115, 24));
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(statusBadge);
        statusRow.add(stK, BorderLayout.WEST);
        statusRow.add(badgeWrap, BorderLayout.CENTER);
        accCard.add(statusRow);

        RoundedButton editBtn = RoundedButton.primaryRed("Edit Profile");
        editBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.EDIT, 15, Color.WHITE));
        editBtn.setMaximumSize(new Dimension(560, 42));
        editBtn.setPreferredSize(new Dimension(560, 42));
        editBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        editBtn.addActionListener(e -> openEditDialog());

        centerStack.add(avatar);
        centerStack.add(Box.createVerticalStrut(10));
        centerStack.add(titleNameLabel);
        centerStack.add(Box.createVerticalStrut(6));
        centerStack.add(roleBadge);
        centerStack.add(Box.createVerticalStrut(14));
        centerStack.add(infoCard);
        centerStack.add(Box.createVerticalStrut(12));
        centerStack.add(accCard);
        centerStack.add(Box.createVerticalStrut(16));
        centerStack.add(editBtn);
        centerStack.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(centerStack);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
    }

    private void addRow(JPanel card, String key, JLabel val) {
        JPanel r = new JPanel(new BorderLayout(10, 0));
        r.setOpaque(false);
        r.setAlignmentX(LEFT_ALIGNMENT);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel k = new JLabel(key);
        k.setFont(AppTheme.FONT_BODY);
        k.setForeground(AppTheme.TEXT_MUTED);
        k.setPreferredSize(new Dimension(115, 24));
        val.setFont(AppTheme.FONT_BODY_BOLD);
        val.setForeground(AppTheme.TEXT_DARK);
        r.add(k, BorderLayout.WEST);
        r.add(val, BorderLayout.CENTER);
        card.add(r);
        card.add(Box.createVerticalStrut(4));
    }

    public void refreshData() {
        User u = SessionManager.getCurrentUser();
        if (u == null) {
            return;
        }
        try {
            currentProfile = adminDAO.findByUserId(u.getUserId());
            if (currentProfile == null) {
                return;
            }
            User pu = currentProfile.getUser();
            SessionManager.setCurrentUser(pu);

            avatar.setInitials(pu.getFullName());
            avatar.setAvatarImage(AssetManager.getAvatar(pu.getProfileImage(), pu.getGender()));
            titleNameLabel.setText(pu.getFullName());
            nameVal.setText(pu.getFullName());
            emailVal.setText(pu.getEmail());
            phoneVal.setText(pu.getMobile());
            joinDateVal.setText(ValidationUtil.formatNumericDate(currentProfile.getJoinedDate()));
            statusBadge.updateStatus(pu.getStatus());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading admin profile: " + ex.getMessage(),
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
            File f = fc.getSelectedFile();
            try {
                userDAO.updateProfileImage(currentProfile.getUserId(), f.getAbsolutePath());
                refreshData();
                if (onUserUpdated != null) {
                    onUserUpdated.run();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openEditDialog() {
        if (currentProfile == null) {
            return;
        }
        User u = currentProfile.getUser();
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Edit Admin Profile",
                JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(450, 420);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JTextField nameF = InputStyler.createTextField("Full Name");
        nameF.setText(u.getFullName());
        JTextField mobileF = InputStyler.createTextField("Mobile");
        mobileF.setText(u.getMobile());
        JComboBox<String> genderC = InputStyler.createComboBox(new String[]{"Female", "Male", "Other"});
        genderC.setSelectedItem(u.getGender());
        JTextField cityF = InputStyler.createTextField("City");
        cityF.setText(u.getCity());
        JTextField deptF = InputStyler.createTextField("Department");
        deptF.setText(currentProfile.getDepartment());
        JTextField desigF = InputStyler.createTextField("Designation");
        desigF.setText(currentProfile.getDesignation());

        int r = 0;
        addField(p, g, r++, "Full Name", nameF);
        addField(p, g, r++, "Mobile", mobileF);
        addField(p, g, r++, "Gender", genderC);
        addField(p, g, r++, "City", cityF);
        addField(p, g, r++, "Department", deptF);
        addField(p, g, r++, "Designation", desigF);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        RoundedButton cancel = RoundedButton.outlineGray("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        RoundedButton save = RoundedButton.primaryRed("Save Changes");
        save.addActionListener(e -> {
            if (ValidationUtil.isBlank(nameF.getText()) || !ValidationUtil.isValidMobile(mobileF.getText())) {
                JOptionPane.showMessageDialog(dlg, "Please enter a valid Name and Mobile number.");
                return;
            }
            u.setFullName(nameF.getText().trim());
            u.setMobile(mobileF.getText().trim());
            u.setGender((String) genderC.getSelectedItem());
            u.setCity(cityF.getText().trim());
            try {
                userDAO.updateProfile(u);
                adminDAO.updateAdminDetails(u.getUserId(), deptF.getText().trim(), desigF.getText().trim());
                SessionManager.setCurrentUser(u);
                refreshData();
                if (onUserUpdated != null) {
                    onUserUpdated.run();
                }
                dlg.dispose();
                JOptionPane.showMessageDialog(this, "Admin profile updated!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(cancel);
        btns.add(save);

        g.gridx = 0;
        g.gridy = r;
        g.gridwidth = 2;
        p.add(btns, g);
        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void addField(JPanel p, GridBagConstraints base, int row, String label, java.awt.Component comp) {
        GridBagConstraints l = (GridBagConstraints) base.clone();
        l.gridx = 0;
        l.gridy = row;
        l.weightx = 0.36;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL_BOLD);
        p.add(lbl, l);

        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 0.64;
        p.add(comp, c);
    }
}
