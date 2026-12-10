package com.circularloop.device_registry.repository;

import com.circularloop.device_registry.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByDeviceTypeContainingIgnoreCase(String type);
    List<Device> findByStatusContainingIgnoreCase(String status);
    List<Device> findByDeviceNameContainingIgnoreCase(String name);
}

