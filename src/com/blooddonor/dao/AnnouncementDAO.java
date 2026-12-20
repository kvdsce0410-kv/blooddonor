package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.Announcement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for `announcements` table.
 */
public class AnnouncementDAO {

    public void createAnnouncement(Announcement a) throws SQLException {
        String sql = "INSERT INTO announcements (title, category, blood_group, location, details, posted_date, camp_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getCategory());
            ps.setString(3, a.getBloodGroup());
            ps.setString(4, a.getLocation());
            ps.setString(5, a.getDetails());
            ps.setDate(6, Date.valueOf(a.getPostedDate() == null ? LocalDate.now() : a.getPostedDate()));
            if (a.getCampId() != null) {
                ps.setInt(7, a.getCampId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    public List<Announcement> getRecentAnnouncements(int limit) throws SQLException {
        String sql = "SELECT * FROM announcements ORDER BY posted_date DESC, announcement_id DESC LIMIT ?";
        List<Announcement> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Announcement mapRow(ResultSet rs) throws SQLException {
        Announcement a = new Announcement();
        a.setAnnouncementId(rs.getInt("announcement_id"));
        a.setTitle(rs.getString("title"));
        a.setCategory(rs.getString("category"));
        a.setBloodGroup(rs.getString("blood_group"));
        a.setLocation(rs.getString("location"));
        a.setDetails(rs.getString("details"));
        Date d = rs.getDate("posted_date");
        if (d != null) {
            a.setPostedDate(d.toLocalDate());
        }
        int cid = rs.getInt("camp_id");
        a.setCampId(rs.wasNull() ? null : cid);
        return a;
    }
}
