package com.circularloop.passport.dto;

import com.circularloop.passport.model.PassportEventType;
import java.time.Instant;
import java.util.UUID;

public record PassportSummaryResponse(
        UUID passportId,
        UUID deviceId,
        Instant createdAt,
        PassportEventType latestEventType,
        boolean closed,
        long eventCount) {
}
