package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.DonationCamp;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for `donation_camps` and `camp_registrations`.
 */
public class CampDAO {

    public int createCamp(DonationCamp camp) throws SQLException {
        String sql = "INSERT INTO donation_camps (camp_name, camp_date, camp_time, location, city, description, image_path, status, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, camp.getCampName().trim());
            ps.setDate(2, Date.valueOf(camp.getCampDate()));
            ps.setString(3, camp.getCampTime().trim());
            ps.setString(4, camp.getLocation().trim());
            ps.setString(5, camp.getCity().trim());
            ps.setString(6, camp.getDescription());
            ps.setString(7, camp.getImagePath());
            ps.setString(8, camp.getStatus() == null ? "Registration Open" : camp.getStatus());
            if (camp.getCreatedBy() > 0) {
                ps.setInt(9, camp.getCreatedBy());
            } else {
                ps.setNull(9, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    camp.setCampId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void updateCamp(DonationCamp camp) throws SQLException {
        String sql = "UPDATE donation_camps SET camp_name = ?, camp_date = ?, camp_time = ?, location = ?, city = ?, "
                + "description = ?, image_path = ?, status = ? WHERE camp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, camp.getCampName().trim());
            ps.setDate(2, Date.valueOf(camp.getCampDate()));
            ps.setString(3, camp.getCampTime().trim());
            ps.setString(4, camp.getLocation().trim());
            ps.setString(5, camp.getCity().trim());
            ps.setString(6, camp.getDescription());
            ps.setString(7, camp.getImagePath());
            ps.setString(8, camp.getStatus());
            ps.setInt(9, camp.getCampId());
            ps.executeUpdate();
        }
    }

    public void deleteCamp(int campId) throws SQLException {
        String sql = "DELETE FROM donation_camps WHERE camp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, campId);
            ps.executeUpdate();
        }
    }

    public List<DonationCamp> getUpcomingCamps(int limit) throws SQLException {
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM camp_registrations r WHERE r.camp_id = c.camp_id) AS reg_count "
                + "FROM donation_camps c WHERE c.camp_date >= CURDATE() AND c.status <> 'Completed' "
                + "ORDER BY c.camp_date ASC" + (limit > 0 ? " LIMIT ?" : "");
        List<DonationCamp> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (limit > 0) {
                ps.setInt(1, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<DonationCamp> getAllCamps() throws SQLException {
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM camp_registrations r WHERE r.camp_id = c.camp_id) AS reg_count "
                + "FROM donation_camps c ORDER BY c.camp_date DESC";
        List<DonationCamp> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int countUpcomingCamps() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donation_camps WHERE camp_date >= CURDATE() AND status <> 'Completed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean registerUserForCamp(int campId, int userId) throws SQLException {
        if (isUserRegistered(campId, userId)) {
            return false;
        }
        String sql = "INSERT INTO camp_registrations (camp_id, user_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, campId);
            ps.setInt(2, userId);
            ps.executeUpdate();
            return true;
        }
    }

    public boolean isUserRegistered(int campId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM camp_registrations WHERE camp_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, campId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<String> getRegisteredParticipants(int campId) throws SQLException {
        String sql = "SELECT u.full_name, u.role, u.mobile, u.city, r.registered_at "
                + "FROM camp_registrations r JOIN users u ON r.user_id = u.user_id "
                + "WHERE r.camp_id = ? ORDER BY r.registered_at DESC";
        List<String> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, campId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("full_name") + " (" + rs.getString("role") + ") - "
                            + rs.getString("mobile") + ", " + rs.getString("city"));
                }
            }
        }
        return list;
    }

    private DonationCamp mapRow(ResultSet rs) throws SQLException {
        DonationCamp c = new DonationCamp();
        c.setCampId(rs.getInt("camp_id"));
        c.setCampName(rs.getString("camp_name"));
        Date d = rs.getDate("camp_date");
        if (d != null) {
            c.setCampDate(d.toLocalDate());
        }
        c.setCampTime(rs.getString("camp_time"));
        c.setLocation(rs.getString("location"));
        c.setCity(rs.getString("city"));
        c.setDescription(rs.getString("description"));
        c.setImagePath(rs.getString("image_path"));
        c.setStatus(rs.getString("status"));
        c.setCreatedBy(rs.getInt("created_by"));
        c.setRegisteredCount(rs.getInt("reg_count"));
        return c;
    }
}
