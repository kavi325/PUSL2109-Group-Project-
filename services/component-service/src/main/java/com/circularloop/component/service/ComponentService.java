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
            "id", "deviceId", "partName", "partType", "testStatus", "availability"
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
        boolean hasPartName = !isBlank(partName);
        boolean hasAvailability = !isBlank(availability);

        if (hasPartName && hasAvailability) {
            return componentRepo.findByPartNameContainingIgnoreCaseAndAvailabilityIgnoreCase(
                    partName.trim(), availability.trim(), pageable);
        }
        if (hasPartName) {
            return componentRepo.findByPartNameContainingIgnoreCase(partName.trim(), pageable);
        }
        if (hasAvailability) {
            return componentRepo.findByAvailabilityIgnoreCase(availability.trim(), pageable);
        }
        return componentRepo.findAll(pageable);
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
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
