
package com.circularloop.recycling.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "material_results",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"record_id", "material"}
        )
    }
)
public class MaterialResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    private RecyclingRecord recyclingRecord;

    @Column(nullable = false, length = 20)
    private String material;

    @Column(name = "received_kg", nullable = false, precision = 10, scale = 3)
    private BigDecimal receivedKg;

    @Column(name = "recovered_kg", nullable = false, precision = 10, scale = 3)
    private BigDecimal recoveredKg;

    @Column(name = "authorised_handler", length = 200)
    private String authorisedHandler;

    public MaterialResult() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public RecyclingRecord getRecyclingRecord() {
        return recyclingRecord;
    }

    public void setRecyclingRecord(RecyclingRecord recyclingRecord) {
        this.recyclingRecord = recyclingRecord;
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
