package com.circularloop.device_registry.service;

import com.circularloop.device_registry.model.Device;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class PassportService {

    // Person 8 Passport Service - In-Memory Timeline (Real Person 8 service ekak awama meka REST call ekak wenawa)
    private final Map<Long, List<String>> timelines = new HashMap<>();

    public void createPassport(Device device) {
        System.out.println(">>> Calling Person 8 Passport Service for Device ID: " + device.getId());
        timelines.putIfAbsent(device.getId(), new ArrayList<>());
        timelines.get(device.getId()).add("Registered - Device was registered in CircularLoop by Person 1");
        System.out.println(">>> Passport Created for: " + device.getDeviceName());
    }

    public void addTimeline(Long id, String status) {
        timelines.putIfAbsent(id, new ArrayList<>());
        timelines.get(id).add(status + " - Status updated to " + status + " by Device Registry (Person 1)");
    }

    public List<String> getTimeline(Long id) {
        List<String> list = timelines.get(id);
        if (list == null || list.isEmpty()) {
            return List.of("Registered - Device was registered in CircularLoop by Person 1");
        }
        return list;
    }
}