package com.circularloop.facility.dto;

/** What the client sends to create or edit a facility. accepts/offers can be a list or "a, b, c". */
public record FacilityRequest(
        String name,
        String type,
        String address,
        String area,
        String phone,
        String email,
        String openingHours,
        String description,
        Object accepts,
        Object offers) {
}
