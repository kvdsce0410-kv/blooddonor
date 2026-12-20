package com.blooddonor.ui.seeker;

import com.blooddonor.dao.BloodRequestDAO;
import com.blooddonor.model.BloodRequest;
import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StyledTable;
import com.blooddonor.ui.shared.BloodRequestDialogs;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Displays all blood requests created by the logged-in Blood Seeker,
 * with View Details and Cancel Request actions.
 */
public class MyBloodRequestsPanel extends JPanel {

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DefaultTableModel tableModel;
    private final StyledTable table;
    private List<BloodRequest> currentList;

    public MyBloodRequestsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 22, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Blood Requests");
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.TEXT_DARK);

        RoundedButton newBtn = RoundedButton.primaryRed("+ New Request");
        newBtn.setPreferredSize(new Dimension(150, 38));
        newBtn.addActionListener(e -> BloodRequestDialogs.showNewRequestDialog(this, this::refreshData));

        top.add(title, BorderLayout.WEST);
        top.add(newBtn, BorderLayout.EAST);

        String[] cols = {"Request ID", "Patient Name", "Blood Group", "Hospital", "Units Required", "Request Date", "Request Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(StyledTable.badgeRenderer());

        RoundedPanel tableCard = new RoundedPanel(18, Color.WHITE);
        tableCard.setLayout(new BorderLayout(10, 10));
        tableCard.setContentPadding(14, 16, 14, 16);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionBar.setOpaque(false);

        RoundedButton viewBtn = RoundedButton.infoBlue("View Details");
        viewBtn.setPreferredSize(new Dimension(140, 38));
        viewBtn.addActionListener(e -> viewSelected());

        RoundedButton cancelBtn = RoundedButton.outlinePink("Cancel Request");
        cancelBtn.setPreferredSize(new Dimension(155, 38));
        cancelBtn.addActionListener(e -> cancelSelected());

        actionBar.add(viewBtn);
        actionBar.add(cancelBtn);
        tableCard.add(actionBar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        User u = SessionManager.getCurrentUser();
        if (u == null) {
            return;
        }
        try {
            currentList = requestDAO.getRequestsByUser(u.getUserId());
            for (BloodRequest r : currentList) {
                tableModel.addRow(new Object[]{
                    r.getRequestCode(),
                    r.getPatientName(),
                    r.getBloodGroup(),
                    r.getHospitalName() + ", " + r.getCity(),
                    r.getUnitsRequired(),
                    ValidationUtil.formatDisplayDate(r.getRequiredDate()),
                    r.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading your requests: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BloodRequest getSelectedRequest() {
        int row = table.getSelectedRow();
        if (row < 0 || currentList == null || row >= currentList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a blood request row first.");
            return null;
        }
        return currentList.get(row);
    }

    private void viewSelected() {
        BloodRequest r = getSelectedRequest();
        if (r == null) {
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Request ID: " + r.getRequestCode()
                + "\nPatient Name: " + r.getPatientName()
                + "\nBlood Group: " + r.getBloodGroup()
                + "\nHospital: " + r.getHospitalName() + ", " + r.getCity()
                + "\nUnits Required: " + r.getUnitsRequired()
                + "\nRequired Date: " + ValidationUtil.formatDisplayDate(r.getRequiredDate())
                + "\nUrgency: " + r.getUrgency()
                + "\nStatus: " + r.getStatus()
                + "\nNotes: " + (r.getNotes() == null || r.getNotes().isEmpty() ? "-" : r.getNotes()),
                "Blood Request Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelSelected() {
        BloodRequest r = getSelectedRequest();
        User u = SessionManager.getCurrentUser();
        if (r == null || u == null) {
            return;
        }
        if (!"Pending".equalsIgnoreCase(r.getStatus()) && !"In Progress".equalsIgnoreCase(r.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only Pending or In Progress requests can be cancelled.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel blood request " + r.getRequestCode() + " for " + r.getPatientName() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean cancelled = requestDAO.cancelRequest(r.getRequestId(), u.getUserId());
                if (cancelled) {
                    JOptionPane.showMessageDialog(this, "Request cancelled.");
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, "Request could not be cancelled.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
