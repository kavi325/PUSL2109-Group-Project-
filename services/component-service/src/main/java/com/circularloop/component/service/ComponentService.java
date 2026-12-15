package com.circularloop.component.service;

import com.circularloop.component.client.PassportClient;
import com.circularloop.component.entity.Component;
import com.circularloop.component.exception.InvalidOperationException;
import com.circularloop.component.exception.ResourceNotFoundException;
import com.circularloop.component.repository.ComponentRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class ComponentService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "deviceId", "partName", "partType", "testStatus", "availability",
            "posterUsername", "city", "area", "price"
    );

    private final ComponentRepo componentRepo;
    private final PassportClient passportClient;

    public ComponentService(ComponentRepo componentRepo, PassportClient passportClient) {
        this.componentRepo = componentRepo;
        this.passportClient = passportClient;
    }

    @Transactional
    public Component createComponent(Component component) {
        if (component == null) {
            throw new InvalidOperationException("Request body must not be empty");
        }
        validateRequiredFields(component);

        if (isBlank(component.getTestStatus())) {
            component.setTestStatus("UNTESTED");
        } else {
            component.setTestStatus(component.getTestStatus().trim());
        }

        if (isBlank(component.getAvailability())) {
            component.setAvailability("AVAILABLE");
        } else {
            component.setAvailability(component.getAvailability().trim());
        }

        component.setId(null);
        component.setPartName(component.getPartName().trim());
        component.setPartType(component.getPartType().trim());
        component.setPosterUsername(component.getPosterUsername().trim());
        component.setContactEmail(component.getContactEmail().trim());
        component.setCity(component.getCity().trim());
        component.setArea(component.getArea().trim());
        component.setImageUrl(isBlank(component.getImageUrl()) ? "" : component.getImageUrl().trim());
        component.setDescription(component.getDescription().trim());

        Component saved = componentRepo.save(component);
        passportClient.sendPassportEvent(
                saved.getDeviceId(),
                saved.getId(),
                "COMPONENT_LISTED",
                "Part listed: " + saved.getPartName() + " (" + saved.getPartType() + ")"
        );
        return saved;
    }

    @Transactional(readOnly = true)
    public Component getComponentById(Integer id) {
        return componentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Component> getComponents(
            String partName,
            String availability,
            String city,
            String area,
            int page,
            int size,
            String sortBy,
            String dir) {

        if (page < 0) {
            throw new InvalidOperationException("page must be >= 0");
        }
        if (size <= 0) {
            throw new InvalidOperationException("size must be > 0");
        }
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidOperationException("Invalid sortBy field: " + sortBy
                    + ". Allowed fields: " + ALLOWED_SORT_FIELDS);
        }

        Sort.Direction direction;
        if ("asc".equalsIgnoreCase(dir)) {
            direction = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(dir)) {
            direction = Sort.Direction.DESC;
        } else {
            throw new InvalidOperationException("Invalid sort direction: " + dir + ". Use 'asc' or 'desc'");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        String partNameParam = isBlank(partName) ? null : partName.trim();
        String availabilityParam = isBlank(availability) ? null : availability.trim();
        String cityParam = isBlank(city) ? null : city.trim();
        String areaParam = isBlank(area) ? null : area.trim();

        return componentRepo.searchComponents(partNameParam, availabilityParam, cityParam, areaParam, pageable);
    }

    @Transactional
    public Component updateComponent(Integer id, Component updated) {
        if (updated == null) {
            throw new InvalidOperationException("Request body must not be empty");
        }
        Component existing = getComponentById(id);
        validateRequiredFields(updated);

        if (isBlank(updated.getTestStatus())) {
            throw new InvalidOperationException("testStatus must not be blank");
        }
        if (isBlank(updated.getAvailability())) {
            throw new InvalidOperationException("availability must not be blank");
        }

        existing.setDeviceId(updated.getDeviceId());
        existing.setPartName(updated.getPartName().trim());
        existing.setPartType(updated.getPartType().trim());
        existing.setTestStatus(updated.getTestStatus().trim());
        existing.setAvailability(updated.getAvailability().trim());
        existing.setPosterUsername(updated.getPosterUsername().trim());
        existing.setContactEmail(updated.getContactEmail().trim());
        existing.setCity(updated.getCity().trim());
        existing.setArea(updated.getArea().trim());
        existing.setImageUrl(isBlank(updated.getImageUrl()) ? "" : updated.getImageUrl().trim());
        existing.setDescription(updated.getDescription().trim());
        existing.setPrice(updated.getPrice());

        return componentRepo.save(existing);
    }

    @Transactional
    public void deleteComponent(Integer id) {
        if (!componentRepo.existsById(id)) {
            throw new ResourceNotFoundException("Component not found with id: " + id);
        }
        componentRepo.deleteById(id);
    }

    @Transactional
    public Component reserveComponent(Integer id) {
        Component component = getComponentById(id);

        if (!"AVAILABLE".equals(component.getAvailability())
                || !"TESTED_WORKING".equals(component.getTestStatus())) {
            throw new InvalidOperationException(
                    "Only an AVAILABLE component with testStatus TESTED_WORKING can be reserved. "
                            + "Current availability: " + component.getAvailability()
                            + ", testStatus: " + component.getTestStatus());
        }

        component.setAvailability("RESERVED");
        Component saved = componentRepo.save(component);
        passportClient.sendPassportEvent(
                saved.getDeviceId(),
                saved.getId(),
                "COMPONENT_TRANSFERRED",
                "Part reserved/transferred: " + saved.getPartName() + " (" + saved.getPartType() + ")"
        );
        return saved;
    }

    private void validateRequiredFields(Component component) {
        if (component.getDeviceId() == null || component.getDeviceId() <= 0) {
            throw new InvalidOperationException("deviceId must be a positive integer");
        }
        if (isBlank(component.getPartName())) {
            throw new InvalidOperationException("partName must not be blank");
        }
        if (isBlank(component.getPartType())) {
            throw new InvalidOperationException("partType must not be blank");
        }
        if (isBlank(component.getPosterUsername())) {
            throw new InvalidOperationException("posterUsername must not be blank");
        }
        if (isBlank(component.getContactEmail())) {
            throw new InvalidOperationException("contactEmail must not be blank");
        }
        if (isBlank(component.getCity())) {
            throw new InvalidOperationException("city must not be blank");
        }
        if (isBlank(component.getArea())) {
            throw new InvalidOperationException("area must not be blank");
        }
        if (isBlank(component.getDescription())) {
            throw new InvalidOperationException("description must not be blank");
        }
        if (component.getPrice() == null || component.getPrice() < 0) {
            throw new InvalidOperationException("price must be 0 or greater");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
