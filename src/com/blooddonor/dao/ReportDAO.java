package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.ReportData;
import com.blooddonor.util.ValidationUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates live MySQL analytical reports for the Admin Reports module.
 */
public class ReportDAO {

    public ReportData generateReport(String reportType) throws SQLException {
        return switch (reportType) {
            case "Donor Report" -> buildDonorReport();
            case "Seeker Report" -> buildSeekerReport();
            case "Blood Request Report" -> buildBloodRequestReport();
            case "Bloodstock Report" -> buildBloodStockReport();
            case "Donation Camp Report" -> buildCampReport();
            default -> buildDonorReport();
        };
    }

    private ReportData buildDonorReport() throws SQLException {
        ReportData data = new ReportData();
        data.setReportTitle("Donor Report");
        data.setColumns(Arrays.asList("Donor ID", "Name", "Blood Group", "City", "Availability", "Donations", "Status"));

        Map<String, Integer> series = initBloodGroupSeries();
        String chartSql = "SELECT blood_group, COUNT(*) AS cnt FROM donor_details GROUP BY blood_group";
        String rowsSql = "SELECT d.donor_code, u.full_name, d.blood_group, u.city, d.availability_status, d.total_donations, u.status "
                + "FROM donor_details d JOIN users u ON d.user_id = u.user_id ORDER BY d.donor_id DESC";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(chartSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    series.put(rs.getString("blood_group"), rs.getInt("cnt"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(rowsSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.getRows().add(Arrays.asList(
                            rs.getString("donor_code"),
                            rs.getString("full_name"),
                            rs.getString("blood_group"),
                            rs.getString("city"),
                            rs.getString("availability_status"),
                            String.valueOf(rs.getInt("total_donations")),
                            rs.getString("status")
                    ));
                }
            }
        }
        data.setChartSeries(series);
        data.setSummaryLine("Total Registered Donors: " + data.getRows().size());
        return data;
    }

    private ReportData buildSeekerReport() throws SQLException {
        ReportData data = new ReportData();
        data.setReportTitle("Seeker Report");
        data.setColumns(Arrays.asList("Seeker ID", "Name", "Blood Group Needed", "Hospital", "City", "Units", "Status"));

        Map<String, Integer> series = initBloodGroupSeries();
        String chartSql = "SELECT blood_group_required, COUNT(*) AS cnt FROM seeker_details GROUP BY blood_group_required";
        String rowsSql = "SELECT s.seeker_code, u.full_name, s.blood_group_required, s.hospital_name, u.city, s.units_required, u.status "
                + "FROM seeker_details s JOIN users u ON s.user_id = u.user_id ORDER BY s.seeker_id DESC";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(chartSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    series.put(rs.getString("blood_group_required"), rs.getInt("cnt"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(rowsSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.getRows().add(Arrays.asList(
                            rs.getString("seeker_code"),
                            rs.getString("full_name"),
                            rs.getString("blood_group_required"),
                            rs.getString("hospital_name"),
                            rs.getString("city"),
                            String.valueOf(rs.getInt("units_required")),
                            rs.getString("status")
                    ));
                }
            }
        }
        data.setChartSeries(series);
        data.setSummaryLine("Total Registered Seekers: " + data.getRows().size());
        return data;
    }

    private ReportData buildBloodRequestReport() throws SQLException {
        ReportData data = new ReportData();
        data.setReportTitle("Blood Request Report");
        data.setColumns(Arrays.asList("Request Code", "Patient", "Blood Group", "Hospital", "Units", "Urgency", "Status"));

        Map<String, Integer> series = new LinkedHashMap<>();
        series.put("Pending", 0);
        series.put("In Progress", 0);
        series.put("Completed", 0);
        series.put("Cancelled", 0);

        String chartSql = "SELECT status, COUNT(*) AS cnt FROM blood_requests GROUP BY status";
        String rowsSql = "SELECT request_code, patient_name, blood_group, hospital_name, units_required, urgency, status "
                + "FROM blood_requests ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(chartSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    series.put(rs.getString("status"), rs.getInt("cnt"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(rowsSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.getRows().add(Arrays.asList(
                            rs.getString("request_code"),
                            rs.getString("patient_name"),
                            rs.getString("blood_group"),
                            rs.getString("hospital_name"),
                            String.valueOf(rs.getInt("units_required")),
                            rs.getString("urgency"),
                            rs.getString("status")
                    ));
                }
            }
        }
        data.setChartSeries(series);
        data.setSummaryLine("Total Blood Requests: " + data.getRows().size());
        return data;
    }

    private ReportData buildBloodStockReport() throws SQLException {
        ReportData data = new ReportData();
        data.setReportTitle("Bloodstock Report");
        data.setColumns(Arrays.asList("Blood Group", "Units Available", "Last Updated"));

        Map<String, Integer> series = initBloodGroupSeries();
        int totalUnits = 0;
        String sql = "SELECT blood_group, units_available, last_updated FROM bloodstock "
                + "ORDER BY FIELD(blood_group, 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String bg = rs.getString("blood_group");
                int units = rs.getInt("units_available");
                series.put(bg, units);
                totalUnits += units;
                data.getRows().add(Arrays.asList(bg, String.valueOf(units), String.valueOf(rs.getTimestamp("last_updated"))));
            }
        }
        data.setChartSeries(series);
        data.setSummaryLine("Total Available Blood Units: " + totalUnits);
        return data;
    }

    private ReportData buildCampReport() throws SQLException {
        ReportData data = new ReportData();
        data.setReportTitle("Donation Camp Report");
        data.setColumns(Arrays.asList("Camp Name", "Date", "Time", "Location", "City", "Status", "Registrations"));

        Map<String, Integer> series = new LinkedHashMap<>();
        String sql = "SELECT c.camp_name, c.camp_date, c.camp_time, c.location, c.city, c.status, "
                + "(SELECT COUNT(*) FROM camp_registrations r WHERE r.camp_id = c.camp_id) AS reg_cnt "
                + "FROM donation_camps c ORDER BY c.camp_date DESC";

        int totalRegs = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("camp_name");
                int cnt = rs.getInt("reg_cnt");
                totalRegs += cnt;
                String shortLabel = name.length() > 12 ? name.substring(0, 11) + ".." : name;
                series.put(shortLabel, cnt);
                data.getRows().add(Arrays.asList(
                        name,
                        String.valueOf(rs.getDate("camp_date")),
                        rs.getString("camp_time"),
                        rs.getString("location"),
                        rs.getString("city"),
                        rs.getString("status"),
                        String.valueOf(cnt)
                ));
            }
        }
        data.setChartSeries(series);
        data.setSummaryLine("Total Camps: " + data.getRows().size() + " | Total Registrations: " + totalRegs);
        return data;
    }

    private Map<String, Integer> initBloodGroupSeries() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String bg : ValidationUtil.BLOOD_GROUPS) {
            map.put(bg, 0);
        }
        return map;
    }
}
