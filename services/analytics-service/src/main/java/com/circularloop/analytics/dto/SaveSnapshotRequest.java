package com.circularloop.analytics.dto;

public class SaveSnapshotRequest {

    private String note;
    private Integer registeredCount;
    private Integer donatedCount;
    private Integer repairedCount;
    private Integer refurbishedCount;
    private Integer harvestedCount;
    private Integer recycledCount;
    private Double receivedKg;
    private Double recoveredKg;

    public SaveSnapshotRequest() {
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(Integer registeredCount) {
        this.registeredCount = registeredCount;
    }

    public Integer getDonatedCount() {
        return donatedCount;
    }

    public void setDonatedCount(Integer donatedCount) {
        this.donatedCount = donatedCount;
    }

    public Integer getRepairedCount() {
        return repairedCount;
    }

    public void setRepairedCount(Integer repairedCount) {
        this.repairedCount = repairedCount;
    }

    public Integer getRefurbishedCount() {
        return refurbishedCount;
    }

    public void setRefurbishedCount(Integer refurbishedCount) {
        this.refurbishedCount = refurbishedCount;
    }

    public Integer getHarvestedCount() {
        return harvestedCount;
    }

    public void setHarvestedCount(Integer harvestedCount) {
        this.harvestedCount = harvestedCount;
    }

    public Integer getRecycledCount() {
        return recycledCount;
    }

    public void setRecycledCount(Integer recycledCount) {
        this.recycledCount = recycledCount;
    }

    public Double getReceivedKg() {
        return receivedKg;
    }

    public void setReceivedKg(Double receivedKg) {
        this.receivedKg = receivedKg;
    }

    public Double getRecoveredKg() {
        return recoveredKg;
    }

    public void setRecoveredKg(Double recoveredKg) {
        this.recoveredKg = recoveredKg;
    }
}
