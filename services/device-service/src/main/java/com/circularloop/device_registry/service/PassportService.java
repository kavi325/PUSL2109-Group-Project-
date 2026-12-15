package com.circularloop.device_registry.service;

import com.circularloop.device_registry.model.Device;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PassportService {

    private final Map<Integer, List<String>> timelines = new HashMap<>();

    public void createPassport(Device device) {
        timelines.putIfAbsent(device.getId(), new ArrayList<>());
        timelines.get(device.getId()).add("Registered - Device was registered in CircularLoop");
    }

    public void addTimeline(Integer id, String status) {
        timelines.putIfAbsent(id, new ArrayList<>());
        timelines.get(id).add(status + " - Device status updated");
    }

    public List<String> getTimeline(Integer id) {
        List<String> timeline = timelines.get(id);
        if (timeline == null || timeline.isEmpty()) {
            return List.of("Registered - Device was registered in CircularLoop");
        }
        return timeline;
    }
}
