package com.example.facility.service;

import com.example.facility.entity.Facility;
import com.example.facility.repository.FacilityRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacilityService {

    // Values come from docs/shared-vocabulary.md
    private static final List<String> VALID_STATUSES = List.of(
            "PENDING", "VERIFIED", "REJECTED"
    );

    private static final List<String> VALID_TYPES = List.of(
            "COLLECTION_POINT", "REPAIR_SHOP", "RECOVERY_CENTRE", "RECYCLING_FACILITY"
    );

    private final FacilityRepo facilityRepo;

    public FacilityService(FacilityRepo facilityRepo) {
        this.facilityRepo = facilityRepo;
    }

    public Page<Facility> getAllFacilities(int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return facilityRepo.findAll(pageable);
    }

    public Facility getFacilityById(Integer id) {
        return facilityRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Facility not found with id: " + id));
    }

    public Page<Facility> searchByName(String name, int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return facilityRepo.findByNameContainingIgnoreCase(name, pageable);
    }

    public Page<Facility> filterByStatus(String status, int page, int size, String sortBy, String dir) {
        validateStatus(status);
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return facilityRepo.findByVerificationStatus(status, pageable);
    }

    public Facility createFacility(Facility facility) {
        validateFields(facility);
        // A new facility always starts as PENDING: only an admin verifies it later
        facility.setId(null);
        facility.setVerificationStatus("PENDING");
        return facilityRepo.save(facility);
    }

    public Facility updateFacility(Integer id, Facility updated) {
        Facility existing = getFacilityById(id);
        validateFields(updated);

        String oldStatus = existing.getVerificationStatus();
        String newStatus = updated.getVerificationStatus();
        if (newStatus == null || newStatus.isBlank()) {
            newStatus = oldStatus;
        }
        validateStatus(newStatus);

        // Business rule: only a PENDING facility can be marked VERIFIED
        if ("VERIFIED".equals(newStatus)
                && !"PENDING".equals(oldStatus)
                && !"VERIFIED".equals(oldStatus)) {
            throw new IllegalArgumentException(
                    "Only a PENDING facility can be verified. Current status: " + oldStatus);
        }

        existing.setName(updated.getName());
        existing.setCity(updated.getCity());
        existing.setType(updated.getType());
        existing.setContactEmail(updated.getContactEmail());
        existing.setPosterUsername(updated.getPosterUsername());
        existing.setArea(updated.getArea());
        existing.setVerificationStatus(newStatus);
        return facilityRepo.save(existing);
    }

    public void deleteFacility(Integer id) {
        Facility existing = getFacilityById(id);
        facilityRepo.delete(existing);
    }

    private Pageable buildPageable(int page, int size, String sortBy, String dir) {
        Sort sort = "desc".equalsIgnoreCase(dir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }

    private void validateFields(Facility facility) {
        if (facility.getName() == null || facility.getName().isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (facility.getCity() == null || facility.getCity().isBlank()) {
            throw new IllegalArgumentException("city is required");
        }
        if (facility.getType() == null || !VALID_TYPES.contains(facility.getType())) {
            throw new IllegalArgumentException("Invalid type. Allowed values: " + VALID_TYPES);
        }
        if (facility.getContactEmail() == null || !facility.getContactEmail().contains("@")) {
            throw new IllegalArgumentException("a valid contactEmail is required");
        }
        if (facility.getPosterUsername() == null || facility.getPosterUsername().isBlank()) {
            throw new IllegalArgumentException("posterUsername is required");
        }
        if (facility.getArea() == null || facility.getArea().isBlank()) {
            throw new IllegalArgumentException("area is required");
        }
    }

    private void validateStatus(String status) {
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Invalid status. Allowed values: " + VALID_STATUSES);
        }
    }
}
