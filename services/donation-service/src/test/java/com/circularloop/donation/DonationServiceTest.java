package com.circularloop.donation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.circularloop.donation.dto.CreateListingRequest;
import com.circularloop.donation.dto.DonationListingResponse;
import com.circularloop.donation.dto.DonationRequestResponse;
import com.circularloop.donation.dto.RequestDeviceRequest;
import com.circularloop.donation.exception.DonationConflictException;
import com.circularloop.donation.model.DonationListing;
import com.circularloop.donation.model.DonationListingStatus;
import com.circularloop.donation.model.DonationRequest;
import com.circularloop.donation.model.DonationRequestStatus;
import com.circularloop.donation.repository.DonationListingRepository;
import com.circularloop.donation.repository.DonationRequestRepository;
import com.circularloop.donation.service.DonationService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestOperations;

@ExtendWith(MockitoExtension.class)
class DonationServiceTest {
    @Mock DonationListingRepository listingRepository;
    @Mock DonationRequestRepository requestRepository;
    @Mock RestOperations restTemplate;
    DonationService service;

    @BeforeEach
    void setUp() {
        service = new DonationService(listingRepository, requestRepository, restTemplate);
    }

    @Test
    void createsListingForExistingDevice() {
        UUID deviceId = UUID.randomUUID();
        UUID donorId = UUID.randomUUID();
        when(restTemplate.getForEntity(any(String.class), any(Class.class)))
                .thenReturn(new ResponseEntity<>(HttpStatus.OK));
        when(listingRepository.existsByDeviceIdAndStatusIn(any(), any())).thenReturn(false);
        when(listingRepository.save(any(DonationListing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DonationListingResponse response = service.createListing(
                new CreateListingRequest(deviceId, donorId, "Working phone", "Negombo"));

        assertEquals(deviceId, response.deviceId());
        assertEquals(DonationListingStatus.OPEN, response.status());
    }

    @Test
    void duplicateActiveListingReturnsConflict() {
        UUID deviceId = UUID.randomUUID();
        when(restTemplate.getForEntity(any(String.class), any(Class.class)))
                .thenReturn(new ResponseEntity<>(HttpStatus.OK));
        when(listingRepository.existsByDeviceIdAndStatusIn(any(), any())).thenReturn(true);

        assertThrows(DonationConflictException.class, () ->
                service.createListing(new CreateListingRequest(
                        deviceId, UUID.randomUUID(), "Duplicate", "Colombo")));
    }

    @Test
    void alreadyTakenRequestReturnsConflict() {
        UUID listingId = UUID.randomUUID();
        DonationListing listing = listing();
        listing.setId(listingId);
        listing.setStatus(DonationListingStatus.APPROVED);
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));

        assertThrows(DonationConflictException.class, () ->
                service.requestDevice(listingId,
                        new RequestDeviceRequest(UUID.randomUUID(), "Please give it to me")));
    }

    @Test
    void duplicateRequestReturnsConflict() {
        UUID listingId = UUID.randomUUID();
        DonationListing listing = listing();
        listing.setId(listingId);
        UUID requesterId = UUID.randomUUID();
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
        when(requestRepository.existsByListing_IdAndRequesterId(listingId, requesterId)).thenReturn(true);

        assertThrows(DonationConflictException.class, () ->
                service.requestDevice(listingId,
                        new RequestDeviceRequest(requesterId, "Second request")));
    }

    @Test
    void approvalSetsRequestAndListingApprovedAndRejectsOthers() {
        UUID listingId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        UUID donorId = UUID.randomUUID();
        DonationListing listing = listing();
        listing.setId(listingId);
        listing.setDonorId(donorId);
        DonationRequest approved = request(listing, requestId);

        DonationRequest other = request(listing, UUID.randomUUID());
        other.setStatus(DonationRequestStatus.PENDING);

        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
        when(requestRepository.findByIdAndListingId(requestId, listingId)).thenReturn(Optional.of(approved));
        when(requestRepository.findByListing_IdAndStatus(listingId, DonationRequestStatus.PENDING))
                .thenReturn(List.of(other));
        when(requestRepository.save(any(DonationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(listingRepository.save(any(DonationListing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DonationRequestResponse response =
                service.approveRequest(listingId, requestId, donorId);

        assertEquals(DonationRequestStatus.APPROVED, response.status());
        assertEquals(DonationListingStatus.APPROVED, listing.getStatus());
        assertEquals(DonationRequestStatus.REJECTED, other.getStatus());
    }

    @Test
    void rejectRequestFindsRequestByListingAndRequestId() {
        UUID listingId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        UUID donorId = UUID.randomUUID();
        DonationListing listing = listing();
        listing.setId(listingId);
        listing.setDonorId(donorId);
        DonationRequest rejected = request(listing, requestId);

        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
        when(requestRepository.findByIdAndListingId(requestId, listingId))
                .thenReturn(Optional.of(rejected));
        when(requestRepository.save(any(DonationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DonationRequestResponse response =
                service.rejectRequest(listingId, requestId, donorId);

        assertEquals(DonationRequestStatus.REJECTED, response.status());
    }

    @Test
    void handoverUpdatesListingAndCrossServiceCalls() {
        UUID listingId = UUID.randomUUID();
        DonationListing listing = listing();
        listing.setId(listingId);
        listing.setStatus(DonationListingStatus.APPROVED);
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
        when(listingRepository.save(any(DonationListing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DonationListingResponse response = service.confirmHandover(listingId);

        assertEquals(DonationListingStatus.HANDED_OVER, response.status());
    }

    private DonationListing listing() {
        DonationListing listing = new DonationListing();
        listing.setDeviceId(UUID.randomUUID());
        listing.setDonorId(UUID.randomUUID());
        listing.setStatus(DonationListingStatus.OPEN);
        return listing;
    }

    private DonationRequest request(DonationListing listing, UUID id) {
        DonationRequest request = new DonationRequest();
        request.setId(id);
        request.setListing(listing);
        request.setRequesterId(UUID.randomUUID());
        request.setStatus(DonationRequestStatus.PENDING);
        return request;
    }
}
