package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.NotificationItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for `notifications` table.
 */
public class NotificationDAO {

    public void createNotification(NotificationItem item) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, title, message, category, is_read) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (item.getUserId() != null) {
                ps.setInt(1, item.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, item.getTitle());
            ps.setString(3, item.getMessage());
            ps.setString(4, item.getCategory());
            ps.setBoolean(5, item.isRead());
            ps.executeUpdate();
        }
    }

    public List<NotificationItem> getRecentNotifications(Integer userId, int limit) throws SQLException {
        String sql = userId == null
                ? "SELECT * FROM notifications ORDER BY created_at DESC LIMIT ?"
                : "SELECT * FROM notifications WHERE user_id IS NULL OR user_id = ? ORDER BY created_at DESC LIMIT ?";
        List<NotificationItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId == null) {
                ps.setInt(1, limit);
            } else {
                ps.setInt(1, userId);
                ps.setInt(2, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countUnread(Integer userId) throws SQLException {
        String sql = userId == null
                ? "SELECT COUNT(*) FROM notifications WHERE is_read = 0"
                : "SELECT COUNT(*) FROM notifications WHERE (user_id IS NULL OR user_id = ?) AND is_read = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId != null) {
                ps.setInt(1, userId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void markAllRead(Integer userId) throws SQLException {
        String sql = userId == null
                ? "UPDATE notifications SET is_read = 1"
                : "UPDATE notifications SET is_read = 1 WHERE user_id IS NULL OR user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId != null) {
                ps.setInt(1, userId);
            }
            ps.executeUpdate();
        }
    }

    private NotificationItem mapRow(ResultSet rs) throws SQLException {
        NotificationItem item = new NotificationItem();
        item.setNotificationId(rs.getInt("notification_id"));
        int uid = rs.getInt("user_id");
        item.setUserId(rs.wasNull() ? null : uid);
        item.setTitle(rs.getString("title"));
        item.setMessage(rs.getString("message"));
        item.setCategory(rs.getString("category"));
        item.setRead(rs.getBoolean("is_read"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            item.setCreatedAt(ts.toLocalDateTime());
        }
        return item;
    }
}
