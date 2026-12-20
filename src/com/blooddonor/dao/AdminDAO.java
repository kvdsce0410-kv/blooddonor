package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.AdminProfile;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * JDBC DAO for `admin_details` joined with `users`.
 */
public class AdminDAO {

    public void insertAdminDetails(Connection conn, AdminProfile ap) throws SQLException {
        String code = ap.getAdminCode();
        if (code == null || code.isEmpty()) {
            code = String.format("ADM%03d", ap.getUserId());
        }
        String sql = "INSERT INTO admin_details (user_id, admin_code, department, designation, joined_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ap.getUserId());
            ps.setString(2, code);
            ps.setString(3, ap.getDepartment() == null ? "Blood Bank Operations" : ap.getDepartment());
            ps.setString(4, ap.getDesignation() == null ? "Administrator" : ap.getDesignation());
            ps.setDate(5, Date.valueOf(ap.getJoinedDate() == null ? LocalDate.now() : ap.getJoinedDate()));
            ps.executeUpdate();
        }
    }

    public AdminProfile findByUserId(int userId) throws SQLException {
        String sql = "SELECT a.*, u.* FROM admin_details a JOIN users u ON a.user_id = u.user_id WHERE a.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                AdminProfile ap = new AdminProfile();
                ap.setAdminId(rs.getInt("admin_id"));
                ap.setUserId(rs.getInt("user_id"));
                ap.setAdminCode(rs.getString("admin_code"));
                ap.setDepartment(rs.getString("department"));
                ap.setDesignation(rs.getString("designation"));
                Date joined = rs.getDate("joined_date");
                if (joined != null) {
                    ap.setJoinedDate(joined.toLocalDate());
                }
                ap.setUser(UserDAO.mapRow(rs));
                return ap;
            }
        }
    }

    public void updateAdminDetails(int userId, String department, String designation) throws SQLException {
        String sql = "UPDATE admin_details SET department = ?, designation = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setString(2, designation);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }
}
