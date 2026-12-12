
package com.circularloop.recycling.service;

import com.circularloop.recycling.model.RecyclingRecord;
import com.circularloop.recycling.repository.RecyclingRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecyclingService {

    private final RecyclingRepo recyclingRepo;

    public RecyclingService(RecyclingRepo recyclingRepo) {
        this.recyclingRepo = recyclingRepo;
    }

    public List<RecyclingRecord> getAllRecords() {
        return recyclingRepo.findAll();
    }

    public RecyclingRecord getRecordById(Integer id) {
        return recyclingRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Recycling record not found"));
    }

    public RecyclingRecord createRecord(RecyclingRecord record) {
        record.setStatus("RECEIVED");
        return recyclingRepo.save(record);
    }

    public RecyclingRecord updateRecord(
            Integer id, RecyclingRecord updatedRecord) {

        RecyclingRecord record = getRecordById(id);

        record.setDeviceId(updatedRecord.getDeviceId());
        record.setFacilityName(updatedRecord.getFacilityName());
        record.setMaterial(updatedRecord.getMaterial());
        record.setWeight(updatedRecord.getWeight());

        return recyclingRepo.save(record);
    }

    public void deleteRecord(Integer id) {
        RecyclingRecord record = getRecordById(id);
        recyclingRepo.delete(record);
    }

    public List<RecyclingRecord> searchByMaterial(String material) {
        return recyclingRepo.findByMaterial(material);
    }

    public List<RecyclingRecord> filterByStatus(String status) {
        return recyclingRepo.findByStatus(status);
    }

    public RecyclingRecord updateStatus(Integer id, String status) {

        RecyclingRecord record = getRecordById(id);

        if (record.getStatus().equals("RECEIVED")
                && status.equals("PROCESSING")) {

            record.setStatus("PROCESSING");

        } else if (record.getStatus().equals("PROCESSING")
                && status.equals("PROCESSED")) {

            record.setStatus("PROCESSED");

        } else {
            throw new RuntimeException("Invalid recycling status transition");
        }

        return recyclingRepo.save(record);
    }
}
