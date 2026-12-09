package com.circularloop.device_registry;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.model.DeviceStatus;
import com.circularloop.device_registry.repository.DeviceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DeviceRepository repository;

    public DataSeeder(DeviceRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;

        repository.save(make("Malithi", "Demo Laptop", "Laptop", "Dell", "Inspiron 15", "DELL001", "Damaged", "Demo laptop - main board dead", DeviceStatus.REGISTERED));
        repository.save(make("Nethmi", "iPhone 11", "Phone", "Apple", "iPhone 11", "APL002", "Working", "Working phone for donation", DeviceStatus.REGISTERED));
        repository.save(make("Kavindu", "Galaxy Tab", "Tablet", "Samsung", "Galaxy Tab A", "SAM003", "Minor Fault", "Screen has small crack", DeviceStatus.REGISTERED));
        repository.save(make("Sanduni", "ThinkPad", "Laptop", "Lenovo", "ThinkPad T480", "LEN004", "Working", "Office laptop", DeviceStatus.AWAITING_COLLECTION));
        repository.save(make("Tharindu", "Old Nokia", "Phone", "Nokia", "Nokia 3310", "NOK005", "Dead", "Dead phone for recycling", DeviceStatus.REGISTERED));
    }

    private Device make(String owner, String name, String type, String brand, String model, String serial, String condition, String desc, DeviceStatus status) {
        Device d = new Device();
        d.setOwner(owner);
        d.setName(name);
        d.setType(type);
        d.setBrand(brand);
        d.setModel(model);
        d.setSerialNumber(serial);
        d.setCondition(condition);
        d.setDescription(desc);
        d.setStatus(status);
        return d;
    }
}