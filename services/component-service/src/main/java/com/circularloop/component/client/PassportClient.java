package com.circularloop.component.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class PassportClient {

    private static final Logger log = LoggerFactory.getLogger(PassportClient.class);
    private static final String PASSPORT_URL = "http://localhost:8088/api/v1/passports/events";

    private final RestTemplate restTemplate;

    public PassportClient() {
        this.restTemplate = new RestTemplate();
    }

    public void sendPassportEvent(Integer deviceId, Integer partId, String eventType, String description) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("deviceId", deviceId);
            payload.put("partId", partId);
            payload.put("eventType", eventType);
            payload.put("source", "component-service");
            payload.put("description", description);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            restTemplate.postForEntity(PASSPORT_URL, request, String.class);
        } catch (Exception ex) {
            log.warn("Failed to send {} event to Passport service (non-fatal): {}", eventType, ex.getMessage());
        }
    }
}
