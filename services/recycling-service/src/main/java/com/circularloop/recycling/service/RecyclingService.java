
package com.circularloop.recycling.service;

import com.circularloop.recycling.entity.RecyclingRecord;
import com.circularloop.recycling.repository.RecyclingRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class RecyclingService {

    private final RecyclingRepo recyclingRepo;

    public RecyclingService(RecyclingRepo recyclingRepo) {
        this.recyclingRepo = recyclingRepo;
    }

    public Page<RecyclingRecord> getAllRecords(
            int page, int size, String sortBy, String dir) {

        Sort sort = dir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return recyclingRepo.findAll(pageable);
    }

    public RecyclingRecord getRecordById(Integer id) {
        return recyclingRepo.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recycling record not found"));
    }

    public RecyclingRecord createRecord(RecyclingRecord record) {
        validateRecord(record);
        record.setId(null);
        record.setStatus("RECEIVED");
        return recyclingRepo.save(record);
    }

    public RecyclingRecord updateRecord(
            Integer id, RecyclingRecord updatedRecord) {

        RecyclingRecord record = getRecordById(id);
        validateRecord(updatedRecord);

        record.setDeviceId(updatedRecord.getDeviceId());
        record.setFacilityName(updatedRecord.getFacilityName());
        record.setMaterial(updatedRecord.getMaterial());
        record.setWeight(updatedRecord.getWeight());

        if (updatedRecord.getStatus() != null
                && !updatedRecord.getStatus().isBlank()) {
            record.setStatus(updatedRecord.getStatus());
        }

        return recyclingRepo.save(record);
    }

    public void deleteRecord(Integer id) {
        RecyclingRecord record = getRecordById(id);
        recyclingRepo.delete(record);
    }

    public Page<RecyclingRecord> searchByMaterial(
            String material, int page, int size, String sortBy, String dir) {

        Pageable pageable = createPageable(page, size, sortBy, dir);
        return recyclingRepo.findByMaterialContainingIgnoreCase(
                material, pageable);
    }

    public Page<RecyclingRecord> filterByStatus(
            String status, int page, int size, String sortBy, String dir) {

        Pageable pageable = createPageable(page, size, sortBy, dir);
        return recyclingRepo.findByStatus(status, pageable);
    }

    private Pageable createPageable(
            int page, int size, String sortBy, String dir) {

        Sort sort = dir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return PageRequest.of(page, size, sort);
    }

    private void validateRecord(RecyclingRecord record) {
        if (record == null
                || record.getDeviceId() == null
                || record.getFacilityName() == null
                || record.getFacilityName().isBlank()
                || record.getMaterial() == null
                || record.getMaterial().isBlank()
                || record.getWeight() == null
                || record.getWeight() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid recycling record details");
        }
    }
}
