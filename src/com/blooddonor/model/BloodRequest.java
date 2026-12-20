package com.blooddonor.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Blood request record mapped to `blood_requests`.
 */
public class BloodRequest {
    private int requestId;
    private String requestCode;
    private int requesterUserId;
    private String requesterName;
    private String patientName;
    private String bloodGroup;
    private String hospitalName;
    private String city;
    private int unitsRequired;
    private LocalDate requiredDate;
    private String urgency; // Emergency, Normal
    private String status;  // Pending, In Progress, Completed, Cancelled
    private String notes;
    private LocalDateTime createdAt;

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }

    public int getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(int requesterUserId) { this.requesterUserId = requesterUserId; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public int getUnitsRequired() { return unitsRequired; }
    public void setUnitsRequired(int unitsRequired) { this.unitsRequired = unitsRequired; }

    public LocalDate getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate) { this.requiredDate = requiredDate; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
