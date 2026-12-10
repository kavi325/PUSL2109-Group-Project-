
package com.circularloop.recycling.repository;

import com.circularloop.recycling.model.RecyclingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface RecyclingRecordRepository
        extends JpaRepository<RecyclingRecord, UUID> {

    List<RecyclingRecord> findByFacilityId(UUID facilityId);

    List<RecyclingRecord> findByStatus(String status);

    List<RecyclingRecord> findByFacilityIdAndStatus(
            UUID facilityId, String status);
}
