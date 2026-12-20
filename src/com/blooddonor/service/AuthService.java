package com.blooddonor.service;

import com.blooddonor.config.DBConnection;
import com.blooddonor.dao.AdminDAO;
import com.blooddonor.dao.DonorDAO;
import com.blooddonor.dao.NotificationDAO;
import com.blooddonor.dao.SeekerDAO;
import com.blooddonor.dao.UserDAO;
import com.blooddonor.model.AdminProfile;
import com.blooddonor.model.DonorProfile;
import com.blooddonor.model.NotificationItem;
import com.blooddonor.model.SeekerProfile;
import com.blooddonor.model.User;
import com.blooddonor.util.PasswordUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Handles authentication, role verification, registration transactions, and password updates.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final SeekerDAO seekerDAO = new SeekerDAO();
    private final AdminDAO adminDAO = new AdminDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public User login(String email, String plainPassword, String selectedRoleLabel) throws SQLException {
        User user = userDAO.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("No account found for that email address.");
        }
        if ("Inactive".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("This account is currently deactivated. Please contact an Administrator.");
        }
        if (!PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        String expectedRole = mapRoleLabelToCode(selectedRoleLabel);
        if (!expectedRole.equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                    "Selected role (" + selectedRoleLabel + ") does not match your registered account role ("
                    + mapRoleCodeToLabel(user.getRole()) + ").");
        }
        SessionManager.setCurrentUser(user);
        return user;
    }

    public void registerDonor(User user, DonorProfile donorProfile) throws SQLException {
        if (userDAO.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }
        user.setRole("DONOR");
        user.setStatus("Active");
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = userDAO.insertUser(conn, user);
                donorProfile.setUserId(userId);
                donorDAO.insertDonorDetails(conn, donorProfile);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        recordSystemNotification("New Donor Registered", user.getFullName() + " (" + donorProfile.getBloodGroup() + ") joined from " + user.getCity() + ".");
    }

    public void registerSeeker(User user, SeekerProfile seekerProfile) throws SQLException {
        if (userDAO.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }
        user.setRole("SEEKER");
        user.setStatus("Active");
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = userDAO.insertUser(conn, user);
                seekerProfile.setUserId(userId);
                seekerDAO.insertSeekerDetails(conn, seekerProfile);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        recordSystemNotification("New Blood Seeker Registered", user.getFullName() + " registered from " + user.getCity() + ".");
    }

    public void registerAdmin(User user, AdminProfile adminProfile) throws SQLException {
        if (userDAO.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }
        user.setRole("ADMIN");
        user.setStatus("Active");
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = userDAO.insertUser(conn, user);
                adminProfile.setUserId(userId);
                if (adminProfile.getJoinedDate() == null) {
                    adminProfile.setJoinedDate(LocalDate.now());
                }
                adminDAO.insertAdminDetails(conn, adminProfile);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        recordSystemNotification("New Administrator Added", user.getFullName() + " joined as Administrator.");
    }

    public void changePassword(int userId, String currentPassword, String newPassword) throws SQLException {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User account not found.");
        }
        if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        String newHash = PasswordUtil.hashPassword(newPassword);
        userDAO.updatePassword(userId, newHash);
        user.setPasswordHash(newHash);
        if (SessionManager.getCurrentUser() != null && SessionManager.getCurrentUser().getUserId() == userId) {
            SessionManager.getCurrentUser().setPasswordHash(newHash);
        }
    }

    public void resetPasswordByEmailAndMobile(String email, String mobile, String newPassword) throws SQLException {
        User user = userDAO.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("No account found with that email.");
        }
        String storedDigits = user.getMobile().replaceAll("[^0-9]", "");
        String inputDigits = mobile.replaceAll("[^0-9]", "");
        if (!storedDigits.equals(inputDigits)) {
            throw new IllegalArgumentException("Registered mobile number does not match our records.");
        }
        userDAO.updatePassword(user.getUserId(), PasswordUtil.hashPassword(newPassword));
    }

    private void recordSystemNotification(String title, String message) {
        try {
            NotificationItem item = new NotificationItem();
            item.setTitle(title);
            item.setMessage(message);
            item.setCategory("System Update");
            notificationDAO.createNotification(item);
        } catch (SQLException ignored) {
        }
    }

    public static String mapRoleLabelToCode(String label) {
        if ("Donor".equalsIgnoreCase(label)) {
            return "DONOR";
        }
        if ("Blood Seeker".equalsIgnoreCase(label) || "Seeker".equalsIgnoreCase(label)) {
            return "SEEKER";
        }
        if ("Admin".equalsIgnoreCase(label) || "Administrator".equalsIgnoreCase(label)) {
            return "ADMIN";
        }
        return label.toUpperCase();
    }

    public static String mapRoleCodeToLabel(String code) {
        if ("DONOR".equalsIgnoreCase(code)) {
            return "Donor";
        }
        if ("SEEKER".equalsIgnoreCase(code)) {
            return "Blood Seeker";
        }
        if ("ADMIN".equalsIgnoreCase(code)) {
            return "Admin";
        }
        return code;
    }
}
