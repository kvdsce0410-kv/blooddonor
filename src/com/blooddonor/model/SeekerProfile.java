package com.blooddonor.model;

import java.time.LocalDate;

/**
 * Joined Blood Seeker profile combining `users` and `seeker_details`.
 */
public class SeekerProfile {
    private int seekerId;
    private int userId;
    private String seekerCode;
    private String bloodGroupRequired;
    private String hospitalName;
    private String patientName;
    private int unitsRequired;
    private LocalDate requiredDate;
    private int totalRequests;
    private LocalDate lastRequestDate;

    private User user;

    public int getSeekerId() { return seekerId; }
    public void setSeekerId(int seekerId) { this.seekerId = seekerId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSeekerCode() { return seekerCode; }
    public void setSeekerCode(String seekerCode) { this.seekerCode = seekerCode; }

    public String getBloodGroupRequired() { return bloodGroupRequired; }
    public void setBloodGroupRequired(String bloodGroupRequired) { this.bloodGroupRequired = bloodGroupRequired; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public int getUnitsRequired() { return unitsRequired; }
    public void setUnitsRequired(int unitsRequired) { this.unitsRequired = unitsRequired; }

    public LocalDate getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate) { this.requiredDate = requiredDate; }

    public int getTotalRequests() { return totalRequests; }
    public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }

    public LocalDate getLastRequestDate() { return lastRequestDate; }
    public void setLastRequestDate(LocalDate lastRequestDate) { this.lastRequestDate = lastRequestDate; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
