package com.circularloop.facility.controller;

import com.circularloop.facility.repository.FacilityRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Person 10's system health screen can call GET /health on this service. */
@RestController
public class HealthController {

    private final FacilityRepository repo;

    public HealthController(FacilityRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("service", "facilities");
        m.put("status", "running");
        try {
            repo.count();
            m.put("database", "connected");
        } catch (Exception e) {
            m.put("database", "disconnected");
        }
        return m;
    }
}
