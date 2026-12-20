package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.SeekerProfile;
import com.blooddonor.model.User;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for `seeker_details` joined with `users`.
 */
public class SeekerDAO {

    public void insertSeekerDetails(Connection conn, SeekerProfile sp) throws SQLException {
        String code = sp.getSeekerCode();
        if (code == null || code.isEmpty()) {
            code = String.format("BSQ%03d", sp.getUserId());
        }
        String sql = "INSERT INTO seeker_details (user_id, seeker_code, blood_group_required, hospital_name, patient_name, units_required, required_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sp.getUserId());
            ps.setString(2, code);
            ps.setString(3, sp.getBloodGroupRequired());
            ps.setString(4, sp.getHospitalName());
            ps.setString(5, sp.getPatientName());
            ps.setInt(6, Math.max(1, sp.getUnitsRequired()));
            if (sp.getRequiredDate() != null) {
                ps.setDate(7, Date.valueOf(sp.getRequiredDate()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            ps.executeUpdate();
        }
    }

    public SeekerProfile findByUserId(int userId) throws SQLException {
        String sql = "SELECT s.*, u.*, "
                + "(SELECT COUNT(*) FROM blood_requests br WHERE br.requester_user_id = u.user_id) AS req_count, "
                + "(SELECT MAX(DATE(br.created_at)) FROM blood_requests br WHERE br.requester_user_id = u.user_id) AS last_req_date "
                + "FROM seeker_details s JOIN users u ON s.user_id = u.user_id WHERE s.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                SeekerProfile sp = mapRow(rs);
                sp.setTotalRequests(rs.getInt("req_count"));
                Date lastReq = rs.getDate("last_req_date");
                if (lastReq != null) {
                    sp.setLastRequestDate(lastReq.toLocalDate());
                }
                return sp;
            }
        }
    }

    public void updateSeekerDetails(SeekerProfile sp) throws SQLException {
        String sql = "UPDATE seeker_details SET blood_group_required = ?, hospital_name = ?, patient_name = ?, "
                + "units_required = ?, required_date = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getBloodGroupRequired());
            ps.setString(2, sp.getHospitalName());
            ps.setString(3, sp.getPatientName());
            ps.setInt(4, Math.max(1, sp.getUnitsRequired()));
            if (sp.getRequiredDate() != null) {
                ps.setDate(5, Date.valueOf(sp.getRequiredDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setInt(6, sp.getUserId());
            ps.executeUpdate();
        }
    }

    public List<SeekerProfile> listSeekersPaged(String search, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT s.*, u.* FROM seeker_details s JOIN users u ON s.user_id = u.user_id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            String q = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(u.full_name) LIKE ? OR LOWER(s.seeker_code) LIKE ? OR LOWER(s.blood_group_required) LIKE ? OR LOWER(u.city) LIKE ? OR u.mobile LIKE ?) ");
            for (int i = 0; i < 5; i++) {
                params.add(q);
            }
        }
        sql.append("ORDER BY s.seeker_id DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(Math.max(0, (page - 1) * pageSize));

        List<SeekerProfile> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countFilteredSeekers(String search) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM seeker_details s JOIN users u ON s.user_id = u.user_id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            String q = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(u.full_name) LIKE ? OR LOWER(s.seeker_code) LIKE ? OR LOWER(s.blood_group_required) LIKE ? OR LOWER(u.city) LIKE ? OR u.mobile LIKE ?) ");
            for (int i = 0; i < 5; i++) {
                params.add(q);
            }
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countTotalSeekers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM seeker_details s JOIN users u ON s.user_id = u.user_id WHERE u.status = 'Active'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private SeekerProfile mapRow(ResultSet rs) throws SQLException {
        SeekerProfile sp = new SeekerProfile();
        sp.setSeekerId(rs.getInt("seeker_id"));
        sp.setUserId(rs.getInt("user_id"));
        sp.setSeekerCode(rs.getString("seeker_code"));
        sp.setBloodGroupRequired(rs.getString("blood_group_required"));
        sp.setHospitalName(rs.getString("hospital_name"));
        sp.setPatientName(rs.getString("patient_name"));
        sp.setUnitsRequired(rs.getInt("units_required"));
        Date reqDate = rs.getDate("required_date");
        if (reqDate != null) {
            sp.setRequiredDate(reqDate.toLocalDate());
        }
        User u = UserDAO.mapRow(rs);
        sp.setUser(u);
        return sp;
    }
}
