package com.blooddonor.model;

import java.time.LocalDateTime;

/**
 * Blood inventory item mapped to `bloodstock`.
 */
public class BloodStock {
    private int stockId;
    private String bloodGroup;
    private int unitsAvailable;
    private LocalDateTime lastUpdated;

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public int getUnitsAvailable() { return unitsAvailable; }
    public void setUnitsAvailable(int unitsAvailable) { this.unitsAvailable = unitsAvailable; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
