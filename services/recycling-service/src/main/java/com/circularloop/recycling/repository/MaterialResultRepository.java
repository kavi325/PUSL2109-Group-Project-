
package com.circularloop.recycling.repository;

import com.circularloop.recycling.model.MaterialResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface MaterialResultRepository
        extends JpaRepository<MaterialResult, UUID> {

    List<MaterialResult> findByRecyclingRecordId(UUID recordId);

}
