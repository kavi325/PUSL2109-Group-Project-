
package com.circularloop.recycling.controller;

import com.circularloop.recycling.model.RecyclingRecord;
import com.circularloop.recycling.model.MaterialResult;
import com.circularloop.recycling.service.RecyclingService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/recycling")
@CrossOrigin(origins = "*")
public class RecyclingController {

    private final RecyclingService recyclingService;

    public RecyclingController(RecyclingService recyclingService) {
        this.recyclingService = recyclingService;
    }

    // 1. Accept a device for recycling
    @PostMapping("/accept")
    public ResponseEntity<RecyclingRecord> acceptDevice(
            @RequestBody Map<String, String> request) {

        UUID deviceId = UUID.fromString(request.get("deviceId"));
        UUID facilityId = UUID.fromString(request.get("facilityId"));
        String notes = request.get("notes");

        RecyclingRecord record = recyclingService.acceptDevice(
                deviceId, facilityId, notes);

        return ResponseEntity.status(HttpStatus.CREATED).body(record);
    }

    // 2. Get and filter recycling records
    @GetMapping
    public ResponseEntity<List<RecyclingRecord>> getRecords(
            @RequestParam(required = false) UUID facilityId,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                recyclingService.filterRecords(facilityId, status));
    }

    // 3. Get one recycling record
    @GetMapping("/{recordId}")
    public ResponseEntity<RecyclingRecord> getRecord(
            @PathVariable UUID recordId) {

        return ResponseEntity.ok(
                recyclingService.getRecord(recordId));
    }

    // 4. Record recovered materials
    @PostMapping("/{recordId}/materials")
    public ResponseEntity<MaterialResult> recordMaterial(
            @PathVariable UUID recordId,
            @RequestBody Map<String, String> request) {

        MaterialResult result = recyclingService.recordMaterial(
                recordId,
                request.get("material"),
                new BigDecimal(request.get("receivedKg")),
                new BigDecimal(request.get("recoveredKg")),
                request.get("authorisedHandler")
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // 5. Complete recycling
    @PostMapping("/{recordId}/complete")
    public ResponseEntity<RecyclingRecord> completeRecycling(
            @PathVariable UUID recordId) {

        return ResponseEntity.ok(
                recyclingService.completeRecycling(recordId));
    }

    // 6. Facility recycling history
    @GetMapping("/facility/{facilityId}/history")
    public ResponseEntity<List<RecyclingRecord>> getFacilityHistory(
            @PathVariable UUID facilityId) {

        return ResponseEntity.ok(
                recyclingService.getFacilityHistory(facilityId));
    }
}
