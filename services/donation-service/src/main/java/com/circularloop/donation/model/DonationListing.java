package com.circularloop.donation.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "donation_listings")
@Getter @Setter
public class DonationListing {
    @Id
    @GeneratedValue
    private UUID id;
    @Column(name = "device_id", nullable = false)
    private UUID deviceId;
    @Column(name = "donor_id", nullable = false)
    private UUID donorId;
    @Column(length = 1000)
    private String description;
    @Column(name = "pickup_area", length = 120)
    private String pickupArea;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DonationListingStatus status;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) status = DonationListingStatus.OPEN;
        if (id == null) id = UUID.randomUUID();
    }
    @PreUpdate
    public void preUpdate() { updatedAt = OffsetDateTime.now(); }
}
