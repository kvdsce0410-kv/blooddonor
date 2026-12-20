package com.blooddonor.model;

import java.time.LocalDate;

/**
 * Joined Donor profile view combining `users` and `donor_details`.
 */
public class DonorProfile {
    private int donorId;
    private int userId;
    private String donorCode;
    private String bloodGroup;
    private LocalDate lastDonationDate;
    private String availabilityStatus;
    private int totalDonations;

    private User user;

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDate getNextEligibleDate() {
        if (lastDonationDate == null) {
            return LocalDate.now();
        }
        return lastDonationDate.plusDays(90);
    }
}
