package com.blooddonor.model;

import java.time.LocalDate;

/**
 * Blood donation camp entity mapped to `donation_camps`.
 */
public class DonationCamp {
    private int campId;
    private String campName;
    private LocalDate campDate;
    private String campTime;
    private String location;
    private String city;
    private String description;
    private String imagePath;
    private String status; // Registration Open, Closed, Completed
    private int createdBy;
    private int registeredCount;

    public int getCampId() { return campId; }
    public void setCampId(int campId) { this.campId = campId; }

    public String getCampName() { return campName; }
    public void setCampName(String campName) { this.campName = campName; }

    public LocalDate getCampDate() { return campDate; }
    public void setCampDate(LocalDate campDate) { this.campDate = campDate; }

    public String getCampTime() { return campTime; }
    public void setCampTime(String campTime) { this.campTime = campTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public int getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(int registeredCount) { this.registeredCount = registeredCount; }
}
