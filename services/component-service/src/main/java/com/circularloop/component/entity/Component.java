package com.circularloop.component.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "components")
public class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "device_id", nullable = false)
    private Integer deviceId;

    @Column(name = "part_name", nullable = false)
    private String partName;

    @Column(name = "part_type", nullable = false)
    private String partType;

    @Column(name = "test_status", nullable = false)
    private String testStatus;

    @Column(name = "availability", nullable = false)
    private String availability;

    @Column(name = "poster_username", nullable = false)
    private String posterUsername;

    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "area", nullable = false)
    private String area;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "price", nullable = false)
    private Double price;

    public Component() {
    }

    public Component(Integer deviceId, String partName, String partType, String testStatus, String availability,
                     String posterUsername, String contactEmail, String city, String area,
                     String imageUrl, String description, Double price) {
        this.deviceId = deviceId;
        this.partName = partName;
        this.partType = partType;
        this.testStatus = testStatus;
        this.availability = availability;
        this.posterUsername = posterUsername;
        this.contactEmail = contactEmail;
        this.city = city;
        this.area = area;
        this.imageUrl = imageUrl;
        this.description = description;
        this.price = price;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Integer deviceId) {
        this.deviceId = deviceId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getPartType() {
        return partType;
    }

    public void setPartType(String partType) {
        this.partType = partType;
    }

    public String getTestStatus() {
        return testStatus;
    }

    public void setTestStatus(String testStatus) {
        this.testStatus = testStatus;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public String getPosterUsername() {
        return posterUsername;
    }

    public void setPosterUsername(String posterUsername) {
        this.posterUsername = posterUsername;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
