package com.example.collection.service;

import com.example.collection.entity.Collection;
import com.example.collection.repository.CollectionRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CollectionService {

    private static final List<String> VALID_STATUSES = List.of(
            "REQUESTED", "ASSIGNED", "PICKED_UP", "DELIVERED", "CANCELLED"
    );

    // Statuses where a collector must already be named
    private static final List<String> NEEDS_COLLECTOR = List.of(
            "ASSIGNED", "PICKED_UP", "DELIVERED"
    );

    private final CollectionRepo collectionRepo;
    private final RestTemplate restTemplate = new RestTemplate();

    public CollectionService(CollectionRepo collectionRepo) {
        this.collectionRepo = collectionRepo;
    }

    public Page<Collection> getAllCollections(int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return collectionRepo.findAll(pageable);
    }

    public Collection getCollectionById(Integer id) {
        return collectionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Collection not found with id: " + id));
    }

    public Page<Collection> searchByAddress(String address, int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return collectionRepo.findByAddressContainingIgnoreCase(address, pageable);
    }

    public Page<Collection> filterByStatus(String status, int page, int size, String sortBy, String dir) {
        validateStatus(status);
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return collectionRepo.findByStatus(status, pageable);
    }

    public Collection createCollection(Collection collection) {
        validateFields(collection);

        // A new pickup job always starts as REQUESTED, whatever the request says,
        // so nobody can skip the assign rule by creating a job that is already ASSIGNED.
        collection.setStatus("REQUESTED");
        collection.setCollectorUsername(null);

        Collection saved = collectionRepo.save(collection);

        tellPassport(saved.getDeviceId(), "COLLECTION_REQUESTED",
                "Pickup requested from " + saved.getAddress(),
                actorOrDefault(saved.getRequestedByUsername(), "user1"), "USER");
        tellDeviceService(saved.getDeviceId(), "AWAITING_COLLECTION");
        return saved;
    }

    public Collection updateCollection(Integer id, Collection updated) {
        Collection existing = getCollectionById(id);
        validateFields(updated);
        validateStatus(updated.getStatus());

        String oldStatus = existing.getStatus();
        String newStatus = updated.getStatus();

        checkCanAssign(oldStatus, newStatus);

        if (NEEDS_COLLECTOR.contains(newStatus)
                && (updated.getCollectorUsername() == null || updated.getCollectorUsername().isBlank())) {
            throw new IllegalArgumentException("collectorUsername is required when status is " + newStatus);
        }

        existing.setDeviceId(updated.getDeviceId());
        existing.setAddress(updated.getAddress());
        existing.setCollectorUsername(updated.getCollectorUsername());
        existing.setRequestedByUsername(updated.getRequestedByUsername());
        existing.setStatus(newStatus);

        Collection saved = collectionRepo.save(existing);

        // Delivered for checking: write the diary and move the device on to assessment
        if ("DELIVERED".equals(newStatus) && !"DELIVERED".equals(oldStatus)) {
            tellPassport(saved.getDeviceId(), "COLLECTION_COMPLETED",
                    "Collected from " + saved.getAddress() + " by " + saved.getCollectorUsername()
                            + " and delivered for checking",
                    saved.getCollectorUsername(), "COLLECTOR");
            tellDeviceService(saved.getDeviceId(), "IN_ASSESSMENT");
        }

        return saved;
    }

    public void deleteCollection(Integer id) {
        Collection existing = getCollectionById(id);
        collectionRepo.delete(existing);
    }

    // Business rule: only a REQUESTED job can be assigned to a collector.
    // (ASSIGNED -> ASSIGNED is allowed so a job can be edited without changing its status.)
    private void checkCanAssign(String oldStatus, String newStatus) {
        if ("ASSIGNED".equals(newStatus)
                && !"REQUESTED".equals(oldStatus)
                && !"ASSIGNED".equals(oldStatus)) {
            throw new IllegalArgumentException(
                    "Only a REQUESTED job can be assigned to a collector. Current status: " + oldStatus);
        }
    }

    private Pageable buildPageable(int page, int size, String sortBy, String dir) {
        Sort sort = "desc".equalsIgnoreCase(dir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }

    private void validateFields(Collection collection) {
        if (collection.getDeviceId() == null) {
            throw new IllegalArgumentException("deviceId is required");
        }
        if (collection.getAddress() == null || collection.getAddress().isBlank()) {
            throw new IllegalArgumentException("address is required");
        }
    }

    private void validateStatus(String status) {
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Invalid status. Allowed values: " + VALID_STATUSES);
        }
    }

    private String actorOrDefault(String username, String fallback) {
        return (username != null && !username.isBlank()) ? username : fallback;
    }

    private void tellPassport(Integer deviceId, String eventType, String description,
                              String actorUsername, String actorRole) {
        Map<String, Object> event = new HashMap<>();
        event.put("deviceId", deviceId);
        event.put("componentId", null);
        event.put("eventType", eventType);
        event.put("description", description);
        event.put("actorUsername", actorUsername);
        event.put("actorRole", actorRole);
        try {
            restTemplate.postForObject("http://localhost:8088/api/v1/passports/events", event, String.class);
        } catch (Exception e) {
            System.out.println("Passport service not reached: " + e.getMessage());
        }
    }

    private void tellDeviceService(Integer deviceId, String status) {
        String url = "http://localhost:8081/api/v1/devices/" + deviceId + "/status?status=" + status;
        try {
            restTemplate.exchange(url, HttpMethod.PATCH, null, String.class);
        } catch (Exception e) {
            System.out.println("Device service not reached: " + e.getMessage());
        }
    }
}
