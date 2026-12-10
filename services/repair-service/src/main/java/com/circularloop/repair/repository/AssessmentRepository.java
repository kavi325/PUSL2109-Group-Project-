package com.circularloop.repair.repository;

import com.circularloop.repair.model.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssessmentRepository
        extends JpaRepository<Assessment, UUID> {

    List<Assessment> findByDeviceId(UUID deviceId);

    List<Assessment> findByTechnicianId(UUID technicianId);
}
