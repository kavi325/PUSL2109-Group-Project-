package com.circularloop.device_registry.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Device Name is required.")
    private String deviceName;

    private String deviceType; // Laptop, Mobile, Desktop, Tablet, Printer, Other

    @NotBlank(message = "Brand is required. A device cannot be saved without a brand.")
    private String brand;

    private String model;
    private String serialNumber;
    private String ownerName;

    // Condition: Working, Minor Fault, Damaged, Dead
    @Column(name = "device_condition")
    private String condition = "Working";

    // Status: REGISTERED, AWAITING_COLLECTION, IN_ASSESSMENT, IN_REPAIR, DONATED, HARVESTED, SENT_TO_RECYCLING, RECYCLED, CLOSED
    private String status = "REGISTERED";

    private String photoLink;
    private String description;
    private String purchaseDate;
    private String warrantyExpiry;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPhotoLink() { return photoLink; }
    public void setPhotoLink(String photoLink) { this.photoLink = photoLink; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }

    public String getWarrantyExpiry() { return warrantyExpiry; }
    public void setWarrantyExpiry(String warrantyExpiry) { this.warrantyExpiry = warrantyExpiry; }
}