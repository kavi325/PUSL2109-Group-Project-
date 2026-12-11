package com.circularloop.passport.dto;

import com.circularloop.passport.model.PassportEventType;
import java.time.Instant;
import java.util.UUID;

public record PassportEventResponse(
        UUID id,
        UUID passportId,
        UUID deviceId,
        PassportEventType eventType,
        UUID partId,
        UUID actorId,
        String source,
        String description,
        Instant occurredAt) {
}
