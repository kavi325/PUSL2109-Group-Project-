
package com.circularloop.repair.controller;

import com.circularloop.repair.dto.assessment.AssessmentCreateRequest;
import com.circularloop.repair.dto.assessment.AssessmentResponse;
import com.circularloop.repair.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/repair/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentResponse createAssessment(
            @Valid @RequestBody AssessmentCreateRequest request) {
        return assessmentService.createAssessment(request);
    }

    @GetMapping
    public List<AssessmentResponse> getAllAssessments() {
        return assessmentService.getAllAssessments();
    }

    @GetMapping("/{id}")
    public AssessmentResponse getAssessmentById(@PathVariable UUID id) {
        return assessmentService.getAssessmentById(id);
    }

    @GetMapping("/device/{deviceId}")
    public List<AssessmentResponse> getAssessmentsByDevice(
            @PathVariable UUID deviceId) {
        return assessmentService.getAssessmentsByDevice(deviceId);
    }
}
