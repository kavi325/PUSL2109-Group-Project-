package com.circularloop.facility.repository;

import com.circularloop.facility.model.Facility;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FacilityRepository extends JpaRepository<Facility, Long>, JpaSpecificationExecutor<Facility> {
    List<Facility> findByVerifiedFalseOrderByCreatedAtAsc();
    List<Facility> findByCreatedByOrderByCreatedAtDesc(String createdBy);
}
