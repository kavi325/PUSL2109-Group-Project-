package com.circularloop.donation.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ActorRequest(@NotNull UUID actorId) {}
