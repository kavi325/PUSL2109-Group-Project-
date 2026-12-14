package com.circularloop.component.repository;

import com.circularloop.component.entity.Component;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComponentRepo extends JpaRepository<Component, Integer> {

    Page<Component> findByPartNameContainingIgnoreCase(String partName, Pageable pageable);

    Page<Component> findByAvailabilityIgnoreCase(String availability, Pageable pageable);

    Page<Component> findByPartNameContainingIgnoreCaseAndAvailabilityIgnoreCase(
            String partName, String availability, Pageable pageable);
}
