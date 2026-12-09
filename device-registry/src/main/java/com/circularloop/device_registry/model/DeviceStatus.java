package com.circularloop.device_registry.model;

public enum DeviceStatus {
    REGISTERED,
    AWAITING_COLLECTION,
    IN_ASSESSMENT,
    IN_REPAIR,
    DONATED,
    HARVESTED,
    SENT_TO_RECYCLING,
    RECYCLED,
    CLOSED
}