package com.circularloop.repair.service;

import com.circularloop.repair.dto.repair.RepairJobCreateRequest;
import com.circularloop.repair.dto.repair.RepairJobResponse;
import com.circularloop.repair.model.*;
import com.circularloop.repair.repository.AssessmentRepository;
import com.circularloop.repair.repository.RepairJobRepository;
import com.circularloop.repair.repository.TechnicianRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RepairJobService {

    private final RepairJobRepository repairJobRepository;
    private final AssessmentRepository assessmentRepository;
    private final TechnicianRepository technicianRepository;

    public RepairJobService(
            RepairJobRepository repairJobRepository,
            AssessmentRepository assessmentRepository,
            TechnicianRepository technicianRepository) {

        this.repairJobRepository = repairJobRepository;
        this.assessmentRepository = assessmentRepository;
        this.technicianRepository = technicianRepository;
    }

    // Create a repair job
    public RepairJobResponse createRepairJob(
            RepairJobCreateRequest request) {

        Assessment assessment = assessmentRepository
                .findById(request.assessmentId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assessment not found"
                ));

        if (!assessment.isRepairable() ||
                (assessment.getDecision() != AssessmentDecision.REPAIR &&
                        assessment.getDecision() != AssessmentDecision.REFURBISH)) {

            throw new IllegalArgumentException(
                    "This assessment is not eligible for a repair job"
            );
        }

        Technician technician = technicianRepository
                .findById(request.technicianId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Technician not found"
                ));

        RepairJob job = new RepairJob();

        job.setAssessment(assessment);
        job.setDeviceId(assessment.getDeviceId());
        job.setTechnician(technician);
        job.setStatus(RepairJobStatus.WAITING_FOR_CHECK);

        RepairJob savedJob = repairJobRepository.save(job);

        return mapToResponse(savedJob);
    }

    // Get all repair jobs
    @Transactional(readOnly = true)
    public List<RepairJobResponse> getAllRepairJobs() {

        return repairJobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get repair job by ID
    @Transactional(readOnly = true)
    public RepairJobResponse getRepairJobById(UUID id) {

        RepairJob job = repairJobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Repair job not found: " + id
                ));

        return mapToResponse(job);
    }

    // Update repair job status
    public RepairJobResponse updateRepairStatus(
            UUID id,
            RepairJobStatus newStatus,
            String workDone,
            FinalCondition finalCondition) {

        RepairJob job = repairJobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Repair job not found: " + id
                ));

        RepairJobStatus currentStatus = job.getStatus();

        // Validate status transitions
        boolean validTransition =
                (currentStatus == RepairJobStatus.WAITING_FOR_CHECK &&
                        newStatus == RepairJobStatus.CHECKED) ||

                        (currentStatus == RepairJobStatus.CHECKED &&
                                (newStatus == RepairJobStatus.IN_REPAIR ||
                                        newStatus == RepairJobStatus.CANNOT_BE_REPAIRED)) ||

                        (currentStatus == RepairJobStatus.IN_REPAIR &&
                                (newStatus == RepairJobStatus.COMPLETED ||
                                        newStatus == RepairJobStatus.CANNOT_BE_REPAIRED));

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid repair job status transition"
            );
        }

        if (newStatus == RepairJobStatus.IN_REPAIR &&
                job.getStartedAt() == null) {
            job.setStartedAt(Instant.now());
        }

        if (newStatus == RepairJobStatus.COMPLETED) {

            if (workDone == null || workDone.isBlank()) {
                throw new IllegalArgumentException(
                        "Work details are required to complete a repair"
                );
            }

            if (finalCondition == null) {
                throw new IllegalArgumentException(
                        "Final condition is required"
                );
            }

            job.setFinishedAt(Instant.now());
            job.setWorkDone(workDone);
            job.setFinalCondition(finalCondition);
        }

        if (newStatus == RepairJobStatus.CANNOT_BE_REPAIRED) {
            job.setFinishedAt(Instant.now());
            job.setWorkDone(workDone);
            job.setFinalCondition(finalCondition);
        }

        job.setStatus(newStatus);

        return mapToResponse(repairJobRepository.save(job));
    }

    // Convert entity to response DTO
    private RepairJobResponse mapToResponse(RepairJob job) {

        return new RepairJobResponse(
                job.getId(),
                job.getAssessment().getId(),
                job.getDeviceId(),
                job.getTechnician().getId(),
                job.getStatus(),
                job.getWorkDone(),
                job.getFinalCondition(),
                job.getStartedAt(),
                job.getFinishedAt()
        );
    }
}
