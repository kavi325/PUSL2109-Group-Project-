package com.circularloop.passport.repository;

import com.circularloop.passport.model.PassportEvent;
import com.circularloop.passport.model.PassportEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Supports append-only event timelines and indexed lookups by device and part.
 */
public interface PassportEventRepository extends JpaRepository<PassportEvent, UUID> {

    Page<PassportEvent> findAll(Pageable pageable);

    List<PassportEvent> findByDeviceIdOrderByOccurredAtAsc(UUID deviceId);

    List<PassportEvent> findByPassportIdOrderByOccurredAtAsc(UUID passportId);

    List<PassportEvent> findByPartIdOrderByOccurredAtAsc(UUID partId);

    List<PassportEvent> findByDeviceIdAndEventTypeOrderByOccurredAtAsc(
            UUID deviceId,
            PassportEventType eventType);

    Optional<PassportEvent> findTopByDeviceIdOrderByOccurredAtDesc(UUID deviceId);

    boolean existsByDeviceIdAndEventType(UUID deviceId, PassportEventType eventType);

    long countByDeviceId(UUID deviceId);
}
