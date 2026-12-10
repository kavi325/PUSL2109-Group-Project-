
package com.circularloop.recycling.dto;

import java.math.BigDecimal;

public class RecordMaterialRequest {

    private String material;
    private BigDecimal receivedKg;
    private BigDecimal recoveredKg;
    private String authorisedHandler;

    public RecordMaterialRequest() {
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public BigDecimal getReceivedKg() {
        return receivedKg;
    }

    public void setReceivedKg(BigDecimal receivedKg) {
        this.receivedKg = receivedKg;
    }

    public BigDecimal getRecoveredKg() {
        return recoveredKg;
    }

    public void setRecoveredKg(BigDecimal recoveredKg) {
        this.recoveredKg = recoveredKg;
    }

    public String getAuthorisedHandler() {
        return authorisedHandler;
    }

    public void setAuthorisedHandler(String authorisedHandler) {
        this.authorisedHandler = authorisedHandler;
    }
}
