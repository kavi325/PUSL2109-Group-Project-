
package com.circularloop.repair.service;

import com.circularloop.repair.entity.Repair;
import com.circularloop.repair.repository.RepairRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RepairService {

    private final RepairRepo repairRepository;

    public RepairService(RepairRepo repairRepository) {
        this.repairRepository = repairRepository;
    }

    // Create a repair record
    public Repair createRepair(Repair repair) {
        return repairRepository.save(repair);
    }

    // Get all repairs with pagination and sorting
    public Page<Repair> getAllRepairs(
            int page, int size, String sortBy, String dir) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.fromString(dir), sortBy)
        );

        return repairRepository.findAll(pageable);
    }

    // Get repair by ID
    public Optional<Repair> getRepairById(Integer id) {
        return repairRepository.findById(id);
    }

    // Search repairs by problem
    public Page<Repair> searchByProblem(
            String problem, int page, int size,
            String sortBy, String dir) {

        Pageable pageable = PageRequest.of(
                page, size,
                Sort.by(Sort.Direction.fromString(dir), sortBy)
        );

        return repairRepository
                .findByProblemContainingIgnoreCase(problem, pageable);
    }

    // Filter repairs by status
    public Page<Repair> filterByStatus(
            String status, int page, int size,
            String sortBy, String dir) {

        Pageable pageable = PageRequest.of(
                page, size,
                Sort.by(Sort.Direction.fromString(dir), sortBy)
        );

        return repairRepository.findByStatus(status, pageable);
    }

    // Update a repair record
    public Repair updateRepair(Integer id, Repair updatedRepair) {

        Repair existingRepair = repairRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Repair record not found"));

        if ("COMPLETED".equals(updatedRepair.getStatus())
                && !"IN_REPAIR".equals(existingRepair.getStatus())) {

            throw new RuntimeException(
                    "Only repairs with IN_REPAIR status can be marked COMPLETED");
        }

        existingRepair.setDeviceId(updatedRepair.getDeviceId());
        existingRepair.setTechnicianUsername(
                updatedRepair.getTechnicianUsername());
        existingRepair.setProblem(updatedRepair.getProblem());
        existingRepair.setStatus(updatedRepair.getStatus());
        existingRepair.setRoutingDecision(
                updatedRepair.getRoutingDecision());

        return repairRepository.save(existingRepair);
    }

    // Delete a repair record
    public void deleteRepair(Integer id) {

        if (!repairRepository.existsById(id)) {
            throw new RuntimeException("Repair record not found");
        }

        repairRepository.deleteById(id);
    }
}
