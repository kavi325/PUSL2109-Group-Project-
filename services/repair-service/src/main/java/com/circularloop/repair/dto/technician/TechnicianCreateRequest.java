package com.circularloop.repair.dto.technician;

import com.circularloop.repair.model.TechnicianSkill;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record TechnicianCreateRequest(

        @NotNull(message = "User ID is required")
        UUID userId,

        @NotBlank(message = "Technician name is required")
        @Size(max = 120, message = "Name cannot exceed 120 characters")
        String name,

        @NotNull(message = "Technician skill is required")
        TechnicianSkill skill

) {}
