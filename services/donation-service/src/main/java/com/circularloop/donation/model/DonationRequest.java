package com.circularloop.donation.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "donation_requests")
@Getter @Setter
public class DonationRequest {
    @Id
    @GeneratedValue
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private DonationListing listing;
    @Column(name = "requester_id", nullable = false)
    private UUID requesterId;
    @Column(length = 500)
    private String message;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DonationRequestStatus status;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = OffsetDateTime.now();
        if (status == null) status = DonationRequestStatus.PENDING;
        if (id == null) id = UUID.randomUUID();
    }
}
