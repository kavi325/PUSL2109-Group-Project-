
package com.circularloop.recycling.repository;

import com.circularloop.recycling.model.RecyclingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecyclingRepo extends JpaRepository<RecyclingRecord, Integer> {

    List<RecyclingRecord> findByMaterial(String material);

    List<RecyclingRecord> findByStatus(String status);

    List<RecyclingRecord> findByFacilityName(String facilityName);
}
