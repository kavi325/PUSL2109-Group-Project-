package com.circularloop.donation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record RequestDeviceRequest(
        @NotNull UUID requesterId,
        @NotBlank @Size(max = 500) String message) {}
