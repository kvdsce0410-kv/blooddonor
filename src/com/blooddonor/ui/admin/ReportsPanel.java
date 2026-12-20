package com.blooddonor.ui.admin;

import com.blooddonor.dao.ReportDAO;
import com.blooddonor.model.ReportData;
import com.blooddonor.ui.components.BarChartPanel;
import com.blooddonor.ui.components.InputStyler;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.StyledTable;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.ReportExporter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Admin Report screen matching Reference Image 3 (Select Report dropdown,
 * Donor/Seeker/Blood Request/Bloodstock/Donation Camp reports, BarChartPanel, Download Report).
 */
public class ReportsPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();
    private final JComboBox<String> reportCombo = InputStyler.createComboBox(new String[]{
        "Donor Report",
        "Seeker Report",
        "Blood Request Report",
        "Bloodstock Report",
        "Donation Camp Report"
    });
    private final BarChartPanel chartPanel = new BarChartPanel();
    private final JLabel summaryLabel = new JLabel("Select a report to view statistics.");
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final StyledTable previewTable = new StyledTable(tableModel);
    private ReportData currentReport;

    public ReportsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(4, 22, 22, 22));

        // Selector Row
        RoundedPanel topCard = new RoundedPanel(16, Color.WHITE);
        topCard.setLayout(new BorderLayout(12, 0));
        topCard.setContentPadding(12, 18, 12, 18);

        JPanel leftSel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftSel.setOpaque(false);
        JLabel lbl = new JLabel("Select Report:");
        lbl.setFont(AppTheme.FONT_BODY_BOLD);
        lbl.setForeground(AppTheme.TEXT_DARK);
        reportCombo.setPreferredSize(new Dimension(250, 38));
        reportCombo.addActionListener(e -> refreshData());
        leftSel.add(lbl);
        leftSel.add(reportCombo);

        RoundedButton downloadBtn = RoundedButton.primaryRed("Download Report");
        downloadBtn.setPreferredSize(new Dimension(180, 38));
        downloadBtn.addActionListener(e -> exportCurrentReport());

        topCard.add(leftSel, BorderLayout.WEST);
        topCard.add(downloadBtn, BorderLayout.EAST);

        // Chart + Summary Card
        RoundedPanel chartCard = new RoundedPanel(18, Color.WHITE);
        chartCard.setLayout(new BorderLayout(8, 8));
        chartCard.setContentPadding(16, 18, 16, 18);
        chartCard.setPreferredSize(new Dimension(740, 290));

        summaryLabel.setFont(AppTheme.FONT_BODY_BOLD);
        summaryLabel.setForeground(AppTheme.DARK_RED);
        chartCard.add(summaryLabel, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        // Data Table Card
        RoundedPanel tableCard = new RoundedPanel(18, Color.WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setContentPadding(12, 16, 12, 16);
        JScrollPane tableScroll = new JScrollPane(previewTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel centerBody = new JPanel();
        centerBody.setOpaque(false);
        centerBody.setLayout(new BoxLayout(centerBody, BoxLayout.Y_AXIS));
        centerBody.add(chartCard);
        centerBody.add(Box.createVerticalStrut(14));
        centerBody.add(tableCard);

        add(topCard, BorderLayout.NORTH);
        add(centerBody, BorderLayout.CENTER);
    }

    public void refreshData() {
        String selected = (String) reportCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            currentReport = reportDAO.generateReport(selected);
            summaryLabel.setText(currentReport.getReportTitle() + " \u2014 " + currentReport.getSummaryLine());
            chartPanel.setSeries(currentReport.getChartSeries());

            tableModel.setColumnIdentifiers(currentReport.getColumns().toArray());
            tableModel.setRowCount(0);
            for (List<String> row : currentReport.getRows()) {
                tableModel.addRow(row.toArray());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCurrentReport() {
        if (currentReport == null) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(currentReport.getReportTitle().toLowerCase().replace(' ', '_') + ".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV File (*.csv)", "csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File out = fc.getSelectedFile();
            if (!out.getName().toLowerCase().endsWith(".csv")) {
                out = new File(out.getAbsolutePath() + ".csv");
            }
            try {
                ReportExporter.exportToCsv(currentReport, out);
                JOptionPane.showMessageDialog(this, "Report downloaded successfully:\n" + out.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to export report: " + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
