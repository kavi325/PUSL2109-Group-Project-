package com.circularloop.device_registry.service;

import org.springframework.stereotype.Service;

@Service
public class PassportService {

    // TODO: Person 8 ge real API awama meka maru karanna
    // Real: POST http://localhost:8081/api/passport/{deviceId}
    public void notifyRegistered(Long deviceId, String owner) {
        System.out.println("[MOCK PASSPORT] Device " + deviceId + " - Registered - Owner: " + owner);
        System.out.println("[MOCK PASSPORT] Timeline added: Registered");
    }

    public void notifyStatusChanged(Long deviceId, String newStatus) {
        System.out.println("[MOCK PASSPORT] Device " + deviceId + " - Status -> " + newStatus);
    }
}