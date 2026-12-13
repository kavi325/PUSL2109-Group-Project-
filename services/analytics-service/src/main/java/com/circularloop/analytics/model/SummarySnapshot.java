package com.circularloop.analytics.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "snapshots")
public class SummarySnapshot extends BaseEntity {

    private int registeredCount;
    private int donatedCount;
    private int repairedCount;
    private int refurbishedCount;
    private int harvestedCount;
    private int recycledCount;
    private double receivedKg;
    private double recoveredKg;
    private String note;

    public SummarySnapshot() {
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(int registeredCount) {
        this.registeredCount = registeredCount;
    }

    public int getDonatedCount() {
        return donatedCount;
    }

    public void setDonatedCount(int donatedCount) {
        this.donatedCount = donatedCount;
    }

    public int getRepairedCount() {
        return repairedCount;
    }

    public void setRepairedCount(int repairedCount) {
        this.repairedCount = repairedCount;
    }

    public int getRefurbishedCount() {
        return refurbishedCount;
    }

    public void setRefurbishedCount(int refurbishedCount) {
        this.refurbishedCount = refurbishedCount;
    }

    public int getHarvestedCount() {
        return harvestedCount;
    }

    public void setHarvestedCount(int harvestedCount) {
        this.harvestedCount = harvestedCount;
    }

    public int getRecycledCount() {
        return recycledCount;
    }

    public void setRecycledCount(int recycledCount) {
        this.recycledCount = recycledCount;
    }

    public double getReceivedKg() {
        return receivedKg;
    }

    public void setReceivedKg(double receivedKg) {
        this.receivedKg = receivedKg;
    }

    public double getRecoveredKg() {
        return recoveredKg;
    }

    public void setRecoveredKg(double recoveredKg) {
        this.recoveredKg = recoveredKg;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
