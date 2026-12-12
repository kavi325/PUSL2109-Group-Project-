
package com.circularloop.recycling.controller;

import com.circularloop.recycling.model.RecyclingRecord;
import com.circularloop.recycling.service.RecyclingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recycling-records")
@CrossOrigin(origins = "*")
public class RecyclingController {

    private final RecyclingService recyclingService;

    public RecyclingController(RecyclingService recyclingService) {
        this.recyclingService = recyclingService;
    }

    @GetMapping
    public ResponseEntity<List<RecyclingRecord>> getAllRecords() {
        return ResponseEntity.ok(recyclingService.getAllRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRecordById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(recyclingService.getRecordById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Recycling record not found");
        }
    }

    @PostMapping
    public ResponseEntity<RecyclingRecord> createRecord(
            @RequestBody RecyclingRecord record) {
        RecyclingRecord savedRecord = recyclingService.createRecord(record);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRecord);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecord(
            @PathVariable Integer id,
            @RequestBody RecyclingRecord record) {
        try {
            return ResponseEntity.ok(
                    recyclingService.updateRecord(id, record));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Recycling record not found");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable Integer id) {
        try {
            recyclingService.deleteRecord(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Recycling record not found");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecyclingRecord>> searchByMaterial(
            @RequestParam String material) {
        return ResponseEntity.ok(
                recyclingService.searchByMaterial(material));
    }

    @GetMapping("/status")
    public ResponseEntity<List<RecyclingRecord>> filterByStatus(
            @RequestParam String name) {
        return ResponseEntity.ok(
                recyclingService.filterByStatus(name));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Integer id,
            @RequestParam String status) {
        try {
            return ResponseEntity.ok(
                    recyclingService.updateStatus(id, status));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
