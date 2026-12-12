package com.circularloop.donation.service;

import com.circularloop.donation.dto.CreateListingRequest;
import com.circularloop.donation.dto.DonationListingResponse;
import com.circularloop.donation.dto.DonationRequestResponse;
import com.circularloop.donation.dto.RequestDeviceRequest;
import com.circularloop.donation.exception.DonationConflictException;
import com.circularloop.donation.exception.DonationNotFoundException;
import com.circularloop.donation.model.DonationListing;
import com.circularloop.donation.model.DonationListingStatus;
import com.circularloop.donation.model.DonationRequest;
import com.circularloop.donation.model.DonationRequestStatus;
import com.circularloop.donation.repository.DonationListingRepository;
import com.circularloop.donation.repository.DonationRequestRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestOperations;

@Service
public class DonationService {
    private static final Logger log = LoggerFactory.getLogger(DonationService.class);
    private static final String DEVICE_SERVICE = "http://localhost:8081";
    private static final String PASSPORT_SERVICE = "http://localhost:8088";

    private final DonationListingRepository listingRepository;
    private final DonationRequestRepository requestRepository;
    private final RestOperations restTemplate;

    public DonationService(DonationListingRepository listingRepository,
                           DonationRequestRepository requestRepository,
                           RestOperations restTemplate) {
        this.listingRepository = listingRepository;
        this.requestRepository = requestRepository;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public DonationListingResponse createListing(CreateListingRequest request) {
        validateDevice(request.deviceId());
        if (listingRepository.existsByDeviceIdAndStatusIn(
                request.deviceId(),
                List.of(DonationListingStatus.OPEN, DonationListingStatus.REQUESTED,
                        DonationListingStatus.APPROVED))) {
            throw new DonationConflictException("active donation listing already exists for this device");
        }
        DonationListing listing = new DonationListing();
        listing.setDeviceId(request.deviceId());
        listing.setDonorId(request.donorId());
        listing.setDescription(request.description());
        listing.setPickupArea(request.pickupArea());
        listing.setStatus(DonationListingStatus.OPEN);
        return toListingResponse(listingRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public List<DonationListingResponse> browseListings(String pickupArea) {
        List<DonationListing> listings = (pickupArea == null || pickupArea.isBlank())
                ? listingRepository.findByStatus(DonationListingStatus.OPEN)
                : listingRepository.findByStatusAndPickupAreaIgnoreCase(DonationListingStatus.OPEN, pickupArea.trim());
        return listings.stream().map(this::toListingResponse).toList();
    }

    @Transactional(readOnly = true)
    public DonationListingResponse getListing(UUID listingId) {
        return toListingResponse(getListingOrThrow(listingId));
    }

    @Transactional
    public DonationRequestResponse requestDevice(UUID listingId, RequestDeviceRequest request) {
        DonationListing listing = getListingOrThrow(listingId);
        if (listing.getStatus() != DonationListingStatus.OPEN
                && listing.getStatus() != DonationListingStatus.REQUESTED) {
            throw new DonationConflictException("already taken");
        }
        if (requestRepository.existsByListing_IdAndRequesterId(listingId, request.requesterId())) {
            throw new DonationConflictException("duplicate request");
        }
        DonationRequest donationRequest = new DonationRequest();
        donationRequest.setListing(listing);
        donationRequest.setRequesterId(request.requesterId());
        donationRequest.setMessage(request.message());
        donationRequest.setStatus(DonationRequestStatus.PENDING);
        DonationRequest saved = requestRepository.save(donationRequest);
        if (listing.getStatus() == DonationListingStatus.OPEN) {
            listing.setStatus(DonationListingStatus.REQUESTED);
            listingRepository.save(listing);
        }
        return toRequestResponse(saved);
    }

    @Transactional
    public DonationRequestResponse approveRequest(UUID listingId, UUID requestId, UUID donorId) {
        DonationListing listing = getListingOrThrow(listingId);
        if (!listing.getDonorId().equals(donorId)) {
            throw new DonationConflictException("only the donor can approve this request");
        }
        DonationRequest approved = getRequestOrThrow(listingId, requestId);
        if (listing.getStatus() == DonationListingStatus.HANDED_OVER
                || listing.getStatus() == DonationListingStatus.CANCELLED) {
            throw new DonationConflictException("already taken");
        }
        approved.setStatus(DonationRequestStatus.APPROVED);
        requestRepository.save(approved);
        for (DonationRequest pending : requestRepository.findByListing_IdAndStatus(
                listingId, DonationRequestStatus.PENDING)) {
            pending.setStatus(DonationRequestStatus.REJECTED);
            requestRepository.save(pending);
        }
        listing.setStatus(DonationListingStatus.APPROVED);
        listingRepository.save(listing);
        return toRequestResponse(approved);
    }

    @Transactional
    public DonationRequestResponse rejectRequest(UUID listingId, UUID requestId, UUID donorId) {
        DonationListing listing = getListingOrThrow(listingId);
        if (!listing.getDonorId().equals(donorId)) {
            throw new DonationConflictException("only the donor can reject this request");
        }
        DonationRequest rejected = getRequestOrThrow(listingId, requestId);
        rejected.setStatus(DonationRequestStatus.REJECTED);
        return toRequestResponse(requestRepository.save(rejected));
    }

    @Transactional
    public DonationListingResponse confirmHandover(UUID listingId) {
        DonationListing listing = getListingOrThrow(listingId);
        if (listing.getStatus() != DonationListingStatus.APPROVED) {
            throw new DonationConflictException("listing must be APPROVED before handover");
        }
        listing.setStatus(DonationListingStatus.HANDED_OVER);
        DonationListing saved = listingRepository.save(listing);

        try {
            restTemplate.postForEntity(
                    PASSPORT_SERVICE + "/api/passports/device/" + listing.getDeviceId() + "/events",
                    Map.of("eventType", "DONATION_TRANSFERRED",
                            "actorId", listing.getDonorId().toString(),
                            "description", "Device donated"),
                    Object.class);
        } catch (Exception ex) {
            log.warn("Could not append donation passport event for device {}", listing.getDeviceId(), ex);
        }
        try {
            restTemplate.exchange(
                    DEVICE_SERVICE + "/api/devices/" + listing.getDeviceId() + "/status",
                    HttpMethod.PATCH,
                    new HttpEntity<>(Map.of("status", "DONATED")),
                    Object.class);
        } catch (Exception ex) {
            log.warn("Could not update device {} to DONATED", listing.getDeviceId(), ex);
        }
        return toListingResponse(saved);
    }

    @Transactional
    public DonationListingResponse confirmHandover(UUID listingId, UUID donorId) {
        DonationListing listing = getListingOrThrow(listingId);
        if (!listing.getDonorId().equals(donorId)) {
            throw new DonationConflictException("only the donor can confirm handover");
        }
        return confirmHandover(listingId);
    }

    @Transactional
    public DonationListingResponse cancelListing(UUID listingId, UUID donorId) {
        DonationListing listing = getListingOrThrow(listingId);
        if (!listing.getDonorId().equals(donorId)) {
            throw new DonationConflictException("only the donor can cancel this listing");
        }
        if (listing.getStatus() == DonationListingStatus.HANDED_OVER) {
            throw new DonationConflictException("listing cannot be cancelled after handover");
        }
        if (listing.getStatus() == DonationListingStatus.CANCELLED) {
            throw new DonationConflictException("listing is already cancelled");
        }
        listing.setStatus(DonationListingStatus.CANCELLED);
        return toListingResponse(listingRepository.save(listing));
    }

    private void validateDevice(UUID deviceId) {
        try {
            var response = restTemplate.getForEntity(DEVICE_SERVICE + "/api/devices/" + deviceId, Object.class);
            if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new DonationNotFoundException("device not found");
            }
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new DonationNotFoundException("device not found");
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DonationNotFoundException("device not found");
        } catch (DonationNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Device Service is offline; allowing listing creation without remote validation");
        }
    }

    private DonationListing getListingOrThrow(UUID id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new DonationNotFoundException("donation listing not found"));
    }
    private DonationRequest getRequestOrThrow(UUID listingId, UUID requestId) {
        return requestRepository.findByIdAndListingId(requestId, listingId)
                .orElseThrow(() -> new DonationNotFoundException("donation request not found"));
    }
    private DonationListingResponse toListingResponse(DonationListing l) {
        return new DonationListingResponse(l.getId(), l.getDeviceId(), l.getDonorId(),
                l.getDescription(), l.getPickupArea(), l.getStatus(),
                l.getCreatedAt(), l.getUpdatedAt());
    }
    private DonationRequestResponse toRequestResponse(DonationRequest r) {
        return new DonationRequestResponse(r.getId(), r.getListing().getId(), r.getRequesterId(),
                r.getMessage(), r.getStatus(), r.getCreatedAt());
    }
}
