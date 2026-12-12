package com.circularloop.donation.controller;

import com.circularloop.donation.dto.ActorRequest;
import com.circularloop.donation.dto.CreateListingRequest;
import com.circularloop.donation.dto.DonationListingResponse;
import com.circularloop.donation.dto.DonationRequestResponse;
import com.circularloop.donation.dto.RequestDeviceRequest;
import com.circularloop.donation.service.DonationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/donations")
public class DonationController {
    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonationListingResponse createListing(@Valid @RequestBody CreateListingRequest request) {
        return donationService.createListing(request);
    }

    @GetMapping
    public List<DonationListingResponse> browseListings(
            @RequestParam(required = false) String pickupArea) {
        return donationService.browseListings(pickupArea);
    }

    @GetMapping("/{listingId}")
    public DonationListingResponse getListing(@PathVariable UUID listingId) {
        return donationService.getListing(listingId);
    }

    @PostMapping("/{listingId}/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public DonationRequestResponse requestDevice(
            @PathVariable UUID listingId,
            @Valid @RequestBody RequestDeviceRequest request) {
        return donationService.requestDevice(listingId, request);
    }

    @PostMapping("/{listingId}/requests/{requestId}/approve")
    public DonationRequestResponse approveRequest(
            @PathVariable UUID listingId,
            @PathVariable UUID requestId,
            @Valid @RequestBody ActorRequest request) {
        return donationService.approveRequest(listingId, requestId, request.actorId());
    }

    @PostMapping("/{listingId}/requests/{requestId}/reject")
    public DonationRequestResponse rejectRequest(
            @PathVariable UUID listingId,
            @PathVariable UUID requestId,
            @Valid @RequestBody ActorRequest request) {
        return donationService.rejectRequest(listingId, requestId, request.actorId());
    }

    @PostMapping("/{listingId}/handover")
    public DonationListingResponse confirmHandover(
            @PathVariable UUID listingId,
            @RequestBody(required = false) ActorRequest request) {
        return request == null
                ? donationService.confirmHandover(listingId)
                : donationService.confirmHandover(listingId, request.actorId());
    }

    @PostMapping("/{listingId}/cancel")
    public DonationListingResponse cancelListing(
            @PathVariable UUID listingId,
            @Valid @RequestBody ActorRequest request) {
        return donationService.cancelListing(listingId, request.actorId());
    }
}
