package com.circularloop.device_registry.service;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.repository.DeviceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class DeviceService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "REGISTERED",
            "AWAITING_COLLECTION",
            "IN_ASSESSMENT",
            "IN_REPAIR",
            "DONATED",
            "HARVESTED",
            "SENT_TO_RECYCLING",
            "RECYCLED",
            "CLOSED"
    );

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "deviceName", "deviceType", "brand", "status"
    );

    private final DeviceRepository repository;

    public DeviceService(DeviceRepository repository) {
        this.repository = repository;
    }

    public Page<Device> getDevices(int page, int size, String sortBy, String dir,
                                   String search, String searchType) {
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort sort = "desc".equalsIgnoreCase(dir)
                ? Sort.by(safeSortBy).descending()
                : Sort.by(safeSortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (search == null || search.isBlank()) {
            return repository.findAll(pageable);
        }
        if ("type".equalsIgnoreCase(searchType)) {
            return repository.findByDeviceTypeContainingIgnoreCase(search, pageable);
        }
        if ("status".equalsIgnoreCase(searchType)) {
            return repository.findByStatusContainingIgnoreCase(search, pageable);
        }
        return repository.findByDeviceNameContainingIgnoreCase(search, pageable);
    }

    public Device getDeviceById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Device not found: " + id));
    }

    public Device createDevice(Device device) {
        device.setId(null);
        if (device.getCondition() == null || device.getCondition().isBlank()) {
            device.setCondition("Working");
        }
        device.setStatus(cleanStatus(device.getStatus(), true));
        return repository.save(device);
    }

    public Device updateDevice(Integer id, Device updatedDevice) {
        Device device = getDeviceById(id);
        device.setDeviceName(updatedDevice.getDeviceName());
        device.setDeviceType(updatedDevice.getDeviceType());
        device.setBrand(updatedDevice.getBrand());
        device.setModel(updatedDevice.getModel());
        device.setSerialNumber(updatedDevice.getSerialNumber());
        device.setOwnerName(updatedDevice.getOwnerName());
        device.setCondition(updatedDevice.getCondition());
        device.setStatus(cleanStatus(updatedDevice.getStatus(), true));
        device.setPhotoLink(updatedDevice.getPhotoLink());
        device.setDescription(updatedDevice.getDescription());
        device.setPurchaseDate(updatedDevice.getPurchaseDate());
        device.setWarrantyExpiry(updatedDevice.getWarrantyExpiry());
        return repository.save(device);
    }

    public Device changeStatus(Integer id, String status) {
        Device device = getDeviceById(id);
        device.setStatus(cleanStatus(status, false));
        return repository.save(device);
    }

    public void deleteDevice(Integer id) {
        Device device = getDeviceById(id);
        repository.delete(device);
    }

    private String cleanStatus(String status, boolean useDefault) {
        if (status == null || status.isBlank()) {
            if (useDefault) {
                return "REGISTERED";
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        String cleaned = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(cleaned)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid device status: " + status);
        }
        return cleaned;
    }
}
