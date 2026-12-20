package com.blooddonor.dao;

import com.blooddonor.config.DBConnection;
import com.blooddonor.model.BloodStock;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for `bloodstock` inventory management.
 */
public class BloodStockDAO {

    public List<BloodStock> getAllStock() throws SQLException {
        String sql = "SELECT * FROM bloodstock ORDER BY FIELD(blood_group, 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')";
        List<BloodStock> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BloodStock s = new BloodStock();
                s.setStockId(rs.getInt("stock_id"));
                s.setBloodGroup(rs.getString("blood_group"));
                s.setUnitsAvailable(rs.getInt("units_available"));
                Timestamp ts = rs.getTimestamp("last_updated");
                if (ts != null) {
                    s.setLastUpdated(ts.toLocalDateTime());
                }
                list.add(s);
            }
        }
        return list;
    }

    public int getTotalUnits() throws SQLException {
        String sql = "SELECT COALESCE(SUM(units_available), 0) FROM bloodstock";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void addUnits(String bloodGroup, int delta) throws SQLException {
        if (delta <= 0) {
            throw new IllegalArgumentException("Units to add must be greater than zero.");
        }
        String sql = "UPDATE bloodstock SET units_available = units_available + ? WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, bloodGroup);
            ps.executeUpdate();
        }
    }

    public void updateUnits(String bloodGroup, int exactUnits) throws SQLException {
        if (exactUnits < 0) {
            throw new IllegalArgumentException("Units cannot be negative.");
        }
        String sql = "UPDATE bloodstock SET units_available = ? WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exactUnits);
            ps.setString(2, bloodGroup);
            ps.executeUpdate();
        }
    }

    public void removeUnits(String bloodGroup, int delta) throws SQLException {
        if (delta <= 0) {
            throw new IllegalArgumentException("Units to remove must be greater than zero.");
        }
        String checkSql = "SELECT units_available FROM bloodstock WHERE blood_group = ?";
        String updSql = "UPDATE bloodstock SET units_available = units_available - ? WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection()) {
            int current = 0;
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, bloodGroup);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        current = rs.getInt(1);
                    }
                }
            }
            if (current < delta) {
                throw new IllegalArgumentException("Insufficient stock for " + bloodGroup + " (available: " + current + " units).");
            }
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setInt(1, delta);
                ps.setString(2, bloodGroup);
                ps.executeUpdate();
            }
        }
    }
}
