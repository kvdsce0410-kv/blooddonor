package com.blooddonor.model;

import java.time.LocalDate;

/**
 * Joined Administrator profile combining `users` and `admin_details`.
 */
public class AdminProfile {
    private int adminId;
    private int userId;
    private String adminCode;
    private String department;
    private String designation;
    private LocalDate joinedDate;
    private User user;

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAdminCode() { return adminCode; }
    public void setAdminCode(String adminCode) { this.adminCode = adminCode; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
