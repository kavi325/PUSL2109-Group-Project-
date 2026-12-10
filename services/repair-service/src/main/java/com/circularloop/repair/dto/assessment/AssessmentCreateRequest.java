package com.circularloop.repair.dto.assessment;

import com.circularloop.repair.model.AssessmentDecision;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record AssessmentCreateRequest(

        @NotNull(message = "Device ID is required")
        UUID deviceId,

        @NotNull(message = "Technician ID is required")
        UUID technicianId,

        @NotBlank(message = "Fault details are required")
        @Size(max = 1000, message = "Fault details cannot exceed 1000 characters")
        String faultsFound,

        boolean repairable,

        @DecimalMin(value = "0.00", message = "Estimated cost cannot be negative")
        BigDecimal estimatedCost,

        @NotNull(message = "Assessment decision is required")
        AssessmentDecision decision

) {}