package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.DonorProfile;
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
 * JDBC DAO for `donor_details` joined with `users`.
 */
public class DonorDAO {

    public void insertDonorDetails(Connection conn, DonorProfile dp) throws SQLException {
        String code = dp.getDonorCode();
        if (code == null || code.isEmpty()) {
            code = String.format("DNR%03d", dp.getUserId());
        }
        String sql = "INSERT INTO donor_details (user_id, donor_code, blood_group, last_donation_date, availability_status, total_donations) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dp.getUserId());
            ps.setString(2, code);
            ps.setString(3, dp.getBloodGroup());
            if (dp.getLastDonationDate() != null) {
                ps.setDate(4, Date.valueOf(dp.getLastDonationDate()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, dp.getAvailabilityStatus() == null ? "Available to Donate" : dp.getAvailabilityStatus());
            ps.setInt(6, dp.getTotalDonations());
            ps.executeUpdate();
        }
    }

    public DonorProfile findByUserId(int userId) throws SQLException {
        String sql = "SELECT d.*, u.* FROM donor_details d JOIN users u ON d.user_id = u.user_id WHERE d.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void updateDonorDetails(DonorProfile dp) throws SQLException {
        String sql = "UPDATE donor_details SET blood_group = ?, last_donation_date = ?, availability_status = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dp.getBloodGroup());
            if (dp.getLastDonationDate() != null) {
                ps.setDate(2, Date.valueOf(dp.getLastDonationDate()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            ps.setString(3, dp.getAvailabilityStatus());
            ps.setInt(4, dp.getUserId());
            ps.executeUpdate();
        }
    }

    public List<DonorProfile> searchAvailableDonors(String bloodGroup, String city, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT d.*, u.* FROM donor_details d JOIN users u ON d.user_id = u.user_id "
                + "WHERE u.status = 'Active' AND d.availability_status = 'Available to Donate' "
                + "AND u.privacy_public_profile = 1 ");
        List<Object> params = new ArrayList<>();
        if (bloodGroup != null && !bloodGroup.isEmpty() && !"All".equalsIgnoreCase(bloodGroup) && !"Select Blood Group".equalsIgnoreCase(bloodGroup)) {
            sql.append("AND d.blood_group = ? ");
            params.add(bloodGroup);
        }
        if (city != null && !city.trim().isEmpty()) {
            sql.append("AND LOWER(u.city) LIKE ? ");
            params.add("%" + city.trim().toLowerCase() + "%");
        }
        sql.append("ORDER BY u.full_name ASC");
        if (limit > 0) {
            sql.append(" LIMIT ?");
            params.add(limit);
        }

        List<DonorProfile> list = new ArrayList<>();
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

    public List<DonorProfile> listDonorsPaged(String search, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT d.*, u.* FROM donor_details d JOIN users u ON d.user_id = u.user_id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            String q = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(u.full_name) LIKE ? OR LOWER(d.donor_code) LIKE ? OR LOWER(d.blood_group) LIKE ? OR LOWER(u.city) LIKE ? OR u.mobile LIKE ?) ");
            for (int i = 0; i < 5; i++) {
                params.add(q);
            }
        }
        sql.append("ORDER BY d.donor_id DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(Math.max(0, (page - 1) * pageSize));

        List<DonorProfile> list = new ArrayList<>();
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

    public int countFilteredDonors(String search) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM donor_details d JOIN users u ON d.user_id = u.user_id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            String q = "%" + search.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(u.full_name) LIKE ? OR LOWER(d.donor_code) LIKE ? OR LOWER(d.blood_group) LIKE ? OR LOWER(u.city) LIKE ? OR u.mobile LIKE ?) ");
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

    public int countTotalDonors() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donor_details d JOIN users u ON d.user_id = u.user_id WHERE u.status = 'Active'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countAvailableDonors() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donor_details d JOIN users u ON d.user_id = u.user_id "
                + "WHERE u.status = 'Active' AND d.availability_status = 'Available to Donate'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private DonorProfile mapRow(ResultSet rs) throws SQLException {
        DonorProfile dp = new DonorProfile();
        dp.setDonorId(rs.getInt("donor_id"));
        dp.setUserId(rs.getInt("user_id"));
        dp.setDonorCode(rs.getString("donor_code"));
        dp.setBloodGroup(rs.getString("blood_group"));
        Date lastDate = rs.getDate("last_donation_date");
        if (lastDate != null) {
            dp.setLastDonationDate(lastDate.toLocalDate());
        }
        dp.setAvailabilityStatus(rs.getString("availability_status"));
        dp.setTotalDonations(rs.getInt("total_donations"));
        User u = UserDAO.mapRow(rs);
        dp.setUser(u);
        return dp;
    }
}
