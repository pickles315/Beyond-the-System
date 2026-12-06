# Beyond the System — Development Roadmap

This is a living roadmap. The project is a slow-burn psychological horror mod for Minecraft Java 1.21.1 using NeoForge and Java 21. The world should feel as though it watches, remembers, and occasionally interacts with the player. Long stretches of normal gameplay are intentional; events should be uncommon, context-aware, and capable of remembering earlier encounters.

## Core systems
- Event memory: record past events, locations, messages, visits, playtime, and entity interactions.
- World awareness: recognize player-built structures, possible houses, frequently visited places, and player-placed blocks. House detection uses approximate heuristics.
- Unexplained events: preserve mystery; not every event needs an explanation.

## Selected events
- **Event 23 — The Observer** (`the_observer`): a featureless black, classic wide-arm player model that watches from roughly 40–70 blocks away, remains still, does not attack, and vanishes in a harmless, terrain-safe lightning effect when directly looked at. A rare house encounter may place it 5–15 blocks outside a detected house, never inside.
- **Event 25 — The Wrong Sign**: a sign appears unexpectedly and contains the player's Minecraft username.
- **Event 26 — The Familiar Structure**: very rarely duplicates a recognized player build elsewhere. The original must never be destroyed; the duplicate is independent. Any nearby movement effect must not genuinely disrupt player controls or multiplayer movement.
- **Event 27 — The Footsteps**: footsteps play behind the player, sometimes stopping with them and sometimes continuing briefly; no visible entity is required.
- **Event 48 — The Follower**: a rarer Observer-like appearance in previously visited locations, sometimes outside the player's view, with subtle behavior.

## IP system and privacy
- Safe IP is the default: one fictional documentation-range address per world, saved in world data and reused consistently. It requires no external lookup.
- Optional Real IP mode is disabled by default and requires explicit confirmation that an external lookup service receives the public IP. It is single-player only. Never persist, log, write to files, show to other players, or transmit the real IP to multiplayer servers. If lookup fails, fall back to Safe IP.

## Desktop integration and safety
- External event files go only in a dedicated folder on the player's Desktop.
- Only create or modify files inside that folder. Never alter unrelated files, silently delete unrelated files, or automatically open programs.
- Generated files must be identifiable, inspectable, removable, and cleanable through a dedicated cleanup option.
- Never include a real IP in generated files.

## Testing and configuration
- Expandable `/test` commands for event listing/info/triggering, external file tests, house/structure detection, memory inspection/reset, event history, and cooldown management.
- Tests bypass normal rarity/cooldowns and should not change normal event history unless explicitly requested.
- Eventually provide minimal player controls for event frequency, event toggles, external interactions, Desktop generation, Safe/Real IP, debugging, and multiplayer behavior.

## Technical requirements
Event conditions, cooldowns, event history, session memory, multiplayer handling, debug logging (without real IP), resource cleanup, and event prevention must be designed as shared systems.

## Development phases
1. **Project Setup:** NeoForge 1.21.1 project, Java 21, Gradle, GitHub, initial project structure.
2. **Core Systems:** event manager/registration, cooldowns, event history, world memory, initial world awareness.
3. **Testing System:** `/test`, event listing, internal/external event tests, world detection, memory/cooldown debugging.
4. **Initial Events:** Observer, Wrong Sign, Footsteps, rarity and behavior testing. (Implementation complete; build and in-game verification tracked in PHASE_4_PROGRESS.md.)
5. **Advanced Events:** Familiar Structure, Follower, house detection, expanded world awareness. (Implementation tracked in PHASE_5_PROGRESS.md.)
6. **External Integration:** dedicated Desktop folder, generated files, Safe IP, optional consent-based Real IP, single-player restriction, controls, cleanup.
7. **Expansion:** additional events, entity behavior, fourth-wall interactions, memory, and world awareness.

The roadmap is intentionally expandable. New ideas can be introduced at any stage, and existing features can be redesigned as development progresses.
