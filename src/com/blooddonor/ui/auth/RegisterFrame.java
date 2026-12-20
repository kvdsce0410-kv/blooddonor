package com.blooddonor.ui.auth;

import com.blooddonor.model.AdminProfile;
import com.blooddonor.model.DonorProfile;
import com.blooddonor.model.SeekerProfile;
import com.blooddonor.model.User;
import com.blooddonor.service.AuthService;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import com.blooddonor.util.PasswordUtil;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

/**
 * Step 3: Create Account screen with common registration fields and dynamic
 * role-specific panels for Donor, Blood Seeker, and Admin.
 */
public class RegisterFrame extends JFrame {

    private final AuthService authService = new AuthService();

    // Common fields
    private final JTextField fullNameField = InputStyler.createTextField("Full Name");
    private final JTextField dobField = InputStyler.createTextField("YYYY-MM-DD (e.g. 2002-05-12)");
    private final JComboBox<String> genderCombo = InputStyler.createComboBox(new String[]{"Female", "Male", "Other"});
    private final JTextField mobileField = InputStyler.createTextField("10-digit mobile number");
    private final JTextField emailField = InputStyler.createTextField("you@example.com");
    private final JPasswordField passwordField = InputStyler.createPasswordField();
    private final JPasswordField confirmPasswordField = InputStyler.createPasswordField();
    private final JTextField addressField = InputStyler.createTextField("Street / Area");
    private final JTextField cityField = InputStyler.createTextField("City");
    private final JTextField stateField = InputStyler.createTextField("State");
    private final JTextField pinField = InputStyler.createTextField("PIN Code (e.g. 560001)");
    private final JComboBox<String> accountTypeCombo = InputStyler.createComboBox(new String[]{"Donor", "Blood Seeker", "Admin"});

    // Role dynamic cards
    private final CardLayout roleCardLayout = new CardLayout();
    private final JPanel roleCardsPanel = new JPanel(roleCardLayout);

    // Donor fields
    private final JComboBox<String> donorBloodGroupCombo = InputStyler.createComboBox(ValidationUtil.BLOOD_GROUPS);
    private final JTextField donorLastDonationField = InputStyler.createTextField("YYYY-MM-DD (optional)");
    private final JComboBox<String> donorAvailabilityCombo = InputStyler.createComboBox(new String[]{"Available to Donate", "Unavailable"});

    // Seeker fields
    private final JComboBox<String> seekerBloodGroupCombo = InputStyler.createComboBox(ValidationUtil.BLOOD_GROUPS);
    private final JTextField seekerHospitalField = InputStyler.createTextField("Hospital Name");
    private final JTextField seekerPatientField = InputStyler.createTextField("Patient Name");
    private final JSpinner seekerUnitsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JTextField seekerRequiredDateField = InputStyler.createTextField("YYYY-MM-DD");

    // Admin fields
    private final JTextField adminDeptField = InputStyler.createTextField("Blood Bank Operations");
    private final JTextField adminDesigField = InputStyler.createTextField("Administrator");

    public RegisterFrame() {
        setTitle("Smart Blood Donor Finder — Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 740);
        setMinimumSize(new Dimension(920, 650));
        setLocationRelativeTo(null);

        PinkWaveHeaderPanel root = new PinkWaveHeaderPanel(new BorderLayout(16, 16));
        root.setBorder(new EmptyBorder(18, 28, 20, 28));

        // Header
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.add(new JLabel(new ImageIcon(AssetManager.getBloodDrop(34, 40))));
        JLabel hdr = new JLabel("Create Your Account");
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 22));
        hdr.setForeground(AppTheme.TEXT_DARK);
        brand.add(hdr);

        JButton backLogin = new JButton("Already have an account? Sign In");
        backLogin.setFont(AppTheme.FONT_BODY_BOLD);
        backLogin.setForeground(AppTheme.PRIMARY_RED);
        backLogin.setContentAreaFilled(false);
        backLogin.setBorderPainted(false);
        backLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLogin.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        top.add(brand, BorderLayout.WEST);
        top.add(backLogin, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        // Main Form Card inside ScrollPane
        RoundedPanel formCard = new RoundedPanel(20, Color.WHITE);
        formCard.setLayout(new BorderLayout(16, 16));
        formCard.setContentPadding(22, 26, 22, 26);

        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.5;

        int row = 0;
        addSectionTitle(fieldsGrid, "Personal & Account Information", row++, g);

        addPair(fieldsGrid, row++, "Full Name *", fullNameField, "Account Type *", accountTypeCombo, g);
        addPair(fieldsGrid, row++, "Date of Birth * (YYYY-MM-DD)", dobField, "Gender *", genderCombo, g);
        addPair(fieldsGrid, row++, "Mobile Number *", mobileField, "Email Address *", emailField, g);
        addPair(fieldsGrid, row++, "Password * (min 6 chars)", passwordField, "Confirm Password *", confirmPasswordField, g);
        addPair(fieldsGrid, row++, "Address *", addressField, "City *", cityField, g);
        addPair(fieldsGrid, row++, "State *", stateField, "PIN Code *", pinField, g);

        // Dynamic role panel
        buildRoleCards();
        g.gridx = 0;
        g.gridy = row++;
        g.gridwidth = 2;
        g.insets = new Insets(14, 8, 8, 8);
        fieldsGrid.add(roleCardsPanel, g);

        accountTypeCombo.addActionListener(e -> {
            String sel = (String) accountTypeCombo.getSelectedItem();
            roleCardLayout.show(roleCardsPanel, sel);
        });
        roleCardLayout.show(roleCardsPanel, "Donor");

        // Submit button row
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        actions.setOpaque(false);
        RoundedButton cancelBtn = RoundedButton.outlineGray("Back to Welcome");
        cancelBtn.setPreferredSize(new Dimension(150, 42));
        cancelBtn.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });

        RoundedButton submitBtn = RoundedButton.primaryRed("Create Account");
        submitBtn.setPreferredSize(new Dimension(180, 42));
        submitBtn.addActionListener(e -> handleRegistration());
        actions.add(cancelBtn);
        actions.add(submitBtn);

        JScrollPane scroll = new JScrollPane(fieldsGrid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        formCard.add(scroll, BorderLayout.CENTER);
        formCard.add(actions, BorderLayout.SOUTH);

        root.add(formCard, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void buildRoleCards() {
        // Donor Panel
        RoundedPanel donorPanel = new RoundedPanel(16, AppTheme.SOFT_PINK_CARD);
        donorPanel.setShowShadow(false);
        donorPanel.setContentPadding(14, 16, 14, 16);
        donorPanel.setLayout(new GridBagLayout());
        GridBagConstraints dg = new GridBagConstraints();
        dg.insets = new Insets(5, 8, 5, 8);
        dg.fill = GridBagConstraints.HORIZONTAL;
        dg.weightx = 0.5;
        addSectionTitle(donorPanel, "Donor Specific Details", 0, dg);
        addPair(donorPanel, 1, "Blood Group *", donorBloodGroupCombo, "Availability Status *", donorAvailabilityCombo, dg);
        addPair(donorPanel, 2, "Last Donation Date (optional)", donorLastDonationField, "", new JLabel(), dg);

        // Blood Seeker Panel
        RoundedPanel seekerPanel = new RoundedPanel(16, AppTheme.SOFT_PINK_CARD);
        seekerPanel.setShowShadow(false);
        seekerPanel.setContentPadding(14, 16, 14, 16);
        seekerPanel.setLayout(new GridBagLayout());
        GridBagConstraints sg = new GridBagConstraints();
        sg.insets = new Insets(5, 8, 5, 8);
        sg.fill = GridBagConstraints.HORIZONTAL;
        sg.weightx = 0.5;
        seekerUnitsSpinner.setFont(AppTheme.FONT_BODY);
        seekerUnitsSpinner.setPreferredSize(new Dimension(220, 38));
        seekerRequiredDateField.setText(LocalDate.now().plusDays(1).toString());
        addSectionTitle(seekerPanel, "Blood Seeker Specific Details", 0, sg);
        addPair(seekerPanel, 1, "Blood Group Required *", seekerBloodGroupCombo, "Hospital Name *", seekerHospitalField, sg);
        addPair(seekerPanel, 2, "Patient Name *", seekerPatientField, "Units Required *", seekerUnitsSpinner, sg);
        addPair(seekerPanel, 3, "Required Date * (YYYY-MM-DD)", seekerRequiredDateField, "", new JLabel(), sg);

        // Admin Panel
        RoundedPanel adminPanel = new RoundedPanel(16, AppTheme.SOFT_PINK_CARD);
        adminPanel.setShowShadow(false);
        adminPanel.setContentPadding(14, 16, 14, 16);
        adminPanel.setLayout(new GridBagLayout());
        GridBagConstraints ag = new GridBagConstraints();
        ag.insets = new Insets(5, 8, 5, 8);
        ag.fill = GridBagConstraints.HORIZONTAL;
        ag.weightx = 0.5;
        adminDeptField.setText("Blood Bank Operations");
        adminDesigField.setText("Administrator");
        addSectionTitle(adminPanel, "Administrator Details", 0, ag);
        addPair(adminPanel, 1, "Department *", adminDeptField, "Designation *", adminDesigField, ag);

        roleCardsPanel.setOpaque(false);
        roleCardsPanel.add(donorPanel, "Donor");
        roleCardsPanel.add(seekerPanel, "Blood Seeker");
        roleCardsPanel.add(adminPanel, "Admin");
    }

    private void addSectionTitle(JPanel panel, String title, int row, GridBagConstraints g) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(AppTheme.FONT_SUBTITLE);
        lbl.setForeground(AppTheme.DARK_RED);
        GridBagConstraints sg = (GridBagConstraints) g.clone();
        sg.gridx = 0;
        sg.gridy = row;
        sg.gridwidth = 2;
        panel.add(lbl, sg);
    }

    private void addPair(JPanel panel, int row, String l1, java.awt.Component c1,
                         String l2, java.awt.Component c2, GridBagConstraints g) {
        GridBagConstraints left = (GridBagConstraints) g.clone();
        left.gridx = 0;
        left.gridy = row;
        left.gridwidth = 1;
        panel.add(labeledField(l1, c1), left);

        GridBagConstraints right = (GridBagConstraints) g.clone();
        right.gridx = 1;
        right.gridy = row;
        right.gridwidth = 1;
        panel.add(labeledField(l2, c2), right);
    }

    private JPanel labeledField(String label, java.awt.Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(AppTheme.FONT_SMALL_BOLD);
        l.setForeground(AppTheme.TEXT_DARK);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void handleRegistration() {
        String fullName = fullNameField.getText().trim();
        LocalDate dob = ValidationUtil.parseFlexibleDate(dobField.getText());
        String gender = (String) genderCombo.getSelectedItem();
        String mobile = mobileField.getText().trim();
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());
        String address = addressField.getText().trim();
        String city = cityField.getText().trim();
        String state = stateField.getText().trim();
        String pin = pinField.getText().trim();
        String accountType = (String) accountTypeCombo.getSelectedItem();

        if (ValidationUtil.isBlank(fullName) || dob == null || !ValidationUtil.isValidMobile(mobile)
                || !ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(address)
                || ValidationUtil.isBlank(city) || ValidationUtil.isBlank(state)
                || !ValidationUtil.isValidPinCode(pin)) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields accurately:\n- Valid Date of Birth (YYYY-MM-DD)\n- 10-digit Mobile\n- Valid Email\n- 5/6-digit PIN Code",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Password and Confirm Password do not match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setDob(dob);
        user.setGender(gender);
        user.setMobile(mobile);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hashPassword(pass));
        user.setAddress(address);
        user.setCity(city);
        user.setState(state);
        user.setPinCode(pin);

        try {
            if ("Donor".equals(accountType)) {
                LocalDate lastDon = null;
                if (!ValidationUtil.isBlank(donorLastDonationField.getText())) {
                    lastDon = ValidationUtil.parseFlexibleDate(donorLastDonationField.getText());
                    if (lastDon == null) {
                        JOptionPane.showMessageDialog(this, "Invalid Last Donation Date. Use YYYY-MM-DD.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                DonorProfile dp = new DonorProfile();
                dp.setBloodGroup((String) donorBloodGroupCombo.getSelectedItem());
                dp.setLastDonationDate(lastDon);
                dp.setAvailabilityStatus((String) donorAvailabilityCombo.getSelectedItem());
                dp.setTotalDonations(lastDon != null ? 1 : 0);
                authService.registerDonor(user, dp);
            } else if ("Blood Seeker".equals(accountType)) {
                String hospital = seekerHospitalField.getText().trim();
                String patient = seekerPatientField.getText().trim();
                LocalDate reqDate = ValidationUtil.parseFlexibleDate(seekerRequiredDateField.getText());
                if (ValidationUtil.isBlank(hospital) || ValidationUtil.isBlank(patient) || reqDate == null) {
                    JOptionPane.showMessageDialog(this, "Please fill Hospital Name, Patient Name, and valid Required Date.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                SeekerProfile sp = new SeekerProfile();
                sp.setBloodGroupRequired((String) seekerBloodGroupCombo.getSelectedItem());
                sp.setHospitalName(hospital);
                sp.setPatientName(patient);
                sp.setUnitsRequired((Integer) seekerUnitsSpinner.getValue());
                sp.setRequiredDate(reqDate);
                authService.registerSeeker(user, sp);
            } else {
                String dept = adminDeptField.getText().trim();
                String desig = adminDesigField.getText().trim();
                if (ValidationUtil.isBlank(dept) || ValidationUtil.isBlank(desig)) {
                    JOptionPane.showMessageDialog(this, "Please fill Department and Designation.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                AdminProfile ap = new AdminProfile();
                ap.setDepartment(dept);
                ap.setDesignation(desig);
                ap.setJoinedDate(LocalDate.now());
                authService.registerAdmin(user, ap);
            }

            JOptionPane.showMessageDialog(this, "Registration Successful! You can now sign in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            new LoginFrame(email, accountType).setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error:\n" + ex.getMessage(), "MySQL Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
