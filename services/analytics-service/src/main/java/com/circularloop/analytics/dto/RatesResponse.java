package com.circularloop.analytics.dto;

public class RatesResponse {

    private int totalDevices;
    private int reusedDevices;
    private int recycledDevices;
    private double reuseRatePercent;
    private double recycleRatePercent;
    private double materialRecoveryPercent;

    public RatesResponse() {
    }

    public RatesResponse(int totalDevices, int reusedDevices, int recycledDevices,
                         double reuseRatePercent, double recycleRatePercent,
                         double materialRecoveryPercent) {
        this.totalDevices = totalDevices;
        this.reusedDevices = reusedDevices;
        this.recycledDevices = recycledDevices;
        this.reuseRatePercent = reuseRatePercent;
        this.recycleRatePercent = recycleRatePercent;
        this.materialRecoveryPercent = materialRecoveryPercent;
    }

    public int getTotalDevices() {
        return totalDevices;
    }

    public void setTotalDevices(int totalDevices) {
        this.totalDevices = totalDevices;
    }

    public int getReusedDevices() {
        return reusedDevices;
    }

    public void setReusedDevices(int reusedDevices) {
        this.reusedDevices = reusedDevices;
    }

    public int getRecycledDevices() {
        return recycledDevices;
    }

    public void setRecycledDevices(int recycledDevices) {
        this.recycledDevices = recycledDevices;
    }

    public double getReuseRatePercent() {
        return reuseRatePercent;
    }

    public void setReuseRatePercent(double reuseRatePercent) {
        this.reuseRatePercent = reuseRatePercent;
    }

    public double getRecycleRatePercent() {
        return recycleRatePercent;
    }

    public void setRecycleRatePercent(double recycleRatePercent) {
        this.recycleRatePercent = recycleRatePercent;
    }

    public double getMaterialRecoveryPercent() {
        return materialRecoveryPercent;
    }

    public void setMaterialRecoveryPercent(double materialRecoveryPercent) {
        this.materialRecoveryPercent = materialRecoveryPercent;
    }
}
