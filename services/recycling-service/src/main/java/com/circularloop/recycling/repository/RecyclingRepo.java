
package com.circularloop.recycling.repository;

import com.circularloop.recycling.entity.RecyclingRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecyclingRepo extends JpaRepository<RecyclingRecord, Integer> {

    Page<RecyclingRecord> findByMaterialContainingIgnoreCase(
            String material, Pageable pageable);

    Page<RecyclingRecord> findByStatus(
            String status, Pageable pageable);
}
