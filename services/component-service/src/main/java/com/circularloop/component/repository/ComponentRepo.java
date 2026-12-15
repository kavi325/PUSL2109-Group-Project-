package com.circularloop.component.repository;

import com.circularloop.component.entity.Component;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ComponentRepo extends JpaRepository<Component, Integer> {

    Page<Component> findByPartNameContainingIgnoreCase(String partName, Pageable pageable);

    Page<Component> findByAvailabilityIgnoreCase(String availability, Pageable pageable);

    Page<Component> findByPartNameContainingIgnoreCaseAndAvailabilityIgnoreCase(
            String partName, String availability, Pageable pageable);

    Page<Component> findByCityContainingIgnoreCase(String city, Pageable pageable);

    Page<Component> findByAreaContainingIgnoreCase(String area, Pageable pageable);

    @Query("SELECT c FROM Component c WHERE "
            + "(:partName IS NULL OR LOWER(c.partName) LIKE LOWER(CONCAT('%', :partName, '%'))) AND "
            + "(:availability IS NULL OR LOWER(c.availability) = LOWER(:availability)) AND "
            + "(:city IS NULL OR LOWER(c.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND "
            + "(:area IS NULL OR LOWER(c.area) LIKE LOWER(CONCAT('%', :area, '%')))")
    Page<Component> searchComponents(
            @Param("partName") String partName,
            @Param("availability") String availability,
            @Param("city") String city,
            @Param("area") String area,
            Pageable pageable);
}
