package com.circularloop.donation.dto;

import com.circularloop.donation.model.DonationRequestStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DonationRequestResponse(
        UUID id, UUID listingId, UUID requesterId, String message,
        DonationRequestStatus status, OffsetDateTime createdAt) {}
