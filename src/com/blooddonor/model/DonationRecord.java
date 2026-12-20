package com.blooddonor.model;

import java.time.LocalDate;

/**
 * Donation history record mapped to `donations`.
 */
public class DonationRecord {
    private int donationId;
    private int donorUserId;
    private Integer requestId;
    private Integer campId;
    private String bloodGroup;
    private int units;
    private LocalDate donationDate;
    private String location;

    public int getDonationId() { return donationId; }
    public void setDonationId(int donationId) { this.donationId = donationId; }

    public int getDonorUserId() { return donorUserId; }
    public void setDonorUserId(int donorUserId) { this.donorUserId = donorUserId; }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }

    public Integer getCampId() { return campId; }
    public void setCampId(Integer campId) { this.campId = campId; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }

    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
