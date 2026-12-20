package com.blooddonor.model;

import java.time.LocalDate;

/**
 * Announcement card item mapped to `announcements`.
 */
public class Announcement {
    private int announcementId;
    private String title;
    private String category; // Emergency, Camp, Awareness
    private String bloodGroup;
    private String location;
    private String details;
    private LocalDate postedDate;
    private Integer campId;

    public int getAnnouncementId() { return announcementId; }
    public void setAnnouncementId(int announcementId) { this.announcementId = announcementId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDate getPostedDate() { return postedDate; }
    public void setPostedDate(LocalDate postedDate) { this.postedDate = postedDate; }

    public Integer getCampId() { return campId; }
    public void setCampId(Integer campId) { this.campId = campId; }
}
