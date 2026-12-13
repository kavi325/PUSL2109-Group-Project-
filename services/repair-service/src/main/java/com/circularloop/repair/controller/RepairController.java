
package com.circularloop.repair.controller;

import com.circularloop.repair.entity.Repair;
import com.circularloop.repair.service.RepairService;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/repairs")
public class RepairController {

    private final RepairService repairService;

    public RepairController(RepairService repairService) {
        this.repairService = repairService;
    }

    // GET all repairs with pagination and sorting
    @GetMapping
    public ResponseEntity<Page<Repair>> getAllRepairs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {

        return ResponseEntity.ok(
                repairService.getAllRepairs(page, size, sortBy, dir));
    }

    // GET repair by ID
    @GetMapping("/{id}")
    public ResponseEntity<Repair> getRepairById(
            @PathVariable Integer id) {

        Optional<Repair> repair = repairService.getRepairById(id);

        if (repair.isPresent()) {
            return ResponseEntity.ok(repair.get());
        }

        return ResponseEntity.notFound().build();
    }

    // POST create repair
    @PostMapping
    public ResponseEntity<Repair> createRepair(
            @RequestBody Repair repair) {

        if (repair.getDeviceId() == null
                || repair.getProblem() == null
                || repair.getProblem().isBlank()
                || repair.getTechnicianUsername() == null
                || repair.getTechnicianUsername().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201)
                .body(repairService.createRepair(repair));
    }

    // PUT update repair
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRepair(
            @PathVariable Integer id,
            @RequestBody Repair repair) {

        try {
            return ResponseEntity.ok(
                    repairService.updateRepair(id, repair));

        } catch (RuntimeException e) {

            if ("Repair record not found".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE repair
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRepair(
            @PathVariable Integer id) {

        try {
            repairService.deleteRepair(id);
            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // SEARCH repairs by problem
    @GetMapping("/search")
    public ResponseEntity<Page<Repair>> searchByProblem(
            @RequestParam String problem,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {

        return ResponseEntity.ok(
                repairService.searchByProblem(
                        problem, page, size, sortBy, dir));
    }

    // FILTER repairs by status
    @GetMapping("/status")
    public ResponseEntity<Page<Repair>> filterByStatus(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {

        return ResponseEntity.ok(
                repairService.filterByStatus(
                        name, page, size, sortBy, dir));
    }
}
