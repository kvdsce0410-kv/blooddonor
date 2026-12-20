package com.blooddonor.ui.admin;

import com.blooddonor.dao.SeekerDAO;
import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.SeekerProfile;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Admin Manage Seekers screen matching Reference Image 3.
 */
public class ManageSeekersPanel extends JPanel {

    private static final int PAGE_SIZE = 8;

    private final SeekerDAO seekerDAO = new SeekerDAO();
    private final UserDAO userDAO = new UserDAO();

    private final JTextField searchField = InputStyler.createTextField("Search seekers...");
    private final DefaultTableModel model;
    private final StyledTable table;
    private final JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));

    private List<SeekerProfile> pageItems;
    private int currentPage = 1;
    private int totalPages = 1;

    public ManageSeekersPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 22, 22));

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

        RoundedPanel tableCard = new RoundedPanel(18, Color.WHITE);
        tableCard.setLayout(new BorderLayout(10, 12));
        tableCard.setContentPadding(14, 16, 14, 16);

        String[] cols = {"Seeker ID", "Seeker Name", "Blood Group", "Mobile Number", "City", "Status"};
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

        RoundedButton deleteBtn = RoundedButton.primaryRed("Delete Seeker");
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
            int total = seekerDAO.countFilteredSeekers(q);
            totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }
            pageItems = seekerDAO.listSeekersPaged(q, currentPage, PAGE_SIZE);
            for (SeekerProfile sp : pageItems) {
                User u = sp.getUser();
                model.addRow(new Object[]{
                    sp.getSeekerCode(),
                    u.getFullName(),
                    sp.getBloodGroupRequired(),
                    u.getMobile(),
                    u.getCity(),
                    u.getStatus()
                });
            }
            rebuildPagination();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading seekers: " + ex.getMessage(),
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

    private SeekerProfile getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || pageItems == null || row >= pageItems.size()) {
            JOptionPane.showMessageDialog(this, "Please select a seeker row first.");
            return null;
        }
        return pageItems.get(row);
    }

    private void viewSelected() {
        SeekerProfile sp = getSelected();
        if (sp == null) {
            return;
        }
        User u = sp.getUser();
        JOptionPane.showMessageDialog(this,
                "Seeker ID: " + sp.getSeekerCode()
                + "\nName: " + u.getFullName()
                + "\nBlood Group Required: " + sp.getBloodGroupRequired()
                + "\nPatient Name: " + sp.getPatientName()
                + "\nHospital: " + sp.getHospitalName()
                + "\nUnits Required: " + sp.getUnitsRequired()
                + "\nRequired Date: " + ValidationUtil.formatDisplayDate(sp.getRequiredDate())
                + "\nEmail: " + u.getEmail()
                + "\nMobile: " + u.getMobile()
                + "\nAddress: " + u.getAddress() + ", " + u.getCity() + ", " + u.getState() + " - " + u.getPinCode()
                + "\nAccount Status: " + u.getStatus(),
                "Seeker Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleSelectedStatus() {
        SeekerProfile sp = getSelected();
        if (sp == null) {
            return;
        }
        User u = sp.getUser();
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
        SeekerProfile sp = getSelected();
        if (sp == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Permanently delete seeker " + sp.getUser().getFullName() + " (" + sp.getSeekerCode() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                userDAO.deleteUser(sp.getUserId());
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
