package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.DonationRecord;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for `donations` history table.
 */
public class DonationDAO {

    public void recordDonation(DonationRecord dr) throws SQLException {
        String insertSql = "INSERT INTO donations (donor_user_id, request_id, camp_id, blood_group, units, donation_date, location) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateDonorSql = "UPDATE donor_details SET total_donations = total_donations + 1, "
                + "last_donation_date = GREATEST(COALESCE(last_donation_date, '1900-01-01'), ?) "
                + "WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, dr.getDonorUserId());
                    if (dr.getRequestId() != null) {
                        ps.setInt(2, dr.getRequestId());
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    if (dr.getCampId() != null) {
                        ps.setInt(3, dr.getCampId());
                    } else {
                        ps.setNull(3, Types.INTEGER);
                    }
                    ps.setString(4, dr.getBloodGroup());
                    ps.setInt(5, Math.max(1, dr.getUnits()));
                    ps.setDate(6, Date.valueOf(dr.getDonationDate()));
                    ps.setString(7, dr.getLocation());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(updateDonorSql)) {
                    ps.setDate(1, Date.valueOf(dr.getDonationDate()));
                    ps.setInt(2, dr.getDonorUserId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public int countTotalDonations() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_donations), 0) FROM donor_details";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<DonationRecord> getDonationsByDonor(int donorUserId) throws SQLException {
        String sql = "SELECT * FROM donations WHERE donor_user_id = ? ORDER BY donation_date DESC";
        List<DonationRecord> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DonationRecord r = new DonationRecord();
                    r.setDonationId(rs.getInt("donation_id"));
                    r.setDonorUserId(rs.getInt("donor_user_id"));
                    int reqId = rs.getInt("request_id");
                    r.setRequestId(rs.wasNull() ? null : reqId);
                    int campId = rs.getInt("camp_id");
                    r.setCampId(rs.wasNull() ? null : campId);
                    r.setBloodGroup(rs.getString("blood_group"));
                    r.setUnits(rs.getInt("units"));
                    Date d = rs.getDate("donation_date");
                    if (d != null) {
                        r.setDonationDate(d.toLocalDate());
                    }
                    r.setLocation(rs.getString("location"));
                    list.add(r);
                }
            }
        }
        return list;
    }
}
