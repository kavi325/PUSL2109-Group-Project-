package com.circularloop.repair.service;

import com.circularloop.repair.dto.technician.TechnicianCreateRequest;
import com.circularloop.repair.dto.technician.TechnicianResponse;
import com.circularloop.repair.model.Technician;
import com.circularloop.repair.repository.TechnicianRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TechnicianService {

    private final TechnicianRepository technicianRepository;

    public TechnicianService(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    // Register a new technician
    public TechnicianResponse createTechnician(TechnicianCreateRequest request) {

        if (technicianRepository.findByUserId(request.userId()).isPresent()) {
            throw new IllegalArgumentException(
                    "A technician with this user ID already exists"
            );
        }

        Technician technician = new Technician();

        technician.setUserId(request.userId());
        technician.setName(request.name());
        technician.setSkill(request.skill());

        Technician savedTechnician = technicianRepository.save(technician);

        return mapToResponse(savedTechnician);
    }

    // Get all technicians
    public List<TechnicianResponse> getAllTechnicians() {

        return technicianRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get technician by ID
    public TechnicianResponse getTechnicianById(UUID id) {

        Technician technician = technicianRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Technician not found: " + id
                ));

        return mapToResponse(technician);
    }

    // Convert Technician entity into response DTO
    private TechnicianResponse mapToResponse(Technician technician) {

        return new TechnicianResponse(
                technician.getId(),
                technician.getUserId(),
                technician.getName(),
                technician.getSkill(),
                technician.getCreatedAt()
        );
    }
}
