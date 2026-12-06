package com.beyondthesystem.events;

import java.util.Objects;

/**
 * Immutable metadata describing an event. Actual event behavior is implemented
 * separately so registration, rarity, and cooldown rules stay centralized.
 */
public record EventDefinition(
        String id,
        String displayName,
        EventCategory category,
        int cooldownTicks,
        int rarityWeight,
        String description
) {
    public EventDefinition {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(description, "description");

        if (id.isBlank()) {
            throw new IllegalArgumentException("Event id cannot be blank");
        }
        if (cooldownTicks < 0) {
            throw new IllegalArgumentException("Cooldown cannot be negative");
        }
        if (rarityWeight < 0) {
            throw new IllegalArgumentException("Rarity weight cannot be negative");
        }
    }
}
