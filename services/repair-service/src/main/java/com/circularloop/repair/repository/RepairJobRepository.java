package com.circularloop.repair.repository;

import com.circularloop.repair.model.RepairJob;
import com.circularloop.repair.model.RepairJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RepairJobRepository
        extends JpaRepository<RepairJob, UUID> {

    List<RepairJob> findByDeviceId(UUID deviceId);

    List<RepairJob> findByTechnicianId(UUID technicianId);

    List<RepairJob> findByStatus(RepairJobStatus status);
}
