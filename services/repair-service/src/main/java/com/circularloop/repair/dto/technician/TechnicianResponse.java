package com.circularloop.repair.dto.technician;

import com.circularloop.repair.model.TechnicianSkill;

import java.time.Instant;
import java.util.UUID;

public record TechnicianResponse(

        UUID id,
        UUID userId,
        String name,
        TechnicianSkill skill,
        Instant createdAt

) {}
