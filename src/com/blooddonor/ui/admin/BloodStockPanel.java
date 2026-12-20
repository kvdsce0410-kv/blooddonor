package com.blooddonor.ui.admin;

import com.blooddonor.dao.BloodStockDAO;
import com.blooddonor.model.BloodStock;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Admin Bloodstock panel matching Reference Image 3 (3D blood bag + Total Units,
 * A+ through O- availability list, Add / Update / Remove Blood Units).
 */
public class BloodStockPanel extends JPanel {

    private final BloodStockDAO stockDAO = new BloodStockDAO();

    private final JLabel totalUnitsValue = new JLabel("0", SwingConstants.CENTER);
    private final JPanel groupsListPanel = new JPanel();
    private final JComboBox<String> bgCombo = InputStyler.createComboBox(ValidationUtil.BLOOD_GROUPS);
    private final JSpinner unitsSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 10000, 1));

    public BloodStockPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(4, 22, 22, 22));

        // Left: Hero Blood Bag + Stock Controls
        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setPreferredSize(new Dimension(360, 500));

        RoundedPanel heroCard = new RoundedPanel(18, Color.WHITE);
        heroCard.setLayout(new BoxLayout(heroCard, BoxLayout.Y_AXIS));
        heroCard.setContentPadding(20, 20, 20, 20);
        heroCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JLabel bagImg = new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(140, 145)));
        bagImg.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel totalCap = new JLabel("Total Units", SwingConstants.CENTER);
        totalCap.setFont(AppTheme.FONT_BODY_BOLD);
        totalCap.setForeground(AppTheme.TEXT_MUTED);
        totalCap.setAlignmentX(Component.CENTER_ALIGNMENT);

        totalUnitsValue.setFont(new Font("Segoe UI", Font.BOLD, 34));
        totalUnitsValue.setForeground(AppTheme.TEXT_DARK);
        totalUnitsValue.setAlignmentX(Component.CENTER_ALIGNMENT);

        heroCard.add(bagImg);
        heroCard.add(Box.createVerticalStrut(10));
        heroCard.add(totalCap);
        heroCard.add(totalUnitsValue);

        // Manage Stock Controls Card
        RoundedPanel controlsCard = new RoundedPanel(18, Color.WHITE);
        controlsCard.setLayout(new BoxLayout(controlsCard, BoxLayout.Y_AXIS));
        controlsCard.setContentPadding(18, 20, 18, 20);

        JLabel ctrlTitle = new JLabel("Manage Blood Units");
        ctrlTitle.setFont(AppTheme.FONT_SUBTITLE);
        ctrlTitle.setForeground(AppTheme.TEXT_DARK);
        ctrlTitle.setAlignmentX(LEFT_ALIGNMENT);

        bgCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        bgCombo.setAlignmentX(LEFT_ALIGNMENT);

        unitsSpinner.setFont(AppTheme.FONT_BODY);
        unitsSpinner.setPreferredSize(new Dimension(200, 38));
        unitsSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        unitsSpinner.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton addBtn = RoundedButton.successGreen("Add Blood Units");
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        addBtn.setAlignmentX(LEFT_ALIGNMENT);
        addBtn.addActionListener(e -> modifyStock("ADD"));

        RoundedButton updateBtn = RoundedButton.infoBlue("Update Blood Units (Set Exact)");
        updateBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        updateBtn.setAlignmentX(LEFT_ALIGNMENT);
        updateBtn.addActionListener(e -> modifyStock("UPDATE"));

        RoundedButton removeBtn = RoundedButton.primaryRed("Remove Blood Units");
        removeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        removeBtn.setAlignmentX(LEFT_ALIGNMENT);
        removeBtn.addActionListener(e -> modifyStock("REMOVE"));

        controlsCard.add(ctrlTitle);
        controlsCard.add(Box.createVerticalStrut(10));
        controlsCard.add(label("Blood Group"));
        controlsCard.add(Box.createVerticalStrut(4));
        controlsCard.add(bgCombo);
        controlsCard.add(Box.createVerticalStrut(10));
        controlsCard.add(label("Units"));
        controlsCard.add(Box.createVerticalStrut(4));
        controlsCard.add(unitsSpinner);
        controlsCard.add(Box.createVerticalStrut(14));
        controlsCard.add(addBtn);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(updateBtn);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(removeBtn);

        leftCol.add(heroCard);
        leftCol.add(Box.createVerticalStrut(14));
        leftCol.add(controlsCard);
        leftCol.add(Box.createVerticalGlue());

        // Right: Blood Group Availability Card
        RoundedPanel rightCard = new RoundedPanel(18, Color.WHITE);
        rightCard.setLayout(new BorderLayout(10, 12));
        rightCard.setContentPadding(18, 22, 18, 22);

        JLabel availTitle = new JLabel("Blood Group Availability");
        availTitle.setFont(AppTheme.FONT_SUBTITLE);
        availTitle.setForeground(AppTheme.TEXT_DARK);
        rightCard.add(availTitle, BorderLayout.NORTH);

        groupsListPanel.setOpaque(false);
        groupsListPanel.setLayout(new GridLayout(8, 1, 0, 8));

        JScrollPane scroll = new JScrollPane(groupsListPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        rightCard.add(scroll, BorderLayout.CENTER);

        add(leftCol, BorderLayout.WEST);
        add(rightCard, BorderLayout.CENTER);
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(AppTheme.FONT_SMALL_BOLD);
        l.setForeground(AppTheme.TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    public void refreshData() {
        groupsListPanel.removeAll();
        try {
            int total = stockDAO.getTotalUnits();
            totalUnitsValue.setText(String.format("%,d", total));

            List<BloodStock> items = stockDAO.getAllStock();
            for (BloodStock s : items) {
                RoundedPanel row = new RoundedPanel(12, AppTheme.SOFT_PINK_CARD);
                row.setShowShadow(false);
                row.setLayout(new BorderLayout(12, 0));
                row.setContentPadding(10, 16, 10, 16);

                JLabel bg = new JLabel(s.getBloodGroup());
                bg.setFont(AppTheme.FONT_SUBTITLE);
                bg.setForeground(AppTheme.DARK_RED);

                JLabel count = new JLabel(s.getUnitsAvailable() + " Units", SwingConstants.RIGHT);
                count.setFont(AppTheme.FONT_SUBTITLE);
                count.setForeground(s.getUnitsAvailable() > 0 ? AppTheme.TEXT_DARK : AppTheme.PRIMARY_RED);

                row.add(bg, BorderLayout.WEST);
                row.add(count, BorderLayout.EAST);
                groupsListPanel.add(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading bloodstock: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        groupsListPanel.revalidate();
        groupsListPanel.repaint();
    }

    private void modifyStock(String mode) {
        String bg = (String) bgCombo.getSelectedItem();
        int units = (Integer) unitsSpinner.getValue();
        try {
            switch (mode) {
                case "ADD" -> stockDAO.addUnits(bg, units);
                case "UPDATE" -> stockDAO.updateUnits(bg, units);
                case "REMOVE" -> stockDAO.removeUnits(bg, units);
            }
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Bloodstock Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}
