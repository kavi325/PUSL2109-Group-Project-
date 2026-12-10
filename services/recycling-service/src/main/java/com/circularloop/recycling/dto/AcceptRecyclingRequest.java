
package com.circularloop.recycling.dto;

import java.util.UUID;

public class AcceptRecyclingRequest {

    private UUID deviceId;
    private UUID facilityId;
    private String notes;

    public AcceptRecyclingRequest() {
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(UUID deviceId) {
        this.deviceId = deviceId;
    }

    public UUID getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(UUID facilityId) {
        this.facilityId = facilityId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
