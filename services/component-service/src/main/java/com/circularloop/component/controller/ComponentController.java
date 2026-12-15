package com.circularloop.component.controller;

import com.circularloop.component.entity.Component;
import com.circularloop.component.service.ComponentService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/v1/components")
public class ComponentController {

    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @PostMapping
    public ResponseEntity<Component> createComponent(@RequestBody Component component) {
        Component created = componentService.createComponent(component);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Component> getComponentById(@PathVariable Integer id) {
        return ResponseEntity.ok(componentService.getComponentById(id));
    }

    @GetMapping
    public ResponseEntity<Page<Component>> getComponents(
            @RequestParam(required = false) String partName,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String area,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {
        Page<Component> result = componentService.getComponents(
                partName, availability, city, area, page, size, sortBy, dir);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Component> updateComponent(
            @PathVariable Integer id,
            @RequestBody Component component) {
        return ResponseEntity.ok(componentService.updateComponent(id, component));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComponent(@PathVariable Integer id) {
        componentService.deleteComponent(id);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(value = "/{id}/reserve", method = {RequestMethod.POST, RequestMethod.PATCH})
    public ResponseEntity<Component> reserveComponent(@PathVariable Integer id) {
        return ResponseEntity.ok(componentService.reserveComponent(id));
    }
}
