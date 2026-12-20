package com.blooddonor.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Core user account entity mapped to the `users` table.
 */
public class User {
    private int userId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String role; // DONOR, SEEKER, ADMIN
    private LocalDate dob;
    private String gender;
    private String mobile;
    private String address;
    private String city;
    private String state;
    private String pinCode;
    private String profileImage;
    private String status; // Active, Inactive
    private boolean notifyEmail;
    private boolean notifyUrgent;
    private boolean privacyPublicProfile;
    private LocalDateTime createdAt;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isNotifyEmail() { return notifyEmail; }
    public void setNotifyEmail(boolean notifyEmail) { this.notifyEmail = notifyEmail; }

    public boolean isNotifyUrgent() { return notifyUrgent; }
    public void setNotifyUrgent(boolean notifyUrgent) { this.notifyUrgent = notifyUrgent; }

    public boolean isPrivacyPublicProfile() { return privacyPublicProfile; }
    public void setPrivacyPublicProfile(boolean privacyPublicProfile) { this.privacyPublicProfile = privacyPublicProfile; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
