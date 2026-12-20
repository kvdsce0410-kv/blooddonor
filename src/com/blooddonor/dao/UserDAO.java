package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.User;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

/**
 * JDBC DAO for `users` table operations.
 */
public class UserDAO {

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertUser(Connection conn, User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, dob, gender, mobile, "
                + "address, city, state, pin_code, profile_image, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName().trim());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            if (user.getDob() != null) {
                ps.setDate(5, Date.valueOf(user.getDob()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, user.getGender());
            ps.setString(7, user.getMobile().trim());
            ps.setString(8, user.getAddress());
            ps.setString(9, user.getCity().trim());
            ps.setString(10, user.getState().trim());
            ps.setString(11, user.getPinCode().trim());
            ps.setString(12, user.getProfileImage());
            ps.setString(13, user.getStatus() == null ? "Active" : user.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    user.setUserId(id);
                    return id;
                }
                throw new SQLException("Failed to obtain generated user_id.");
            }
        }
    }

    public void updateProfile(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, dob = ?, gender = ?, mobile = ?, "
                + "address = ?, city = ?, state = ?, pin_code = ?, profile_image = ? "
                + "WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName().trim());
            if (user.getDob() != null) {
                ps.setDate(2, Date.valueOf(user.getDob()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            ps.setString(3, user.getGender());
            ps.setString(4, user.getMobile().trim());
            ps.setString(5, user.getAddress());
            ps.setString(6, user.getCity().trim());
            ps.setString(7, user.getState().trim());
            ps.setString(8, user.getPinCode().trim());
            ps.setString(9, user.getProfileImage());
            ps.setInt(10, user.getUserId());
            ps.executeUpdate();
        }
    }

    public void updateProfileImage(int userId, String imagePath) throws SQLException {
        String sql = "UPDATE users SET profile_image = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, imagePath);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void updatePassword(int userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void updatePreferences(int userId, boolean notifyEmail, boolean notifyUrgent, boolean publicProfile) throws SQLException {
        String sql = "UPDATE users SET notify_email = ?, notify_urgent = ?, privacy_public_profile = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, notifyEmail);
            ps.setBoolean(2, notifyUrgent);
            ps.setBoolean(3, publicProfile);
            ps.setInt(4, userId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public static User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        Date dob = rs.getDate("dob");
        if (dob != null) {
            u.setDob(dob.toLocalDate());
        }
        u.setGender(rs.getString("gender"));
        u.setMobile(rs.getString("mobile"));
        u.setAddress(rs.getString("address"));
        u.setCity(rs.getString("city"));
        u.setState(rs.getString("state"));
        u.setPinCode(rs.getString("pin_code"));
        u.setProfileImage(rs.getString("profile_image"));
        u.setStatus(rs.getString("status"));
        u.setNotifyEmail(rs.getBoolean("notify_email"));
        u.setNotifyUrgent(rs.getBoolean("notify_urgent"));
        u.setPrivacyPublicProfile(rs.getBoolean("privacy_public_profile"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            u.setCreatedAt(created.toLocalDateTime());
        }
        return u;
    }
}
