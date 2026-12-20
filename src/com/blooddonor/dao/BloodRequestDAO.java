package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.BloodRequest;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JDBC DAO for `blood_requests` table.
 */
public class BloodRequestDAO {

    public int createRequest(BloodRequest req) throws SQLException {
        String code = "REQ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        req.setRequestCode(code);
        String sql = "INSERT INTO blood_requests (request_code, requester_user_id, patient_name, blood_group, "
                + "hospital_name, city, units_required, required_date, urgency, status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, code);
            ps.setInt(2, req.getRequesterUserId());
            ps.setString(3, req.getPatientName().trim());
            ps.setString(4, req.getBloodGroup());
            ps.setString(5, req.getHospitalName().trim());
            ps.setString(6, req.getCity() == null ? "" : req.getCity().trim());
            ps.setInt(7, Math.max(1, req.getUnitsRequired()));
            ps.setDate(8, Date.valueOf(req.getRequiredDate()));
            ps.setString(9, req.getUrgency() == null ? "Normal" : req.getUrgency());
            ps.setString(10, req.getStatus() == null ? "Pending" : req.getStatus());
            ps.setString(11, req.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    req.setRequestId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public BloodRequest getLatestUrgentRequest() throws SQLException {
        String sql = "SELECT br.*, u.full_name AS requester_name FROM blood_requests br "
                + "JOIN users u ON br.requester_user_id = u.user_id "
                + "WHERE br.status IN ('Pending', 'In Progress') "
                + "ORDER BY (br.urgency = 'Emergency') DESC, br.created_at DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<BloodRequest> getRecentRequests(int limit) throws SQLException {
        String sql = "SELECT br.*, u.full_name AS requester_name FROM blood_requests br "
                + "JOIN users u ON br.requester_user_id = u.user_id "
                + "ORDER BY br.created_at DESC LIMIT ?";
        List<BloodRequest> list = new ArrayList<>();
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

    public List<BloodRequest> getRequestsByUser(int userId) throws SQLException {
        String sql = "SELECT br.*, u.full_name AS requester_name FROM blood_requests br "
                + "JOIN users u ON br.requester_user_id = u.user_id "
                + "WHERE br.requester_user_id = ? ORDER BY br.created_at DESC";
        List<BloodRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void updateStatus(int requestId, String status) throws SQLException {
        String sql = "UPDATE blood_requests SET status = ? WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        }
    }

    public boolean cancelRequest(int requestId, int userId) throws SQLException {
        String sql = "UPDATE blood_requests SET status = 'Cancelled' "
                + "WHERE request_id = ? AND requester_user_id = ? AND status IN ('Pending', 'In Progress')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAllActiveOrTotal() throws SQLException {
        String sql = "SELECT COUNT(*) FROM blood_requests WHERE status <> 'Cancelled'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByUserAndStatus(int userId, String statusFilter) throws SQLException {
        String sql = statusFilter == null
                ? "SELECT COUNT(*) FROM blood_requests WHERE requester_user_id = ?"
                : "SELECT COUNT(*) FROM blood_requests WHERE requester_user_id = ? AND status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            if (statusFilter != null) {
                ps.setString(2, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private BloodRequest mapRow(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setRequestCode(rs.getString("request_code"));
        r.setRequesterUserId(rs.getInt("requester_user_id"));
        r.setRequesterName(rs.getString("requester_name"));
        r.setPatientName(rs.getString("patient_name"));
        r.setBloodGroup(rs.getString("blood_group"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setCity(rs.getString("city"));
        r.setUnitsRequired(rs.getInt("units_required"));
        Date reqDate = rs.getDate("required_date");
        if (reqDate != null) {
            r.setRequiredDate(reqDate.toLocalDate());
        }
        r.setUrgency(rs.getString("urgency"));
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            r.setCreatedAt(ts.toLocalDateTime());
        }
        return r;
    }
}
