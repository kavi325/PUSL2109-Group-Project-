package com.circularloop.device_registry.service;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository repository;

    public DeviceService(DeviceRepository repository) {
        this.repository = repository;
    }

    public List<Device> getAllDevices() {
        return repository.findAll();
    }

    public Device getDeviceById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Device saveDevice(Device device) {
        return repository.save(device);
    }

    public void deleteDevice(Long id) {
        repository.deleteById(id);
    }
}