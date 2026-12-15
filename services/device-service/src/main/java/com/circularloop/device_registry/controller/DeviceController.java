package com.circularloop.device_registry.controller;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/devices")
public class DeviceController {

    private final DeviceService service;

    public DeviceController(DeviceService service) {
        this.service = service;
    }

    @GetMapping
    public Page<Device> getDevices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String searchType) {
        return service.getDevices(page, size, sortBy, dir, search, searchType);
    }

    @GetMapping("/{id}")
    public Device getDeviceById(@PathVariable Integer id) {
        return service.getDeviceById(id);
    }

    @PostMapping
    public ResponseEntity<Device> createDevice(@Valid @RequestBody Device device) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDevice(device));
    }

    @PutMapping("/{id}")
    public Device updateDevice(@PathVariable Integer id,
                               @Valid @RequestBody Device device) {
        return service.updateDevice(id, device);
    }

    @PatchMapping("/{id}/status")
    public Device changeStatus(@PathVariable Integer id,
                               @RequestBody Map<String, String> body) {
        return service.changeStatus(id, body.get("status"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable Integer id) {
        service.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }
}
