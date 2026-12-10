
package com.circularloop.repair.dto.repair;

import com.circularloop.repair.model.FinalCondition;
import com.circularloop.repair.model.RepairJobStatus;

import jakarta.validation.constraints.NotNull;

public record RepairJobStatusUpdateRequest(

        @NotNull(message = "New status is required")
        RepairJobStatus status,

        String workDone,

        FinalCondition finalCondition

) {}
