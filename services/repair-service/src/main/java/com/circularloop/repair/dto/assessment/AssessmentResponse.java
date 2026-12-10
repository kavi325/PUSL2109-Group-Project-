package com.circularloop.repair.dto.assessment;

import com.circularloop.repair.model.AssessmentDecision;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AssessmentResponse(

        UUID id,
        UUID deviceId,
        UUID technicianId,
        String faultsFound,
        boolean repairable,
        BigDecimal estimatedCost,
        AssessmentDecision decision,
        Instant createdAt

) {}