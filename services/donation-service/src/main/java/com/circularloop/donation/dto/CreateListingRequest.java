package com.circularloop.donation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateListingRequest(
        @NotNull UUID deviceId,
        @NotNull UUID donorId,
        @Size(max = 1000) String description,
        @Size(max = 120) String pickupArea) {}
