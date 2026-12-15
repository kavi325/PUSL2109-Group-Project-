package com.circularloop.device_registry.repository;

import com.circularloop.device_registry.model.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Integer> {

    Page<Device> findByDeviceNameContainingIgnoreCase(String deviceName, Pageable pageable);

    Page<Device> findByDeviceTypeContainingIgnoreCase(String deviceType, Pageable pageable);

    Page<Device> findByStatusContainingIgnoreCase(String status, Pageable pageable);
}
