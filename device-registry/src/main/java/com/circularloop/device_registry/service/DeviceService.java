package com.circularloop.device_registry.service;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.model.DeviceStatus;
import com.circularloop.device_registry.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository repository;

    public DeviceService(DeviceRepository repository) { this.repository = repository; }

    // 1. Show all + search by type / status / owner
    public List<Device> getAllDevices(String type, DeviceStatus status, String owner) {
        if (owner != null && !owner.isEmpty()) {
            return repository.findByOwner(owner);
        }
        if (type != null && !type.isEmpty() && status != null) {
            return repository.findByTypeContainingIgnoreCaseAndStatus(type, status);
        }
        if (type != null && !type.isEmpty()) {
            return repository.findByTypeContainingIgnoreCase(type);
        }
        if (status != null) {
            return repository.findByStatus(status);
        }
        return repository.findAll();
    }

    public List<Device> getAllDevices() { return repository.findAll(); }

    // 2. Show one device
    public Device getDeviceById(Long id) { return repository.findById(id).orElse(null); }

    // 3. Add device + Passport mock
    public Device saveDevice(Device device) {
        if (device.getStatus() == null) {
            device.setStatus(DeviceStatus.REGISTERED);
        }
        Device saved = repository.save(device);
        // Person 8 Passport - danata mock, passe real call ekak danawa
        System.out.println("PASSPORT: Created passport for device " + saved.getId() + " - Event: Registered");
        return saved;
    }

    // 4. Edit device
    public Device updateDevice(Long id, Device updated) {
        Device existing = repository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setOwner(updated.getOwner());
        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setBrand(updated.getBrand());
        existing.setModel(updated.getModel());
        existing.setSerialNumber(updated.getSerialNumber());
        existing.setCondition(updated.getCondition());
        existing.setPhotoUrl(updated.getPhotoUrl());
        existing.setDescription(updated.getDescription());
        return repository.save(existing);
    }

    // 5. Change status - only Person 1 can do this
    public Device updateStatus(Long id, DeviceStatus status) {
        Device existing = repository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setStatus(status);
        return repository.save(existing);
    }

    // 6. Remove device
    public void deleteDevice(Long id) { repository.deleteById(id); }
}