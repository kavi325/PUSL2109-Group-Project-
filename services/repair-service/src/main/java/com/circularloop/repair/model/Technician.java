
package com.circularloop.repair.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "technicians")
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TechnicianSkill skill;

    @Column(name = "created_at",
            insertable = false,
            updatable = false)
    private Instant createdAt;

    public Technician() {
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TechnicianSkill getSkill() {
        return skill;
    }

    public void setSkill(TechnicianSkill skill) {
        this.skill = skill;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
