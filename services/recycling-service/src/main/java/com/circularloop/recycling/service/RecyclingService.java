
package com.circularloop.recycling.service;

import com.circularloop.recycling.model.RecyclingRecord;
import com.circularloop.recycling.model.MaterialResult;
import com.circularloop.recycling.repository.RecyclingRecordRepository;
import com.circularloop.recycling.repository.MaterialResultRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class RecyclingService {

    private final RecyclingRecordRepository recordRepository;
    private final MaterialResultRepository materialRepository;

    public RecyclingService(
            RecyclingRecordRepository recordRepository,
            MaterialResultRepository materialRepository) {
        this.recordRepository = recordRepository;
        this.materialRepository = materialRepository;
    }

    // 1. Accept device into recycling
    public RecyclingRecord acceptDevice(
            UUID deviceId, UUID facilityId, String notes) {

        RecyclingRecord record = new RecyclingRecord();

        record.setDeviceId(deviceId);
        record.setFacilityId(facilityId);
        record.setStatus("RECEIVED");
        record.setNotes(notes);

        return recordRepository.save(record);
    }

    // 2. Get all recycling records
    public List<RecyclingRecord> getAllRecords() {
        return recordRepository.findAll();
    }

    // 3. Filter records by facility and status
    public List<RecyclingRecord> filterRecords(
            UUID facilityId, String status) {

        if (facilityId != null && status != null) {
            return recordRepository
                    .findByFacilityIdAndStatus(facilityId, status);
        }

        if (facilityId != null) {
            return recordRepository.findByFacilityId(facilityId);
        }

        if (status != null) {
            return recordRepository.findByStatus(status);
        }

        return recordRepository.findAll();
    }

    // 4. Get one recycling record
    public RecyclingRecord getRecord(UUID recordId) {

        return recordRepository.findById(recordId)
                .orElseThrow(() ->
                        new RuntimeException("Recycling record not found"));
    }

    // 5. Record recovered materials
    @Transactional
    public MaterialResult recordMaterial(
            UUID recordId,
            String material,
            BigDecimal receivedKg,
            BigDecimal recoveredKg,
            String authorisedHandler) {

        RecyclingRecord record = getRecord(recordId);

        if ("PROCESSED".equals(record.getStatus())) {
            throw new IllegalArgumentException(
                    "This recycling record is already completed");
        }

        if (receivedKg == null || recoveredKg == null
                || receivedKg.compareTo(BigDecimal.ZERO) < 0
                || recoveredKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Weights must be zero or greater");
        }

        if (recoveredKg.compareTo(receivedKg) > 0) {
            throw new IllegalArgumentException(
                    "Recovered weight cannot exceed received weight");
        }

        if (material == null ||
                !List.of("METALS", "PLASTICS", "GLASS",
                        "CIRCUIT_BOARDS", "BATTERIES", "OTHER")
                        .contains(material)) {
            throw new IllegalArgumentException(
                    "Invalid material type");
        }

        if ("BATTERIES".equals(material)
                && (authorisedHandler == null
                || authorisedHandler.isBlank())) {
            throw new IllegalArgumentException(
                    "Authorised battery handler is required");
        }

        boolean alreadyExists = materialRepository
                .findByRecyclingRecordId(recordId)
                .stream()
                .anyMatch(r -> r.getMaterial().equals(material));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "This material has already been recorded");
        }

        MaterialResult result = new MaterialResult();

        result.setRecyclingRecord(record);
        result.setMaterial(material);
        result.setReceivedKg(receivedKg);
        result.setRecoveredKg(recoveredKg);
        result.setAuthorisedHandler(authorisedHandler);

        record.setStatus("PROCESSING");
        recordRepository.save(record);

        return materialRepository.save(result);
    }

    // 6. Complete recycling process
    @Transactional
    public RecyclingRecord completeRecycling(UUID recordId) {

        RecyclingRecord record = getRecord(recordId);

        if (materialRepository
                .findByRecyclingRecordId(recordId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Record at least one material before completing");
        }

        record.setStatus("PROCESSED");
        record.setProcessedAt(OffsetDateTime.now());

        return recordRepository.save(record);
    }

    // 7. Get facility recycling history
    public List<RecyclingRecord> getFacilityHistory(UUID facilityId) {

        return recordRepository.findByFacilityId(facilityId);
    }
}
