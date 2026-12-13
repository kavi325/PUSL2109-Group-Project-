package com.circularloop.analytics.repository;

import com.circularloop.analytics.model.SummarySnapshot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SummarySnapshotRepository extends JpaRepository<SummarySnapshot, Long> {

    Optional<SummarySnapshot> findTopByOrderByCreatedAtDesc();

    List<SummarySnapshot> findAllByOrderByCreatedAtDesc();
}
