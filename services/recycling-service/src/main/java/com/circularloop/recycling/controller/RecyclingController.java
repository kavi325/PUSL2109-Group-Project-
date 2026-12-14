
package com.circularloop.recycling.controller;

import com.circularloop.recycling.entity.RecyclingRecord;
import com.circularloop.recycling.service.RecyclingService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recycling-records")
@CrossOrigin(origins = "*")
public class RecyclingController {

    private final RecyclingService recyclingService;

    public RecyclingController(RecyclingService recyclingService) {
        this.recyclingService = recyclingService;
    }

    @GetMapping
    public ResponseEntity<Page<RecyclingRecord>> getAllRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {

        return ResponseEntity.ok(
                recyclingService.getAllRecords(page, size, sortBy, dir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRecordById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(
                    recyclingService.getRecordById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createRecord(
            @RequestBody RecyclingRecord record) {
        try {
            RecyclingRecord created =
                    recyclingService.createRecord(record);

            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecord(
            @PathVariable Integer id,
            @RequestBody RecyclingRecord updatedRecord) {
        try {
            return ResponseEntity.ok(
                    recyclingService.updateRecord(id, updatedRecord));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().equals("Recycling record not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(e.getMessage());
            }

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable Integer id) {
        try {
            recyclingService.deleteRecord(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Page<RecyclingRecord>> searchByMaterial(
            @RequestParam String material,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {

        return ResponseEntity.ok(
                recyclingService.searchByMaterial(
                        material, page, size, sortBy, dir));
    }

    @GetMapping("/status")
    public ResponseEntity<Page<RecyclingRecord>> filterByStatus(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {

        return ResponseEntity.ok(
                recyclingService.filterByStatus(
                        name, page, size, sortBy, dir));
    }
}
