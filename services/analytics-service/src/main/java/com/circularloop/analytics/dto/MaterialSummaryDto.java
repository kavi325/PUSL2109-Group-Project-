package com.circularloop.analytics.dto;

public class MaterialSummaryDto {

    private String material;
    private double receivedKg;
    private double recoveredKg;

    public MaterialSummaryDto() {
    }

    public MaterialSummaryDto(String material, double receivedKg, double recoveredKg) {
        this.material = material;
        this.receivedKg = receivedKg;
        this.recoveredKg = recoveredKg;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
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
}
