package com.blooddonor.ui.admin;

import com.blooddonor.dao.DonorDAO;
import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.DonorProfile;
import com.blooddonor.model.User;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StyledTable;
import com.blooddonor.ui.components.VectorIcons;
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
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Admin Manage Donors screen matching Reference Image 3 (search bar, table with
 * Donor ID, Name, Blood Group, Mobile, City, Status, View Details, Activate/Deactivate, Delete, Pagination).
 */
public class ManageDonorsPanel extends JPanel {

    private static final int PAGE_SIZE = 8;

    private final DonorDAO donorDAO = new DonorDAO();
    private final UserDAO userDAO = new UserDAO();

    private final JTextField searchField = InputStyler.createTextField("Search donors...");
    private final DefaultTableModel model;
    private final StyledTable table;
    private final JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));

    private List<DonorProfile> pageItems;
    private int currentPage = 1;
    private int totalPages = 1;

    public ManageDonorsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 22, 22));

        // Search Row
        RoundedPanel searchBar = new RoundedPanel(16, Color.WHITE);
        searchBar.setLayout(new BorderLayout(10, 0));
        searchBar.setContentPadding(8, 12, 8, 12);

        RoundedButton searchBtn = RoundedButton.primaryRed("");
        searchBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.SEARCH, 16, Color.WHITE));
        searchBtn.setPreferredSize(new Dimension(46, 38));
        searchBtn.addActionListener(e -> {
            currentPage = 1;
            refreshData();
        });
        searchField.addActionListener(e -> {
            currentPage = 1;
            refreshData();
        });

        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchBtn, BorderLayout.EAST);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(18, Color.WHITE);
        tableCard.setLayout(new BorderLayout(10, 12));
        tableCard.setContentPadding(14, 16, 14, 16);

        String[] cols = {"Donor ID", "Donor Name", "Blood Group", "Mobile Number", "City", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(model);
        table.getColumnModel().getColumn(5).setCellRenderer(StyledTable.badgeRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        // Actions + Pagination footer
        JPanel footer = new JPanel(new BorderLayout(10, 8));
        footer.setOpaque(false);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionBtns.setOpaque(false);

        RoundedButton viewBtn = RoundedButton.infoBlue("View Details");
        viewBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.EYE, 14, Color.WHITE));
        viewBtn.setPreferredSize(new Dimension(135, 36));
        viewBtn.addActionListener(e -> viewSelected());

        RoundedButton toggleBtn = RoundedButton.successGreen("Activate / Deactivate");
        toggleBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.TOGGLE, 14, Color.WHITE));
        toggleBtn.setPreferredSize(new Dimension(185, 36));
        toggleBtn.addActionListener(e -> toggleSelectedStatus());

        RoundedButton deleteBtn = RoundedButton.primaryRed("Delete Donor");
        deleteBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.TRASH, 14, Color.WHITE));
        deleteBtn.setPreferredSize(new Dimension(145, 36));
        deleteBtn.addActionListener(e -> deleteSelected());

        actionBtns.add(viewBtn);
        actionBtns.add(toggleBtn);
        actionBtns.add(deleteBtn);

        paginationPanel.setOpaque(false);

        footer.add(actionBtns, BorderLayout.WEST);
        footer.add(paginationPanel, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        add(searchBar, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        model.setRowCount(0);
        try {
            String q = searchField.getText();
            int total = donorDAO.countFilteredDonors(q);
            totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }
            pageItems = donorDAO.listDonorsPaged(q, currentPage, PAGE_SIZE);
            for (DonorProfile dp : pageItems) {
                User u = dp.getUser();
                model.addRow(new Object[]{
                    dp.getDonorCode(),
                    u.getFullName(),
                    dp.getBloodGroup(),
                    u.getMobile(),
                    u.getCity(),
                    u.getStatus()
                });
            }
            rebuildPagination();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading donors: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rebuildPagination() {
        paginationPanel.removeAll();
        RoundedButton prev = RoundedButton.outlineGray("<");
        prev.setPreferredSize(new Dimension(40, 32));
        prev.setEnabled(currentPage > 1);
        prev.addActionListener(e -> {
            currentPage--;
            refreshData();
        });
        paginationPanel.add(prev);

        for (int i = 1; i <= totalPages; i++) {
            int p = i;
            RoundedButton pg = (p == currentPage)
                    ? RoundedButton.primaryRed(String.valueOf(p))
                    : RoundedButton.outlineGray(String.valueOf(p));
            pg.setPreferredSize(new Dimension(40, 32));
            pg.addActionListener(e -> {
                currentPage = p;
                refreshData();
            });
            paginationPanel.add(pg);
        }

        RoundedButton next = RoundedButton.outlineGray(">");
        next.setPreferredSize(new Dimension(40, 32));
        next.setEnabled(currentPage < totalPages);
        next.addActionListener(e -> {
            currentPage++;
            refreshData();
        });
        paginationPanel.add(next);

        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    private DonorProfile getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || pageItems == null || row >= pageItems.size()) {
            JOptionPane.showMessageDialog(this, "Please select a donor row first.");
            return null;
        }
        return pageItems.get(row);
    }

    private void viewSelected() {
        DonorProfile dp = getSelected();
        if (dp == null) {
            return;
        }
        User u = dp.getUser();
        JOptionPane.showMessageDialog(this,
                "Donor ID: " + dp.getDonorCode()
                + "\nName: " + u.getFullName()
                + "\nBlood Group: " + dp.getBloodGroup()
                + "\nAvailability: " + dp.getAvailabilityStatus()
                + "\nTotal Donations: " + dp.getTotalDonations()
                + "\nLast Donation: " + ValidationUtil.formatDisplayDate(dp.getLastDonationDate())
                + "\nEmail: " + u.getEmail()
                + "\nMobile: " + u.getMobile()
                + "\nAddress: " + u.getAddress() + ", " + u.getCity() + ", " + u.getState() + " - " + u.getPinCode()
                + "\nAccount Status: " + u.getStatus(),
                "Donor Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleSelectedStatus() {
        DonorProfile dp = getSelected();
        if (dp == null) {
            return;
        }
        User u = dp.getUser();
        String nextStatus = "Active".equalsIgnoreCase(u.getStatus()) ? "Inactive" : "Active";
        try {
            userDAO.updateStatus(u.getUserId(), nextStatus);
            refreshData();
            JOptionPane.showMessageDialog(this, u.getFullName() + " is now " + nextStatus + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        DonorProfile dp = getSelected();
        if (dp == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Permanently delete donor " + dp.getUser().getFullName() + " (" + dp.getDonorCode() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                userDAO.deleteUser(dp.getUserId());
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
