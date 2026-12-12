
package com.circularloop.repair.repository;

import com.circularloop.repair.entity.Repair;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairRepo extends JpaRepository<Repair, Integer> {

    Page<Repair> findByProblemContainingIgnoreCase(
            String problem, Pageable pageable);

    Page<Repair> findByStatus(
            String status, Pageable pageable);
}
