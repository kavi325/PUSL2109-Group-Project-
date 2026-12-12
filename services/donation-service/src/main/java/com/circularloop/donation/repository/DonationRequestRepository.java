package com.circularloop.donation.repository;

import com.circularloop.donation.model.DonationRequest;
import com.circularloop.donation.model.DonationRequestStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonationRequestRepository extends JpaRepository<DonationRequest, UUID> {
    boolean existsByListing_IdAndRequesterId(UUID listingId, UUID requesterId);
    boolean existsByListing_IdAndStatus(UUID listingId, DonationRequestStatus status);
    List<DonationRequest> findByListing_Id(UUID listingId);
    List<DonationRequest> findByListing_IdAndStatus(UUID listingId, DonationRequestStatus status);

    @Query("select r from DonationRequest r join fetch r.listing l "
            + "where r.id = :requestId and l.id = :listingId")
    Optional<DonationRequest> findByIdAndListingId(
            @Param("requestId") UUID requestId,
            @Param("listingId") UUID listingId);
}
