package com.circularloop.donation.dto;

import com.circularloop.donation.model.DonationListingStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DonationListingResponse(
        UUID id, UUID deviceId, UUID donorId, String description, String pickupArea,
        DonationListingStatus status, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
