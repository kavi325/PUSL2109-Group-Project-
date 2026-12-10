package com.circularloop.repair.dto.repair;

import com.circularloop.repair.model.FinalCondition;
import com.circularloop.repair.model.RepairJobStatus;

import java.time.Instant;
import java.util.UUID;

public record RepairJobResponse(

        UUID id,
        UUID assessmentId,
        UUID deviceId,
        UUID technicianId,
        RepairJobStatus status,
        String workDone,
        FinalCondition finalCondition,
        Instant startedAt,
        Instant finishedAt

) {}
