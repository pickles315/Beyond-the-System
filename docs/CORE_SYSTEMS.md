# Core Systems — Phase 2

Phase 2 establishes shared infrastructure. It does not implement the horror event effects yet.

## Event definitions and registry

Each event has a stable ID, display name, category, cooldown duration, rarity weight, and description. Definitions are centralized in `EventRegistry`. The initial catalogue contains the five events selected in the roadmap:

- `observer`
- `wrong_sign`
- `familiar_structure`
- `footsteps`
- `follower`

Rarity weights are metadata for a future scheduler; they do not cause events to trigger in this phase.

## Event manager

`EventManager` is created per running Minecraft server. It tracks server ticks and per-player event cooldowns, checks whether an event may trigger, and records successful triggers in world memory.

The normal trigger path respects cooldowns. The test trigger path bypasses cooldowns and only records event history when explicitly requested. Event effects are intentionally separate and will be added in later phases.

## Persistent world memory

`WorldMemory` is a `SavedData` object attached to the Overworld data storage, so it is shared across dimensions and saved with the world.

Current stored information:

- Recent event history, including event ID, player UUID, dimension, position, and world game time.
- Visited chunks, tracked per player and dimension.
- Per-player playtime in ticks.
- A bounded sample of player-placed blocks, including block ID, player UUID, dimension, and position.

The stored collections have limits to prevent unbounded growth. Real IP addresses and other network lookup data are not part of this system.

## Initial world awareness

Player block placements are observed through NeoForge's server-side block placement event. The data is only recorded for placements attributed to a player. This is a foundation for later structure and house heuristics; it does not claim to detect houses or structures yet.

Player chunk visits are sampled every 200 player ticks. This gives later events a lightweight record of places the player has visited without scanning entire worlds.

## Not implemented yet

- Random event scheduling and rarity rolls.
- House or structure recognition.
- Event-specific behavior.
- Desktop integration or IP lookup.
- Commands and test interface (Phase 3).
