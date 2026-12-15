package com.circularloop.device_registry.controller;

import com.circularloop.device_registry.model.Device;
import com.circularloop.device_registry.repository.DeviceRepository;
import com.circularloop.device_registry.service.PassportService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@Controller
public class DeviceController {

    private final DeviceRepository deviceRepository;
    private final PassportService passportService;

    public DeviceController(DeviceRepository deviceRepository, PassportService passportService) {
        this.deviceRepository = deviceRepository;
        this.passportService = passportService;
    }

    // Home - List with Search by Type / Status / Name
    @GetMapping("/")
    public String home(@RequestParam(required = false) String search,
                       @RequestParam(required = false) String searchType,
                       Model model) {
        List<Device> devices;
        if (search != null && !search.isBlank()) {
            if ("type".equals(searchType)) {
                devices = deviceRepository.findByDeviceTypeContainingIgnoreCase(search);
            } else if ("status".equals(searchType)) {
                devices = deviceRepository.findByStatusContainingIgnoreCase(search);
            } else {
                devices = deviceRepository.findByDeviceNameContainingIgnoreCase(search);
            }
        } else {
            devices = deviceRepository.findAll();
        }
        model.addAttribute("devices", devices);
        model.addAttribute("device", new Device());
        model.addAttribute("search", search);
        model.addAttribute("searchType", searchType);
        return "index";

    }


    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Device device = deviceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid device Id: " + id));
        model.addAttribute("timeline", passportService.getTimeline(id));
        model.addAttribute("device", device);
        return "detail";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("device") Device device,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("devices", deviceRepository.findAll());
            return "index";
        }
        boolean isNew = (device.getId() == null);
        if (isNew && (device.getStatus() == null || device.getStatus().isBlank())) {
            device.setStatus("REGISTERED");
        }
        Device saved = deviceRepository.save(device);
        if (isNew) {
            passportService.createPassport(saved);
        }
        return "redirect:/";
    }


    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Device device = deviceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid device Id: " + id));
        model.addAttribute("device", device);
        model.addAttribute("devices", deviceRepository.findAll());
        return "index";
    }


    @PostMapping("/change-status/{id}")
    public String changeStatus(@PathVariable Long id, @RequestParam String status) {
        Device device = deviceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid device Id: " + id));
        device.setStatus(status);
        deviceRepository.save(device);
        passportService.addTimeline(id, status);
        return "redirect:/detail/" + id;
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        deviceRepository.deleteById(id);
        return "redirect:/";
    }
}
// Final update - Malithi
