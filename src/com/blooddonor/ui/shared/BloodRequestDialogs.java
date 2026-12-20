package com.blooddonor.ui.shared;

import com.blooddonor.dao.AnnouncementDAO;
import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.dao.NotificationDAO;
import com.blooddonor.model.Announcement;
import com.blooddonor.model.BloodRequest;
import com.blooddonor.model.NotificationItem;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Reusable dialog to submit a new blood request to MySQL and broadcast urgent notifications.
 */
public final class BloodRequestDialogs {

    private BloodRequestDialogs() {
    }

    public static void showNewRequestDialog(Component parent, Runnable onCreated) {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            return;
        }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent), "New Blood Request",
                JDialog.ModalityType.APPLICATION_MODAL);
        Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int dialogW = Math.min(500, Math.max(360, screenBounds.width - 40));
        int dialogH = Math.min(680, Math.max(360, screenBounds.height - 60));
        dlg.setSize(dialogW, dialogH);
        dlg.setMinimumSize(new Dimension(Math.min(380, dialogW), Math.min(340, dialogH)));
        dlg.setResizable(true);
        dlg.setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        ScrollableFormPanel p = new ScrollableFormPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JTextField patientField = InputStyler.createTextField("Patient Name");
        JComboBox<String> bgCombo = InputStyler.createComboBox(ValidationUtil.BLOOD_GROUPS);
        JTextField hospitalField = InputStyler.createTextField("Hospital Name");
        JTextField cityField = InputStyler.createTextField("City");
        cityField.setText(current.getCity());
        JSpinner unitsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        unitsSpinner.setFont(AppTheme.FONT_BODY);
        unitsSpinner.setPreferredSize(new Dimension(220, 38));
        JTextField reqDateField = InputStyler.createTextField("YYYY-MM-DD");
        reqDateField.setText(LocalDate.now().plusDays(1).toString());
        JComboBox<String> urgencyCombo = InputStyler.createComboBox(new String[]{"Emergency", "Normal"});
        JTextField notesField = InputStyler.createTextField("Optional medical notes");

        int r = 0;
        p.add(label("Patient Name *"), at(g, 0, r++)); p.add(patientField, at(g, 0, r++));
        p.add(label("Blood Group *"), at(g, 0, r++)); p.add(bgCombo, at(g, 0, r++));
        p.add(label("Hospital Name *"), at(g, 0, r++)); p.add(hospitalField, at(g, 0, r++));
        p.add(label("City *"), at(g, 0, r++)); p.add(cityField, at(g, 0, r++));
        p.add(label("Units Required *"), at(g, 0, r++)); p.add(unitsSpinner, at(g, 0, r++));
        p.add(label("Required Date * (YYYY-MM-DD)"), at(g, 0, r++)); p.add(reqDateField, at(g, 0, r++));
        p.add(label("Urgency *"), at(g, 0, r++)); p.add(urgencyCombo, at(g, 0, r++));
        p.add(label("Notes"), at(g, 0, r++)); p.add(notesField, at(g, 0, r++));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        RoundedButton cancelBtn = RoundedButton.outlineGray("Cancel");
        cancelBtn.addActionListener(e -> dlg.dispose());
        RoundedButton saveBtn = RoundedButton.primaryRed("Submit Request");
        saveBtn.addActionListener(e -> {
            String patient = patientField.getText().trim();
            String hospital = hospitalField.getText().trim();
            String city = cityField.getText().trim();
            LocalDate reqDate = ValidationUtil.parseFlexibleDate(reqDateField.getText());
            if (ValidationUtil.isBlank(patient) || ValidationUtil.isBlank(hospital)
                    || ValidationUtil.isBlank(city) || reqDate == null) {
                JOptionPane.showMessageDialog(dlg, "Please fill all required fields with a valid date.");
                return;
            }
            BloodRequest req = new BloodRequest();
            req.setRequesterUserId(current.getUserId());
            req.setPatientName(patient);
            req.setBloodGroup((String) bgCombo.getSelectedItem());
            req.setHospitalName(hospital);
            req.setCity(city);
            req.setUnitsRequired((Integer) unitsSpinner.getValue());
            req.setRequiredDate(reqDate);
            req.setUrgency((String) urgencyCombo.getSelectedItem());
            req.setStatus("Pending");
            req.setNotes(notesField.getText().trim());

            try {
                new BloodRequestDAO().createRequest(req);
                if ("Emergency".equalsIgnoreCase(req.getUrgency())) {
                    Announcement ann = new Announcement();
                    ann.setTitle("Urgent Blood Required");
                    ann.setCategory("Emergency");
                    ann.setBloodGroup(req.getBloodGroup());
                    ann.setLocation(req.getHospitalName() + ", " + req.getCity());
                    ann.setDetails("Patient " + req.getPatientName() + " urgently requires "
                            + req.getUnitsRequired() + " unit(s) of " + req.getBloodGroup() + ".");
                    ann.setPostedDate(LocalDate.now());
                    new AnnouncementDAO().createAnnouncement(ann);

                    NotificationItem n = new NotificationItem();
                    n.setTitle("Urgent Blood Request");
                    n.setMessage(req.getBloodGroup() + " required (" + req.getUnitsRequired()
                            + " units) at " + req.getHospitalName() + ", " + req.getCity());
                    n.setCategory("Urgent Blood Request");
                    new NotificationDAO().createNotification(n);
                }
                JOptionPane.showMessageDialog(dlg, "Blood request submitted (" + req.getRequestCode() + ").");
                dlg.dispose();
                if (onCreated != null) {
                    onCreated.run();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);

        JScrollPane scrollPane = new JScrollPane(
                p,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_LIGHT),
                new EmptyBorder(12, 22, 14, 22)));
        footerPanel.add(btnRow, BorderLayout.EAST);

        root.add(scrollPane, BorderLayout.CENTER);
        root.add(footerPanel, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(saveBtn);
        dlg.setVisible(true);
    }

    /**
     * Tracks scroll viewport width so form fields expand cleanly without horizontal overflow.
     */
    private static final class ScrollableFormPanel extends JPanel implements Scrollable {

        ScrollableFormPanel() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(48, visibleRect.height - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(AppTheme.FONT_SMALL_BOLD);
        l.setForeground(AppTheme.TEXT_DARK);
        return l;
    }

    private static GridBagConstraints at(GridBagConstraints base, int x, int y) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = x;
        c.gridy = y;
        return c;
    }
}
