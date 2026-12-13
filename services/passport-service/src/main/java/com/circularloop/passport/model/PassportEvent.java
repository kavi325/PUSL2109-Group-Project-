package com.circularloop.passport.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "passport_events")
public class PassportEvent extends BaseUuidEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passport_id", nullable = false, updatable = false)
    private Passport passport;

    @Column(name = "device_id", nullable = false, updatable = false)
    private UUID deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", length = 30, nullable = false, updatable = false)
    private PassportEventType eventType;

    @Column(name = "part_id", nullable = true, updatable = false)
    private UUID partId;

    @Column(name = "actor_id", nullable = true, updatable = false)
    private UUID actorId;

    @Column(name = "source", length = 30, nullable = true, updatable = false)
    private String source;

    @Column(name = "description", length = 500, nullable = true, updatable = false)
    private String description;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    protected PassportEvent() {
    }

    public PassportEvent(
            Passport passport,
            UUID deviceId,
            PassportEventType eventType,
            UUID partId,
            UUID actorId,
            String source,
            String description) {
        this.passport = passport;
        this.deviceId = deviceId;
        this.eventType = eventType;
        this.partId = partId;
        this.actorId = actorId;
        this.source = source;
        this.description = description;
    }

    @PrePersist
    protected void setOccurredAtIfMissing() {
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public Passport getPassport() {
        return passport;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public PassportEventType getEventType() {
        return eventType;
    }

    public UUID getPartId() {
        return partId;
    }

    public UUID getActorId() {
        return actorId;
    }

    public String getSource() {
        return source;
    }

    public String getDescription() {
        return description;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
