package com.circularloop.device_registry.repository;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.model.DeviceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByOwner(String owner);
    List<Device> findByTypeContainingIgnoreCase(String type);
    List<Device> findByStatus(DeviceStatus status);
    List<Device> findByTypeContainingIgnoreCaseAndStatus(String type, DeviceStatus status);
}