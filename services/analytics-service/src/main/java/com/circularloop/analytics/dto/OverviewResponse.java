package com.circularloop.analytics.dto;

import java.time.LocalDateTime;

public class OverviewResponse {

    private int registered;
    private int donated;
    private int repaired;
    private int refurbished;
    private int harvested;
    private int recycled;
    private boolean liveData;
    private LocalDateTime snapshotTime;

    public OverviewResponse() {
    }

    public OverviewResponse(int registered, int donated, int repaired,
                            int refurbished, int harvested, int recycled,
                            boolean liveData, LocalDateTime snapshotTime) {
        this.registered = registered;
        this.donated = donated;
        this.repaired = repaired;
        this.refurbished = refurbished;
        this.harvested = harvested;
        this.recycled = recycled;
        this.liveData = liveData;
        this.snapshotTime = snapshotTime;
    }

    public int getRegistered() {
        return registered;
    }

    public void setRegistered(int registered) {
        this.registered = registered;
    }

    public int getDonated() {
        return donated;
    }

    public void setDonated(int donated) {
        this.donated = donated;
    }

    public int getRepaired() {
        return repaired;
    }

    public void setRepaired(int repaired) {
        this.repaired = repaired;
    }

    public int getRefurbished() {
        return refurbished;
    }

    public void setRefurbished(int refurbished) {
        this.refurbished = refurbished;
    }

    public int getHarvested() {
        return harvested;
    }

    public void setHarvested(int harvested) {
        this.harvested = harvested;
    }

    public int getRecycled() {
        return recycled;
    }

    public void setRecycled(int recycled) {
        this.recycled = recycled;
    }

    public boolean isLiveData() {
        return liveData;
    }

    public void setLiveData(boolean liveData) {
        this.liveData = liveData;
    }

    public LocalDateTime getSnapshotTime() {
        return snapshotTime;
    }

    public void setSnapshotTime(LocalDateTime snapshotTime) {
        this.snapshotTime = snapshotTime;
    }
}
