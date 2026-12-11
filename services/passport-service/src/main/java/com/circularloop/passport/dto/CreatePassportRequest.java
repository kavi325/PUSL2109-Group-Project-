package com.circularloop.passport.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreatePassportRequest(
        @NotNull UUID deviceId,
        UUID actorId,
        @Size(max = 30) String source,
        @Size(max = 500) String description) {
}
