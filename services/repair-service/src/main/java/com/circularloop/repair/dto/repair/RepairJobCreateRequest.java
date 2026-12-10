package com.circularloop.repair.dto.repair;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RepairJobCreateRequest(

        @NotNull(message = "Assessment ID is required")
        UUID assessmentId,

        @NotNull(message = "Technician ID is required")
        UUID technicianId

) {}
