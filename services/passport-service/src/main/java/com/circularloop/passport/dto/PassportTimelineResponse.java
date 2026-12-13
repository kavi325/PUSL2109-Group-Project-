package com.circularloop.passport.dto;

import com.circularloop.passport.model.PassportEventType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PassportTimelineResponse(
        UUID passportId,
        UUID deviceId,
        Instant createdAt,
        PassportEventType latestEventType,
        boolean closed,
        long totalEvents,
        List<PassportEventResponse> events) {
}
