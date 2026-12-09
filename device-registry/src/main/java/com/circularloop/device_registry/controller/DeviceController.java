package com.circularloop.device_registry.controller;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.service.DeviceService;
import com.circularloop.device_registry.service.PassportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService service;

    @Autowired
    private PassportService passportService;

    @GetMapping
    public List<Device> getAllDevices() {
        return service.getAllDevices();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Device> getDeviceById(@PathVariable Long id) {
        Device device = service.getDeviceById(id);
        if (device == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(device);
    }

    @PostMapping
    public ResponseEntity<Device> createDevice(@Valid @RequestBody Device device) {
        Device saved = service.saveDevice(device);
        passportService.notifyRegistered(saved.getId(), saved.getOwner());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Device> updateDevice(@PathVariable Long id, @Valid @RequestBody Device device) {
        Device updated = service.updateDevice(id, device);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        passportService.notifyStatusChanged(id, device.getStatus().name());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id) {
        service.deleteDevice(id);
        return ResponseEntity.ok().build();
    }
}