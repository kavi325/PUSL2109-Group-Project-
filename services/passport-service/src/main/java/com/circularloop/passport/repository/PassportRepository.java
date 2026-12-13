package com.circularloop.passport.repository;

import com.circularloop.passport.model.Passport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Provides indexed device lookups for passport records.
 */
public interface PassportRepository extends JpaRepository<Passport, UUID> {

    Optional<Passport> findByDeviceId(UUID deviceId);

    boolean existsByDeviceId(UUID deviceId);
}
