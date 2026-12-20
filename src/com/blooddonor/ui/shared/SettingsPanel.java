package com.blooddonor.ui.shared;

import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.User;
import com.blooddonor.service.AuthService;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Reusable Account Settings panel matching Donor, Seeker, and Admin Settings references.
 */
public class SettingsPanel extends JPanel {

    private final AuthService authService = new AuthService();
    private final UserDAO userDAO = new UserDAO();
    private final boolean adminMode;
    private final Runnable onLogout;
    private final Runnable onAccountDeleted;

    public SettingsPanel(boolean adminMode, Runnable onLogout, Runnable onAccountDeleted) {
        this.adminMode = adminMode;
        this.onLogout = onLogout;
        this.onAccountDeleted = onAccountDeleted;

        setOpaque(false);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(6, 22, 22, 22));

        JPanel centerStack = new JPanel();
        centerStack.setOpaque(false);
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));

        if (adminMode) {
            JLabel gearHero = new JLabel(new ImageIcon(AssetManager.getSettingsGear3D(135)));
            gearHero.setAlignmentX(CENTER_ALIGNMENT);
            centerStack.add(gearHero);
            centerStack.add(Box.createVerticalStrut(14));
        }

        RoundedPanel card = new RoundedPanel(18, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(18, 22, 18, 22);
        card.setMaximumSize(new Dimension(760, 380));
        card.setAlignmentX(CENTER_ALIGNMENT);

        JLabel hdr = new JLabel("Account Settings");
        hdr.setFont(AppTheme.FONT_SUBTITLE);
        hdr.setForeground(AppTheme.TEXT_DARK);
        hdr.setAlignmentX(LEFT_ALIGNMENT);
        card.add(hdr);
        card.add(Box.createVerticalStrut(12));

        card.add(buildSettingRow(VectorIcons.Kind.LOCK, "Change Password", this::openChangePasswordDialog));
        card.add(divider());
        card.add(buildSettingRow(VectorIcons.Kind.BELL, "Notification Preferences", this::openNotificationPrefsDialog));
        card.add(divider());
        card.add(buildSettingRow(VectorIcons.Kind.SHIELD, "Privacy Settings", this::openPrivacyDialog));
        card.add(divider());
        if (adminMode) {
            card.add(buildSettingRow(VectorIcons.Kind.SETTINGS, "Account Settings", this::openAccountSummaryDialog));
        } else {
            card.add(buildSettingRow(VectorIcons.Kind.TRASH, "Delete Account", this::handleDeleteAccount));
        }

        centerStack.add(card);
        centerStack.add(Box.createVerticalStrut(16));

        RoundedButton logoutBtn = adminMode
                ? RoundedButton.primaryRed("Logout")
                : RoundedButton.outlinePink("Logout");
        logoutBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.LOGOUT, 16,
                adminMode ? Color.WHITE : AppTheme.PRIMARY_RED));
        logoutBtn.setMaximumSize(new Dimension(760, 44));
        logoutBtn.setPreferredSize(new Dimension(760, 44));
        logoutBtn.setAlignmentX(CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> onLogout.run());

        centerStack.add(logoutBtn);
        centerStack.add(Box.createVerticalGlue());

        add(centerStack, BorderLayout.CENTER);
    }

    private JPanel buildSettingRow(VectorIcons.Kind iconKind, String label, Runnable action) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.setBorder(new EmptyBorder(12, 8, 12, 8));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(new JLabel(VectorIcons.create(iconKind, 18, AppTheme.PRIMARY_RED)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY_BOLD);
        lbl.setForeground(AppTheme.TEXT_DARK);
        left.add(lbl);

        JLabel chevron = new JLabel("\u203A");
        chevron.setFont(AppTheme.FONT_TITLE);
        chevron.setForeground(AppTheme.TEXT_MUTED);

        row.add(left, BorderLayout.WEST);
        row.add(chevron, BorderLayout.EAST);

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                row.setOpaque(true);
                row.setBackground(AppTheme.SOFT_PINK_CARD);
                row.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                row.setOpaque(false);
                row.repaint();
            }
        });
        return row;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER_GRAY);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private void openChangePasswordDialog() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Change Password",
                JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(400, 320);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JPasswordField curPass = InputStyler.createPasswordField();
        JPasswordField newPass = InputStyler.createPasswordField();
        JPasswordField confPass = InputStyler.createPasswordField();

        g.gridy = 0; p.add(new JLabel("Current Password"), g);
        g.gridy = 1; p.add(curPass, g);
        g.gridy = 2; p.add(new JLabel("New Password (min 6 chars)"), g);
        g.gridy = 3; p.add(newPass, g);
        g.gridy = 4; p.add(new JLabel("Confirm New Password"), g);
        g.gridy = 5; p.add(confPass, g);

        RoundedButton saveBtn = RoundedButton.primaryRed("Update Password");
        saveBtn.addActionListener(e -> {
            String cp = new String(curPass.getPassword());
            String np = new String(newPass.getPassword());
            String cf = new String(confPass.getPassword());
            if (np.length() < 6 || !np.equals(cf)) {
                JOptionPane.showMessageDialog(dlg, "New password must be at least 6 characters and match confirmation.");
                return;
            }
            try {
                authService.changePassword(user.getUserId(), cp, np);
                JOptionPane.showMessageDialog(dlg, "Password updated successfully.");
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        g.gridy = 6;
        g.insets = new Insets(12, 4, 4, 4);
        p.add(saveBtn, g);
        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void openNotificationPrefsDialog() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        JCheckBox emailChk = new JCheckBox("Receive Email Notifications", user.isNotifyEmail());
        JCheckBox urgentChk = new JCheckBox("Receive Urgent Blood Request Alerts", user.isNotifyUrgent());
        emailChk.setBackground(Color.WHITE);
        urgentChk.setBackground(Color.WHITE);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.add(emailChk);
        p.add(Box.createVerticalStrut(8));
        p.add(urgentChk);

        int res = JOptionPane.showConfirmDialog(this, p, "Notification Preferences",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                userDAO.updatePreferences(user.getUserId(), emailChk.isSelected(),
                        urgentChk.isSelected(), user.isPrivacyPublicProfile());
                user.setNotifyEmail(emailChk.isSelected());
                user.setNotifyUrgent(urgentChk.isSelected());
                JOptionPane.showMessageDialog(this, "Notification preferences saved.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openPrivacyDialog() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        JCheckBox publicChk = new JCheckBox("Allow seekers/donors to discover my profile in Find Blood Donors",
                user.isPrivacyPublicProfile());
        publicChk.setBackground(Color.WHITE);

        int res = JOptionPane.showConfirmDialog(this, publicChk, "Privacy Settings",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                userDAO.updatePreferences(user.getUserId(), user.isNotifyEmail(),
                        user.isNotifyUrgent(), publicChk.isSelected());
                user.setPrivacyPublicProfile(publicChk.isSelected());
                JOptionPane.showMessageDialog(this, "Privacy settings updated.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAccountSummaryDialog() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Account Name: " + user.getFullName()
                + "\nEmail: " + user.getEmail()
                + "\nRole: " + user.getRole()
                + "\nStatus: " + user.getStatus()
                + "\nCity: " + user.getCity(),
                "Account Settings", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDeleteAccount() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete your account?\nThis action cannot be undone.",
                "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                userDAO.deleteUser(user.getUserId());
                SessionManager.clear();
                JOptionPane.showMessageDialog(this, "Your account has been deleted.");
                onAccountDeleted.run();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
