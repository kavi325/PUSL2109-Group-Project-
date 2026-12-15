package com.example.facility.repository;

import com.example.facility.entity.Facility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacilityRepo extends JpaRepository<Facility, Integer> {

    Page<Facility> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Facility> findByVerificationStatus(String verificationStatus, Pageable pageable);

    Page<Facility> findByCity(String city, Pageable pageable);
}
