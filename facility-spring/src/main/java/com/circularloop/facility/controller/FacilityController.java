package com.circularloop.facility.controller;

import com.circularloop.facility.dto.FacilityRequest;
import com.circularloop.facility.model.Facility;
import com.circularloop.facility.security.Auth;
import com.circularloop.facility.security.AuthUser;
import com.circularloop.facility.service.FacilityService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService service;

    public FacilityController(FacilityService service) {
        this.service = service;
    }

    // GET /api/facilities?type=&area=&accepts=&q=&page=&limit=   (everyone - verified only)
    @GetMapping
    public Map<String, Object> list(HttpServletRequest req,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) String area,
                                    @RequestParam(required = false) String accepts,
                                    @RequestParam(required = false) String q,
                                    @RequestParam(required = false) String verified,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "20") int limit) {
        return service.list(Auth.user(req), type, area, accepts, q, verified, page, limit);
    }

    // GET /api/facilities/pending   (admin)
    @GetMapping("/pending")
    public List<Facility> pending(HttpServletRequest req) {
        Auth.require(req, "admin");
        return service.pending();
    }

    // GET /api/facilities/mine   (facility, admin)
    @GetMapping("/mine")
    public List<Facility> mine(HttpServletRequest req) {
        AuthUser u = Auth.require(req, "facility", "admin");
        return service.mine(u);
    }

    // GET /api/facilities/{id}   (everyone - verified only)
    @GetMapping("/{id}")
    public Facility one(HttpServletRequest req, @PathVariable Long id) {
        return service.get(Auth.user(req), id);
    }

    // POST /api/facilities   (facility, admin) - starts unverified
    @PostMapping
    public ResponseEntity<Facility> create(HttpServletRequest req, @RequestBody FacilityRequest body) {
        AuthUser u = Auth.require(req, "facility", "admin");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(u, body));
    }

    // PUT /api/facilities/{id}   (owner or admin)
    @PutMapping("/{id}")
    public Facility update(HttpServletRequest req, @PathVariable Long id, @RequestBody FacilityRequest body) {
        AuthUser u = Auth.require(req, "facility", "admin");
        return service.update(u, id, body);
    }

    // PATCH /api/facilities/{id}/verify   (admin)
    @PatchMapping("/{id}/verify")
    public Facility verify(HttpServletRequest req, @PathVariable Long id) {
        AuthUser u = Auth.require(req, "admin");
        return service.verify(u, id);
    }

    // PATCH /api/facilities/{id}/unverify   (admin)
    @PatchMapping("/{id}/unverify")
    public Facility unverify(HttpServletRequest req, @PathVariable Long id) {
        Auth.require(req, "admin");
        return service.unverify(id);
    }

    // DELETE /api/facilities/{id}   (admin)
    @DeleteMapping("/{id}")
    public Map<String, String> delete(HttpServletRequest req, @PathVariable Long id) {
        Auth.require(req, "admin");
        service.delete(id);
        return Map.of("message", "Facility deleted");
    }
}
