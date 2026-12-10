package com.circularloop.repair.service;

import com.circularloop.repair.dto.assessment.AssessmentCreateRequest;
import com.circularloop.repair.dto.assessment.AssessmentResponse;
import com.circularloop.repair.model.Assessment;
import com.circularloop.repair.model.AssessmentDecision;
import com.circularloop.repair.model.Technician;
import com.circularloop.repair.repository.AssessmentRepository;
import com.circularloop.repair.repository.TechnicianRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final TechnicianRepository technicianRepository;

    public AssessmentService(
            AssessmentRepository assessmentRepository,
            TechnicianRepository technicianRepository) {

        this.assessmentRepository = assessmentRepository;
        this.technicianRepository = technicianRepository;
    }

    // Create a new device assessment
    public AssessmentResponse createAssessment(
            AssessmentCreateRequest request) {

        // Validate repair decision
        if (!request.repairable() &&
                (request.decision() == AssessmentDecision.REPAIR ||
                        request.decision() == AssessmentDecision.REFURBISH)) {

            throw new IllegalArgumentException(
                    "A non-repairable device cannot be repaired or refurbished"
            );
        }

        // Find the technician
        Technician technician = technicianRepository.findById(
                request.technicianId()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Technician not found"
        ));

        // Create assessment
        Assessment assessment = new Assessment();

        assessment.setDeviceId(request.deviceId());
        assessment.setTechnician(technician);
        assessment.setFaultsFound(request.faultsFound());
        assessment.setRepairable(request.repairable());
        assessment.setEstimatedCost(request.estimatedCost());
        assessment.setDecision(request.decision());

        Assessment savedAssessment =
                assessmentRepository.save(assessment);

        return mapToResponse(savedAssessment);
    }

    // Retrieve all assessments
    public List<AssessmentResponse> getAllAssessments() {

        return assessmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve assessment by ID
    public AssessmentResponse getAssessmentById(UUID id) {

        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assessment not found: " + id
                ));

        return mapToResponse(assessment);
    }

    // Retrieve assessments by device
    public List<AssessmentResponse> getAssessmentsByDevice(UUID deviceId) {

        return assessmentRepository.findByDeviceId(deviceId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Convert entity to response DTO
    private AssessmentResponse mapToResponse(Assessment assessment) {

        return new AssessmentResponse(
                assessment.getId(),
                assessment.getDeviceId(),
                assessment.getTechnician().getId(),
                assessment.getFaultsFound(),
                assessment.isRepairable(),
                assessment.getEstimatedCost(),
                assessment.getDecision(),
                assessment.getCreatedAt()
        );
    }
}
