
package com.circularloop.repair.controller;

import com.circularloop.repair.dto.repair.RepairJobCreateRequest;
import com.circularloop.repair.dto.repair.RepairJobResponse;
import com.circularloop.repair.dto.repair.RepairJobStatusUpdateRequest;
import com.circularloop.repair.service.RepairJobService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/repair/jobs")
public class RepairJobController {

    private final RepairJobService repairJobService;

    public RepairJobController(RepairJobService repairJobService) {
        this.repairJobService = repairJobService;
    }

    // Create repair job
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepairJobResponse createRepairJob(
            @Valid @RequestBody RepairJobCreateRequest request) {

        return repairJobService.createRepairJob(request);
    }

    // Get all repair jobs
    @GetMapping
    public List<RepairJobResponse> getAllRepairJobs() {
        return repairJobService.getAllRepairJobs();
    }

    // Get repair job by ID
    @GetMapping("/{id}")
    public RepairJobResponse getRepairJobById(
            @PathVariable UUID id) {

        return repairJobService.getRepairJobById(id);
    }

    // Update repair job status
    @PatchMapping("/{id}/status")
    public RepairJobResponse updateRepairStatus(
            @PathVariable UUID id,
            @Valid @RequestBody RepairJobStatusUpdateRequest request) {

        return repairJobService.updateRepairStatus(
                id,
                request.status(),
                request.workDone(),
                request.finalCondition()
        );
    }
}
