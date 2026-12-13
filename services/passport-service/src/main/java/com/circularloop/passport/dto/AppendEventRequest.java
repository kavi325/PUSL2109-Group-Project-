package com.circularloop.passport.dto;

import com.circularloop.passport.model.PassportEventType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record AppendEventRequest(
        @NotNull PassportEventType eventType,
        UUID partId,
        UUID actorId,
        @Size(max = 30) String source,
        @Size(max = 500) String description) {
}
