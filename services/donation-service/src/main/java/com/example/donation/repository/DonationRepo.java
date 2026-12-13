package com.example.donation.repository;

import com.example.donation.entity.Donation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepo extends JpaRepository<Donation, Integer> {

    Page<Donation> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<Donation> findByStatus(String status, Pageable pageable);
}
