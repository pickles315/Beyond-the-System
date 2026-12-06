package com.beyondthesystem.events;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Central catalogue of event definitions. The registry contains metadata only;
 * it does not cause events to happen.
 */
public final class EventRegistry {
    private static final Map<String, EventDefinition> DEFINITIONS = createDefinitions();

    private EventRegistry() {
    }

    private static Map<String, EventDefinition> createDefinitions() {
        Map<String, EventDefinition> definitions = new LinkedHashMap<>();

        register(definitions, new EventDefinition(
                "the_observer", "The Observer", EventCategory.INTERNAL,
                24_000, 1, "A distant, motionless figure that watches the player."
        ));
        register(definitions, new EventDefinition(
                "wrong_sign", "The Wrong Sign", EventCategory.INTERNAL,
                48_000, 1, "An unexpected sign containing the player's username."
        ));
        register(definitions, new EventDefinition(
                "familiar_structure", "The Familiar Structure", EventCategory.INTERNAL,
                144_000, 1, "A rare independent duplicate of a recognized player build."
        ));
        register(definitions, new EventDefinition(
                "footsteps", "The Footsteps", EventCategory.INTERNAL,
                12_000, 3, "Unseen footsteps that may respond to the player's movement."
        ));
        register(definitions, new EventDefinition(
                "follower", "The Follower", EventCategory.INTERNAL,
                96_000, 1, "A rare Observer-like appearance in a previously visited place."
        ));

        return Collections.unmodifiableMap(definitions);
    }

    private static void register(Map<String, EventDefinition> target, EventDefinition definition) {
        if (target.putIfAbsent(definition.id(), definition) != null) {
            throw new IllegalStateException("Duplicate event id: " + definition.id());
        }
    }

    public static Optional<EventDefinition> get(String id) {
        return Optional.ofNullable(DEFINITIONS.get(id));
    }

    public static Collection<EventDefinition> all() {
        return DEFINITIONS.values();
    }

    public static int size() {
        return DEFINITIONS.size();
    }
}
