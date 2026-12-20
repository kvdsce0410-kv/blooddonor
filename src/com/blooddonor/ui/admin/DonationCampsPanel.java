package com.blooddonor.ui.admin;

import com.blooddonor.dao.AnnouncementDAO;
import com.blooddonor.dao.CampDAO;
import com.blooddonor.dao.NotificationDAO;
import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.Announcement;
import com.blooddonor.model.DonationCamp;
import com.blooddonor.model.NotificationItem;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Admin Donation Camps management screen matching Reference Image 3
 * (3D camp tent hero, + Create Camp, Edit Camp, Delete Camp, Register Participants).
 */
public class DonationCampsPanel extends JPanel {

    private final CampDAO campDAO = new CampDAO();
    private final UserDAO userDAO = new UserDAO();
    private final JPanel campsListPanel = new JPanel();

    public DonationCampsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 22, 22));

        // Top 3D Tent Hero + Create Camp Button
        RoundedPanel heroCard = new RoundedPanel(18, Color.WHITE) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                PinkWaveHeaderPanel.paintEcg(g2, getWidth() - 240, getHeight() / 2, 210, 18);
                g2.dispose();
            }
        };
        heroCard.setLayout(new BorderLayout(18, 0));
        heroCard.setContentPadding(14, 22, 14, 22);
        heroCard.setPreferredSize(new Dimension(760, 165));

        JLabel tentImg = new JLabel(new ImageIcon(AssetManager.getCampTent3D(145, 130)));
        JPanel heroCenter = new JPanel();
        heroCenter.setOpaque(false);
        heroCenter.setLayout(new BoxLayout(heroCenter, BoxLayout.Y_AXIS));

        JLabel hTitle = new JLabel("Manage Donation Camps");
        hTitle.setFont(AppTheme.FONT_TITLE);
        hTitle.setForeground(AppTheme.TEXT_DARK);
        hTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hSub = new JLabel("Create, edit, or delete upcoming blood donation camps and track participant registrations.");
        hSub.setFont(AppTheme.FONT_BODY);
        hSub.setForeground(AppTheme.TEXT_MUTED);
        hSub.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton createBtn = RoundedButton.primaryRed("+ Create Camp");
        createBtn.setPreferredSize(new Dimension(190, 40));
        createBtn.setMaximumSize(new Dimension(200, 40));
        createBtn.setAlignmentX(LEFT_ALIGNMENT);
        createBtn.addActionListener(e -> openCampFormDialog(null));

        heroCenter.add(Box.createVerticalGlue());
        heroCenter.add(hTitle);
        heroCenter.add(Box.createVerticalStrut(4));
        heroCenter.add(hSub);
        heroCenter.add(Box.createVerticalStrut(12));
        heroCenter.add(createBtn);
        heroCenter.add(Box.createVerticalGlue());

        heroCard.add(tentImg, BorderLayout.WEST);
        heroCard.add(heroCenter, BorderLayout.CENTER);

        // Camps List
        campsListPanel.setOpaque(false);
        campsListPanel.setLayout(new BoxLayout(campsListPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(campsListPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(heroCard, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        campsListPanel.removeAll();
        try {
            List<DonationCamp> camps = campDAO.getAllCamps();
            if (camps.isEmpty()) {
                RoundedPanel empty = new RoundedPanel(16, Color.WHITE);
                empty.setLayout(new BorderLayout());
                empty.setContentPadding(28, 22, 28, 22);
                JLabel msg = new JLabel("No donation camps created yet. Click '+ Create Camp' above.", SwingConstants.CENTER);
                msg.setFont(AppTheme.FONT_BODY);
                msg.setForeground(AppTheme.TEXT_MUTED);
                empty.add(msg, BorderLayout.CENTER);
                campsListPanel.add(empty);
            } else {
                for (DonationCamp c : camps) {
                    campsListPanel.add(buildCampCard(c));
                    campsListPanel.add(Box.createVerticalStrut(12));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading camps: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        campsListPanel.revalidate();
        campsListPanel.repaint();
    }

    private JPanel buildCampCard(DonationCamp c) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setLayout(new BorderLayout(18, 0));
        card.setContentPadding(14, 16, 14, 16);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 185));

        JLabel photo = new JLabel(new ImageIcon(AssetManager.getCampPhoto(c.getImagePath(), 190, 145)));
        card.add(photo, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel name = new JLabel(c.getCampName());
        name.setFont(AppTheme.FONT_SUBTITLE);
        name.setForeground(AppTheme.TEXT_DARK);
        titleRow.add(name);
        titleRow.add(StatusBadge.forStatus(c.getStatus()));

        JLabel meta = new JLabel(ValidationUtil.formatDisplayDate(c.getCampDate())
                + "  \u2022  " + c.getCampTime()
                + "  \u2022  " + c.getLocation() + ", " + c.getCity());
        meta.setFont(AppTheme.FONT_BODY);
        meta.setForeground(AppTheme.TEXT_MUTED);
        meta.setAlignmentX(LEFT_ALIGNMENT);

        JLabel regLbl = new JLabel("Registered Participants: " + c.getRegisteredCount());
        regLbl.setFont(AppTheme.FONT_SMALL_BOLD);
        regLbl.setForeground(AppTheme.SUCCESS_GREEN);
        regLbl.setAlignmentX(LEFT_ALIGNMENT);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton regPartBtn = RoundedButton.successGreen("Register Participants");
        regPartBtn.setPreferredSize(new Dimension(175, 34));
        regPartBtn.addActionListener(e -> openParticipantsDialog(c));

        RoundedButton editBtn = RoundedButton.infoBlue("Edit Camp");
        editBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.EDIT, 13, Color.WHITE));
        editBtn.setPreferredSize(new Dimension(120, 34));
        editBtn.addActionListener(e -> openCampFormDialog(c));

        RoundedButton delBtn = RoundedButton.primaryRed("Delete Camp");
        delBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.TRASH, 13, Color.WHITE));
        delBtn.setPreferredSize(new Dimension(130, 34));
        delBtn.addActionListener(e -> deleteCamp(c));

        btns.add(regPartBtn);
        btns.add(editBtn);
        btns.add(delBtn);

        info.add(titleRow);
        info.add(Box.createVerticalStrut(6));
        info.add(meta);
        info.add(Box.createVerticalStrut(6));
        info.add(regLbl);
        info.add(Box.createVerticalGlue());
        info.add(Box.createVerticalStrut(8));
        info.add(btns);

        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void openCampFormDialog(DonationCamp existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Donation Camp" : "Create Donation Camp",
                JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(490, 540);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JTextField nameF = InputStyler.createTextField("Camp Name");
        JTextField dateF = InputStyler.createTextField("YYYY-MM-DD");
        dateF.setText(LocalDate.now().plusDays(7).toString());
        JTextField timeF = InputStyler.createTextField("e.g. 9 AM - 2 PM");
        timeF.setText("9 AM - 2 PM");
        JTextField locF = InputStyler.createTextField("Venue / Hall");
        JTextField cityF = InputStyler.createTextField("City");
        JTextField imgF = InputStyler.createTextField("Default camp illustration (optional file path)");
        JComboBox<String> statusC = InputStyler.createComboBox(new String[]{"Registration Open", "Closed", "Completed"});
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(AppTheme.FONT_BODY);
        descArea.setBorder(InputStyler.roundedFieldBorder());

        if (isEdit) {
            nameF.setText(existing.getCampName());
            dateF.setText(existing.getCampDate().toString());
            timeF.setText(existing.getCampTime());
            locF.setText(existing.getLocation());
            cityF.setText(existing.getCity());
            imgF.setText(existing.getImagePath() == null ? "" : existing.getImagePath());
            statusC.setSelectedItem(existing.getStatus());
            descArea.setText(existing.getDescription() == null ? "" : existing.getDescription());
        }

        JPanel imgPickerRow = new JPanel(new BorderLayout(6, 0));
        imgPickerRow.setOpaque(false);
        imgPickerRow.add(imgF, BorderLayout.CENTER);
        RoundedButton browseBtn = RoundedButton.outlineGray("Browse");
        browseBtn.setPreferredSize(new Dimension(86, 36));
        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Images", "png", "jpg", "jpeg"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                imgF.setText(f.getAbsolutePath());
            }
        });
        imgPickerRow.add(browseBtn, BorderLayout.EAST);

        int r = 0;
        addRow(p, g, r++, "Camp Name *", nameF);
        addRow(p, g, r++, "Date * (YYYY-MM-DD)", dateF);
        addRow(p, g, r++, "Time *", timeF);
        addRow(p, g, r++, "Location *", locF);
        addRow(p, g, r++, "City *", cityF);
        addRow(p, g, r++, "Camp Image", imgPickerRow);
        addRow(p, g, r++, "Status *", statusC);
        addRow(p, g, r++, "Description", new JScrollPane(descArea));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        RoundedButton cancel = RoundedButton.outlineGray("Cancel");
        cancel.addActionListener(e -> dlg.dispose());
        RoundedButton save = RoundedButton.primaryRed(isEdit ? "Update Camp" : "Create Camp");
        save.addActionListener(e -> {
            LocalDate cDate = ValidationUtil.parseFlexibleDate(dateF.getText());
            if (ValidationUtil.isBlank(nameF.getText()) || cDate == null
                    || ValidationUtil.isBlank(timeF.getText()) || ValidationUtil.isBlank(locF.getText())
                    || ValidationUtil.isBlank(cityF.getText())) {
                JOptionPane.showMessageDialog(dlg, "Please fill all required camp fields with a valid date.");
                return;
            }
            DonationCamp camp = isEdit ? existing : new DonationCamp();
            camp.setCampName(nameF.getText().trim());
            camp.setCampDate(cDate);
            camp.setCampTime(timeF.getText().trim());
            camp.setLocation(locF.getText().trim());
            camp.setCity(cityF.getText().trim());
            camp.setImagePath(imgF.getText().trim());
            camp.setStatus((String) statusC.getSelectedItem());
            camp.setDescription(descArea.getText().trim());
            if (SessionManager.getCurrentUser() != null) {
                camp.setCreatedBy(SessionManager.getCurrentUser().getUserId());
            }

            try {
                if (isEdit) {
                    campDAO.updateCamp(camp);
                } else {
                    int campId = campDAO.createCamp(camp);
                    NotificationItem n = new NotificationItem();
                    n.setTitle("Donation Camp Alert");
                    n.setMessage(camp.getCampName() + " scheduled on " + ValidationUtil.formatDisplayDate(camp.getCampDate())
                            + " at " + camp.getLocation() + ", " + camp.getCity());
                    n.setCategory("Donation Camp Alert");
                    new NotificationDAO().createNotification(n);

                    Announcement a = new Announcement();
                    a.setTitle("Blood Donation Camp");
                    a.setCategory("Camp");
                    a.setLocation(camp.getLocation() + ", " + camp.getCity());
                    a.setDetails(camp.getCampName() + "\n" + ValidationUtil.formatDisplayDate(camp.getCampDate())
                            + " \u2022 " + camp.getCampTime());
                    a.setPostedDate(LocalDate.now());
                    a.setCampId(campId);
                    new AnnouncementDAO().createAnnouncement(a);
                }
                dlg.dispose();
                refreshData();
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

        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void openParticipantsDialog(DonationCamp c) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Participants \u2014 " + c.getCampName(), JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(470, 400);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JTextArea listArea = new JTextArea();
        listArea.setEditable(false);
        listArea.setFont(AppTheme.FONT_BODY);
        Runnable loadList = () -> {
            try {
                List<String> parts = campDAO.getRegisteredParticipants(c.getCampId());
                listArea.setText(parts.isEmpty() ? "No participants registered yet." : String.join("\n", parts));
            } catch (SQLException ex) {
                listArea.setText("Error: " + ex.getMessage());
            }
        };
        loadList.run();

        JPanel addRow = new JPanel(new BorderLayout(8, 0));
        addRow.setOpaque(false);
        JTextField emailField = InputStyler.createTextField("Enter registered user's email to enroll");
        RoundedButton addBtn = RoundedButton.primaryRed("Enroll User");
        addBtn.addActionListener(e -> {
            try {
                User u = userDAO.findByEmail(emailField.getText().trim());
                if (u == null) {
                    JOptionPane.showMessageDialog(dlg, "No user found with that email.");
                    return;
                }
                boolean ok = campDAO.registerUserForCamp(c.getCampId(), u.getUserId());
                JOptionPane.showMessageDialog(dlg, ok ? "Participant enrolled!" : "User is already registered.");
                emailField.setText("");
                loadList.run();
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        addRow.add(emailField, BorderLayout.CENTER);
        addRow.add(addBtn, BorderLayout.EAST);

        root.add(new JLabel("Registered Participants (" + c.getRegisteredCount() + ")"), BorderLayout.NORTH);
        root.add(new JScrollPane(listArea), BorderLayout.CENTER);
        root.add(addRow, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void deleteCamp(DonationCamp c) {
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete camp '" + c.getCampName() + "'?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                campDAO.deleteCamp(c.getCampId());
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addRow(JPanel p, GridBagConstraints base, int row, String label, Component comp) {
        GridBagConstraints l = (GridBagConstraints) base.clone();
        l.gridx = 0;
        l.gridy = row;
        l.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL_BOLD);
        p.add(lbl, l);

        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 0.65;
        p.add(comp, c);
    }
}
