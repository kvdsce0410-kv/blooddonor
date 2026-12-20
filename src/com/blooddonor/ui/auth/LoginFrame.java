package com.blooddonor.ui.auth;

import com.blooddonor.model.User;
import com.blooddonor.service.AuthService;
import com.blooddonor.ui.admin.AdminDashboardFrame;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.donor.DonorDashboardFrame;
import com.blooddonor.ui.seeker.SeekerDashboardFrame;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Step 2: Login Screen with Email, Show/Hide Password, Sign In As role selector,
 * Forgot Password flow, and Create Account navigation.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JCheckBox showPasswordCheck;
    private final JComboBox<String> roleCombo;

    public LoginFrame() {
        this("", "Donor");
    }

    public LoginFrame(String prefillEmail, String prefillRole) {
        setTitle("Smart Blood Donor Finder — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 650);
        setMinimumSize(new Dimension(880, 580));
        setLocationRelativeTo(null);

        PinkWaveHeaderPanel root = new PinkWaveHeaderPanel(new GridBagLayout());
        root.setDrawEcgLine(true);

        RoundedPanel card = new RoundedPanel(22, Color.WHITE);
        card.setLayout(new BorderLayout(24, 0));
        card.setPreferredSize(new Dimension(820, 500));
        card.setContentPadding(24, 24, 24, 24);

        // Left decorative panel
        RoundedPanel leftBrand = new RoundedPanel(18, AppTheme.SOFT_PINK_CARD);
        leftBrand.setGradient(AppTheme.SOFT_PINK_CARD, new Color(0xFF, 0xE0, 0xE5));
        leftBrand.setShowShadow(false);
        leftBrand.setPreferredSize(new Dimension(320, 440));
        leftBrand.setLayout(new BoxLayout(leftBrand, BoxLayout.Y_AXIS));
        leftBrand.setContentPadding(26, 20, 26, 20);

        JLabel dropImg = new JLabel(new ImageIcon(AssetManager.getBloodDrop(110, 130)));
        dropImg.setAlignmentX(CENTER_ALIGNMENT);
        JLabel bagImg = new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(140, 140)));
        bagImg.setAlignmentX(CENTER_ALIGNMENT);

        JLabel leftTitle = new JLabel("Smart Blood Donor Finder");
        leftTitle.setFont(AppTheme.FONT_SUBTITLE);
        leftTitle.setForeground(AppTheme.DARK_RED);
        leftTitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel leftSub = new JLabel("<html><div style='text-align:center;'>Donate Blood, Save Lives.<br>Sign in as Donor, Blood Seeker, or Admin.</div></html>");
        leftSub.setFont(AppTheme.FONT_SMALL);
        leftSub.setForeground(AppTheme.TEXT_MUTED);
        leftSub.setAlignmentX(CENTER_ALIGNMENT);

        leftBrand.add(Box.createVerticalGlue());
        leftBrand.add(dropImg);
        leftBrand.add(Box.createVerticalStrut(6));
        leftBrand.add(bagImg);
        leftBrand.add(Box.createVerticalStrut(12));
        leftBrand.add(leftTitle);
        leftBrand.add(Box.createVerticalStrut(6));
        leftBrand.add(leftSub);
        leftBrand.add(Box.createVerticalGlue());

        // Right Login Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int r = 0;
        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(AppTheme.TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = r++;
        gbc.gridwidth = 2;
        formPanel.add(heading, gbc);

        JLabel subHeading = new JLabel("Sign in to access your dashboard");
        subHeading.setFont(AppTheme.FONT_BODY);
        subHeading.setForeground(AppTheme.TEXT_MUTED);
        gbc.gridy = r++;
        formPanel.add(subHeading, gbc);

        gbc.gridy = r++;
        formPanel.add(Box.createVerticalStrut(6), gbc);

        // Sign in as dropdown
        gbc.gridwidth = 2;
        gbc.gridy = r++;
        formPanel.add(fieldLabel("Sign in as"), gbc);

        roleCombo = InputStyler.createComboBox(new String[]{"Donor", "Blood Seeker", "Admin"});
        if (prefillRole != null && !prefillRole.isEmpty()) {
            roleCombo.setSelectedItem(prefillRole);
        }
        gbc.gridy = r++;
        formPanel.add(roleCombo, gbc);

        // Email
        gbc.gridy = r++;
        formPanel.add(fieldLabel("Email Address"), gbc);

        emailField = InputStyler.createTextField("Enter your registered email");
        if (prefillEmail != null && !prefillEmail.isEmpty()) {
            emailField.setText(prefillEmail);
        }
        gbc.gridy = r++;
        formPanel.add(emailField, gbc);

        // Password
        gbc.gridy = r++;
        formPanel.add(fieldLabel("Password"), gbc);

        passwordField = InputStyler.createPasswordField();
        char defaultEcho = passwordField.getEchoChar();
        gbc.gridy = r++;
        formPanel.add(passwordField, gbc);

        // Show/Hide Password & Forgot Password row
        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        showPasswordCheck = new JCheckBox("Show Password");
        showPasswordCheck.setOpaque(false);
        showPasswordCheck.setFont(AppTheme.FONT_SMALL);
        showPasswordCheck.setForeground(AppTheme.TEXT_MUTED);
        showPasswordCheck.addActionListener(e ->
                passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : defaultEcho));

        JButton forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setFont(AppTheme.FONT_SMALL_BOLD);
        forgotBtn.setForeground(AppTheme.PRIMARY_RED);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setBorderPainted(false);
        forgotBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotBtn.addActionListener(e -> openForgotPasswordDialog());

        optionsRow.add(showPasswordCheck, BorderLayout.WEST);
        optionsRow.add(forgotBtn, BorderLayout.EAST);
        gbc.gridy = r++;
        formPanel.add(optionsRow, gbc);

        // Sign In button
        RoundedButton signInBtn = RoundedButton.primaryRed("Sign In");
        signInBtn.setPreferredSize(new Dimension(260, 42));
        signInBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.LOCK, 15, Color.WHITE));
        signInBtn.addActionListener(e -> performLogin());
        gbc.gridy = r++;
        gbc.insets = new Insets(12, 4, 8, 4);
        formPanel.add(signInBtn, gbc);

        // Footer links
        JPanel footerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        footerRow.setOpaque(false);
        JLabel noAcc = new JLabel("Don't have an account?");
        noAcc.setFont(AppTheme.FONT_SMALL);
        noAcc.setForeground(AppTheme.TEXT_MUTED);

        JButton createAccLink = new JButton("Create Account");
        createAccLink.setFont(AppTheme.FONT_SMALL_BOLD);
        createAccLink.setForeground(AppTheme.PRIMARY_RED);
        createAccLink.setContentAreaFilled(false);
        createAccLink.setBorderPainted(false);
        createAccLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createAccLink.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        JButton backWelcome = new JButton("← Back");
        backWelcome.setFont(AppTheme.FONT_SMALL);
        backWelcome.setForeground(AppTheme.TEXT_MUTED);
        backWelcome.setContentAreaFilled(false);
        backWelcome.setBorderPainted(false);
        backWelcome.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backWelcome.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });

        footerRow.add(backWelcome);
        footerRow.add(noAcc);
        footerRow.add(createAccLink);

        gbc.gridy = r;
        gbc.insets = new Insets(4, 4, 4, 4);
        formPanel.add(footerRow, gbc);

        card.add(leftBrand, BorderLayout.WEST);
        card.add(formPanel, BorderLayout.CENTER);

        root.add(card);
        setContentPane(root);
        getRootPane().setDefaultButton(signInBtn);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_SMALL_BOLD);
        lbl.setForeground(AppTheme.TEXT_DARK);
        return lbl;
    }

    private void performLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your password.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authService.login(email, pass, role);
            openDashboardForUser(user);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sign In Failed", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error:\n" + ex.getMessage(), "MySQL Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDashboardForUser(User user) {
        switch (user.getRole().toUpperCase()) {
            case "DONOR" -> new DonorDashboardFrame(user).setVisible(true);
            case "SEEKER" -> new SeekerDashboardFrame(user).setVisible(true);
            case "ADMIN" -> new AdminDashboardFrame(user).setVisible(true);
            default -> JOptionPane.showMessageDialog(this, "Unknown role: " + user.getRole());
        }
    }

    private void openForgotPasswordDialog() {
        JDialog dlg = new JDialog(this, "Reset Password", true);
        dlg.setSize(410, 340);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JTextField fEmail = InputStyler.createTextField("Registered email");
        fEmail.setText(emailField.getText().trim());
        JTextField fMobile = InputStyler.createTextField("Registered mobile number");
        JPasswordField fNewPass = InputStyler.createPasswordField();

        g.gridy = 0; p.add(fieldLabel("Registered Email"), g);
        g.gridy = 1; p.add(fEmail, g);
        g.gridy = 2; p.add(fieldLabel("Registered Mobile Number"), g);
        g.gridy = 3; p.add(fMobile, g);
        g.gridy = 4; p.add(fieldLabel("New Password (min 6 characters)"), g);
        g.gridy = 5; p.add(fNewPass, g);

        RoundedButton resetBtn = RoundedButton.primaryRed("Update Password");
        resetBtn.addActionListener(e -> {
            String em = fEmail.getText().trim();
            String mob = fMobile.getText().trim();
            String np = new String(fNewPass.getPassword());
            if (!ValidationUtil.isValidEmail(em) || !ValidationUtil.isValidMobile(mob) || np.length() < 6) {
                JOptionPane.showMessageDialog(dlg, "Please provide valid email, mobile, and new password (6+ chars).");
                return;
            }
            try {
                authService.resetPasswordByEmailAndMobile(em, mob, np);
                JOptionPane.showMessageDialog(dlg, "Password updated successfully. You can now sign in.");
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        g.gridy = 6;
        g.insets = new Insets(12, 4, 4, 4);
        p.add(resetBtn, g);
        dlg.setContentPane(p);
        dlg.setVisible(true);
    }
}
