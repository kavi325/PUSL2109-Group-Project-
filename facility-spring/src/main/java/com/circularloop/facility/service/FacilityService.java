package com.circularloop.facility.service;

import com.circularloop.facility.dto.FacilityRequest;
import com.circularloop.facility.exception.ApiException;
import com.circularloop.facility.model.Facility;
import com.circularloop.facility.repository.FacilityRepository;
import com.circularloop.facility.security.AuthUser;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class FacilityService {

    public static final Set<String> TYPES =
            Set.of("collection_point", "repair_shop", "recovery_centre", "recycling_facility");
    public static final Set<String> DEVICES = Set.of("phone", "laptop", "tablet", "battery", "other");

    private final FacilityRepository repo;

    public FacilityService(FacilityRepository repo) {
        this.repo = repo;
    }

    // ---------- READ ----------

    public Map<String, Object> list(AuthUser user, String type, String area, String accepts, String q,
                                    String verifiedParam, int page, int limit) {
        boolean admin = user != null && user.isAdmin();
        int p = Math.max(page, 1);
        int l = Math.min(Math.max(limit, 1), 100);

        Specification<Facility> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (admin && "all".equals(verifiedParam)) {
                // admin sees everything
            } else if (admin && "false".equals(verifiedParam)) {
                ps.add(cb.isFalse(root.get("verified")));
            } else {
                ps.add(cb.isTrue(root.get("verified")));   // the public only ever sees verified places
            }
            if (notBlank(type)) ps.add(cb.equal(root.get("type"), type.trim()));
            if (notBlank(area)) ps.add(cb.like(cb.lower(root.get("area")), "%" + area.trim().toLowerCase() + "%"));
            if (notBlank(accepts)) ps.add(cb.isMember(accepts.trim().toLowerCase(), root.<Set<String>>get("accepts")));
            if (notBlank(q)) {
                String like = "%" + q.trim().toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("address")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Page<Facility> result = repo.findAll(spec, PageRequest.of(p - 1, l, Sort.by("name")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", result.getTotalElements());
        out.put("page", p);
        out.put("pages", result.getTotalPages());
        out.put("items", result.getContent());
        return out;
    }

    public Facility get(AuthUser user, Long id) {
        Facility f = repo.findById(id).orElseThrow(() -> new ApiException(404, "Facility not found"));
        boolean canSee = f.isVerified()
                || (user != null && (user.isAdmin() || f.getCreatedBy().equals(user.id())));
        if (!canSee) throw new ApiException(404, "Facility not found");
        return f;
    }

    public List<Facility> pending() {
        return repo.findByVerifiedFalseOrderByCreatedAtAsc();
    }

    public List<Facility> mine(AuthUser user) {
        return repo.findByCreatedByOrderByCreatedAtDesc(user.id());
    }

    // ---------- WRITE ----------

    public Facility create(AuthUser user, FacilityRequest r) {
        validate(r, true);
        Facility f = new Facility();
        apply(f, r);
        f.setVerified(false);                 // always starts unverified
        f.setCreatedBy(user.id());
        return repo.save(f);
    }

    public Facility update(AuthUser user, Long id, FacilityRequest r) {
        Facility f = repo.findById(id).orElseThrow(() -> new ApiException(404, "Facility not found"));
        if (!user.isAdmin() && !f.getCreatedBy().equals(user.id())) {
            throw new ApiException(403, "You can only edit your own facility.");
        }
        validate(r, false);
        apply(f, r);
        return repo.save(f);
    }

    public Facility verify(AuthUser admin, Long id) {
        Facility f = repo.findById(id).orElseThrow(() -> new ApiException(404, "Facility not found"));
        f.setVerified(true);
        f.setVerifiedBy(admin.id());
        f.setVerifiedAt(Instant.now());
        return repo.save(f);
    }

    public Facility unverify(Long id) {
        Facility f = repo.findById(id).orElseThrow(() -> new ApiException(404, "Facility not found"));
        f.setVerified(false);
        f.setVerifiedBy(null);
        f.setVerifiedAt(null);
        return repo.save(f);
    }

    public void delete(Long id) {
        Facility f = repo.findById(id).orElseThrow(() -> new ApiException(404, "Facility not found"));
        repo.delete(f);
    }

    // ---------- helpers ----------

    private void validate(FacilityRequest r, boolean creating) {
        List<String> errors = new ArrayList<>();
        if (creating) {
            if (!notBlank(r.name())) errors.add("name is required");
            if (!notBlank(r.type())) errors.add("type is required");
            if (!notBlank(r.address())) errors.add("address is required");
            if (!notBlank(r.area())) errors.add("area is required");
        }
        if (notBlank(r.type()) && !TYPES.contains(r.type().trim())) {
            errors.add("type must be one of: " + String.join(", ", TYPES));
        }
        if (r.name() != null && r.name().length() > 120) errors.add("name is too long (max 120)");
        if (r.address() != null && r.address().length() > 250) errors.add("address is too long (max 250)");
        if (r.area() != null && r.area().length() > 80) errors.add("area is too long (max 80)");
        if (r.description() != null && r.description().length() > 500) errors.add("description is too long (max 500)");
        if (notBlank(r.email()) && !r.email().trim().matches("^\\S+@\\S+\\.\\S+$")) errors.add("email is not valid");
        if (r.accepts() != null) {
            List<String> bad = new ArrayList<>();
            for (String a : toSet(r.accepts())) if (!DEVICES.contains(a.toLowerCase())) bad.add(a);
            if (!bad.isEmpty()) {
                errors.add("accepts has unknown device types: " + String.join(", ", bad)
                        + " (allowed: " + String.join(", ", DEVICES) + ")");
            }
        }
        if (!errors.isEmpty()) throw new ApiException(400, "Please fix these problems", errors);
    }

    /** Copies only the allowed fields. Never touches "verified". */
    private void apply(Facility f, FacilityRequest r) {
        if (r.name() != null) f.setName(r.name().trim());
        if (r.type() != null) f.setType(r.type().trim());
        if (r.address() != null) f.setAddress(r.address().trim());
        if (r.area() != null) f.setArea(r.area().trim());
        if (r.phone() != null) f.setPhone(r.phone().trim());
        if (r.email() != null) f.setEmail(r.email().trim().toLowerCase());
        if (r.openingHours() != null) f.setOpeningHours(r.openingHours().trim());
        if (r.description() != null) f.setDescription(r.description().trim());
        if (r.accepts() != null) {
            Set<String> lower = new LinkedHashSet<>();
            for (String a : toSet(r.accepts())) lower.add(a.toLowerCase());
            f.setAccepts(lower);
        }
        if (r.offers() != null) f.setOffers(toSet(r.offers()));
    }

    private static Set<String> toSet(Object o) {
        Set<String> out = new LinkedHashSet<>();
        if (o instanceof Collection<?> c) {
            for (Object x : c) if (x != null && !x.toString().isBlank()) out.add(x.toString().trim());
        } else if (o instanceof String s) {
            for (String part : s.split(",")) if (!part.isBlank()) out.add(part.trim());
        }
        return out;
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
