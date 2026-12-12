package com.circularloop.donation.repository;

import com.circularloop.donation.model.DonationListing;
import com.circularloop.donation.model.DonationListingStatus;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationListingRepository extends JpaRepository<DonationListing, UUID> {
    boolean existsByDeviceIdAndStatusIn(UUID deviceId, Collection<DonationListingStatus> statuses);
    List<DonationListing> findByStatus(DonationListingStatus status);
    List<DonationListing> findByStatusAndPickupAreaIgnoreCase(DonationListingStatus status, String pickupArea);
}
