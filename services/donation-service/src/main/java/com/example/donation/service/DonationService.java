package com.example.donation.service;

import com.example.donation.entity.Donation;
import com.example.donation.repository.DonationRepo;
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
public class DonationService {

    private static final List<String> VALID_STATUSES = List.of(
            "OPEN", "REQUESTED", "APPROVED", "HANDED_OVER", "CANCELLED"
    );

    private final DonationRepo donationRepo;
    private final RestTemplate restTemplate = new RestTemplate();

    public DonationService(DonationRepo donationRepo) {
        this.donationRepo = donationRepo;
    }

    public Page<Donation> getAllDonations(int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return donationRepo.findAll(pageable);
    }

    public Donation getDonationById(Integer id) {
        return donationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found with id: " + id));
    }

    public Page<Donation> searchByTitle(String title, int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return donationRepo.findByTitleContainingIgnoreCase(title, pageable);
    }

    public Page<Donation> filterByStatus(String status, int page, int size, String sortBy, String dir) {
        validateStatus(status);
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return donationRepo.findByStatus(status, pageable);
    }

    public Donation createDonation(Donation donation) {
        validateFields(donation);
        if (donation.getStatus() == null || donation.getStatus().isBlank()) {
            donation.setStatus("OPEN");
        } else {
            validateStatus(donation.getStatus());
        }

        Donation saved = donationRepo.save(donation);
        String actor = saved.getPosterUsername() != null && !saved.getPosterUsername().isBlank()
                ? saved.getPosterUsername()
                : saved.getRequestedByUsername() != null && !saved.getRequestedByUsername().isBlank()
                ? saved.getRequestedByUsername() : "donor1";
        tellPassport(saved.getDeviceId(), "DONATION_LISTED",
                "Donation listed: " + saved.getTitle(), actor, "USER");
        return saved;
    }

    public Donation updateDonation(Integer id, Donation updated) {
        Donation existing = getDonationById(id);
        validateFields(updated);
        validateStatus(updated.getStatus());

        String oldStatus = existing.getStatus();
        String newStatus = updated.getStatus();

        // Business rule: only an OPEN or REQUESTED donation can be approved
        if ("APPROVED".equals(newStatus)
                && !"OPEN".equals(oldStatus)
                && !"REQUESTED".equals(oldStatus)
                && !"APPROVED".equals(oldStatus)) {
            throw new IllegalArgumentException(
                    "Only an OPEN or REQUESTED donation can be approved. Current status: " + oldStatus);
        }

        existing.setDeviceId(updated.getDeviceId());
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setStatus(newStatus);
        existing.setRequestedByUsername(updated.getRequestedByUsername());
        existing.setPosterUsername(updated.getPosterUsername());
        existing.setContactEmail(updated.getContactEmail());
        existing.setCity(updated.getCity());
        existing.setArea(updated.getArea());
        existing.setImageUrl(updated.getImageUrl());

        Donation saved = donationRepo.save(existing);

        if ("HANDED_OVER".equals(newStatus) && !"HANDED_OVER".equals(oldStatus)) {
            String actor = (saved.getRequestedByUsername() != null && !saved.getRequestedByUsername().isBlank())
                    ? saved.getRequestedByUsername() : "donor1";
            tellPassport(saved.getDeviceId(), "DONATION_TRANSFERRED",
                    "Donation handed over: " + saved.getTitle(), actor, "USER");
            tellDeviceService(saved.getDeviceId(), "DONATED");
        }

        return saved;
    }

    public void deleteDonation(Integer id) {
        Donation existing = getDonationById(id);
        donationRepo.delete(existing);
    }

    private Pageable buildPageable(int page, int size, String sortBy, String dir) {
        Sort sort = "desc".equalsIgnoreCase(dir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }

    private void validateFields(Donation donation) {
        if (donation.getDeviceId() == null) {
            throw new IllegalArgumentException("deviceId is required");
        }
        if (donation.getTitle() == null || donation.getTitle().isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (donation.getDescription() == null || donation.getDescription().isBlank()) {
            throw new IllegalArgumentException("description is required");
        }
    }

    private void validateStatus(String status) {
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Invalid status. Allowed values: " + VALID_STATUSES);
        }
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
