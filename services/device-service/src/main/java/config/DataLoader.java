package com.circularloop.device_registry.config;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.repository.DeviceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final DeviceRepository repository;

    public DataLoader(DeviceRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(create("Dell Laptop", "Laptop", "Dell", "Latitude 5540", "SN1001", "Malithi", "Minor Fault", "REGISTERED"));
            repository.save(create("iPhone 12", "Phone", "Apple", "iPhone 12", "SN1002", "Nethmi", "Working", "REGISTERED"));
            repository.save(create("HP Laptop", "Laptop", "HP", "Pavilion 15", "SN1003", "Kasun", "Damaged", "AWAITING_COLLECTION"));
            repository.save(create("Samsung Tablet", "Tablet", "Samsung", "Galaxy Tab A8", "SN1004", "Shenali", "Working", "REGISTERED"));
            repository.save(create("Lenovo ThinkPad", "Laptop", "Lenovo", "ThinkPad T14", "SN1005", "Tharindu", "Dead", "IN_ASSESSMENT"));
        }
    }

    private Device create(String name, String type, String brand, String model, String serial, String owner, String condition, String status) {
        Device d = new Device();
        d.setDeviceName(name);
        d.setDeviceType(type);
        d.setBrand(brand);
        d.setModel(model);
        d.setSerialNumber(serial);
        d.setOwnerName(owner);
        d.setCondition(condition);
        d.setStatus(status);
        d.setDescription("Demo device for CircularLoop");
        d.setPurchaseDate("2023-05-10");
        d.setWarrantyExpiry("2026-05-10");
        return d;
    }
}