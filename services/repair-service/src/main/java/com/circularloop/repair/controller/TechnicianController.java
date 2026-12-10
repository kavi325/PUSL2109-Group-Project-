
package com.circularloop.repair.controller;

import com.circularloop.repair.dto.technician.TechnicianCreateRequest;
import com.circularloop.repair.dto.technician.TechnicianResponse;
import com.circularloop.repair.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/repair/technicians")
public class TechnicianController {

    private final TechnicianService technicianService;

    public TechnicianController(TechnicianService technicianService) {
        this.technicianService = technicianService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TechnicianResponse createTechnician(
            @Valid @RequestBody TechnicianCreateRequest request) {
        return technicianService.createTechnician(request);
    }

    @GetMapping
    public List<TechnicianResponse> getAllTechnicians() {
        return technicianService.getAllTechnicians();
    }

    @GetMapping("/{id}")
    public TechnicianResponse getTechnicianById(@PathVariable UUID id) {
        return technicianService.getTechnicianById(id);
    }
}
