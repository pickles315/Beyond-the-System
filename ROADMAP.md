# Beyond the System — Development Roadmap

A living roadmap for a slow-burn psychological horror mod for Minecraft Java Edition 1.21.1, built with NeoForge and Java 21. The world should feel as though it watches, remembers, and occasionally interacts with the player. Long stretches of normal gameplay are intentional; encounters should be uncommon, context-aware, and capable of remembering earlier events.

## Current project status

- **Phases 1–5:** Core implementation is in the repository.
- **Current scope:** The roadmap currently ends at Phase 5. There are no scheduled Phase 6 or later features.
- **Scope:** The current project is single-player only. Multiplayer support is not part of the roadmap.
- **Verification:** GitHub CI confirms compilation for successful workflow runs. In-game behavior still needs systematic testing in a real Minecraft 1.21.1 NeoForge client.

A phase being implemented does not automatically mean every gameplay edge case has been verified. See each phase's progress file for limitations and test checklists.

## Phase 1 — Project Setup

**Status: Implemented**

- Minecraft Java Edition 1.21.1, NeoForge, and Java 21.
- Gradle project and wrapper.
- Mod entry point, metadata, and initial source structure.
- GitHub repository and automated build workflow.

## Phase 2 — Core Systems

**Status: Implemented**

- Central event definitions and registry.
- Server-side event manager and per-player cooldown tracking.
- Persistent world memory using Minecraft SavedData.
- Event history, player playtime, visited-chunk records, and bounded player block-placement samples.
- Server-side tracking of player block placements and chunk visits.

## Phase 3 — Testing and Debugging System

**Status: Implemented; in-game verification recommended**

Operator-only `/test` command tree (permission level 2):

- `/test event list` and `/test event info <event>`.
- `/test event internal <event>` for event testing.
- `/test world detect_house`, `detect_structure`, and `show_memory`.
- `/test system show_events`, `reset_memory`, and `clear_cooldowns`.
- External test-command placeholders are not part of the current roadmap and are not an active development target.
- Test triggers bypass normal cooldowns and do not add to event history.
- Memory reset affects only the mod's own saved data, not Minecraft builds or unrelated files.

## Phase 4 — Initial Events

**Status: Implemented; in-game verification recommended**

- **The Observer:** distant, still, non-aggressive figure; disappears when noticed with a visual-only lightning effect; expires automatically.
- **The Wrong Sign:** attempts to place an oak sign with the triggering player's username without replacing existing terrain.
- **The Footsteps:** positional, unseen footsteps with varied timing and behavior when the player stops.
- Natural encounters are Survival-only, uncommon, weighted toward footsteps, and use per-player event cooldowns.
- Successful natural encounters are recorded in world memory.

## Phase 5 — Advanced Events and World Awareness

**Status: Implemented; in-game verification recommended**

- Player-built structure recognition based on recorded player placements, grouped into nearby clusters.
- Approximate house-like detection based on placement count and dimensions.
- **The Familiar Structure:** creates a separate, bounded copy of a recognized build at a candidate location. The original is not intentionally modified. Only safe solid-rendering blocks are copied; block entities, fluids, and unsupported decorative blocks are excluded.
- **The Follower:** uses a previously visited chunk belonging to the player and tries to appear outside the player's immediate view.
- Natural event selection includes both advanced events at low weight.
- Test commands: `/test event internal familiar_structure` and `/test event internal follower`.

### Phase 5 limitations to keep visible

- The structure detector only knows about blocks placed while the mod was installed and recording placement events; it does not scan all historical builds.
- House detection is heuristic, not a true architectural understanding.
- Structure copying is deliberately conservative and has size and destination checks.
- A recent fix corrected parsing of saved visited-chunk keys for the Follower. Verify this behavior in-game after building the latest commit.

## Current development focus

With Phases 1–5 implemented, the next work should focus on testing, debugging, balancing, and improving the systems and events already in the mod. New numbered phases can be planned later if the project needs them; no Phase 6 or later scope is currently approved.

## Shared technical and design requirements

- Preserve the slow-burn pacing: ordinary gameplay should remain the norm.
- Keep event conditions, cooldowns, event history, and core systems centralized.
- The current project is single-player only; multiplayer support is explicitly out of scope.
- Avoid damaging or destructive event effects. The Observer and Follower are non-aggressive.
- Never destroy or overwrite player builds as an event effect.
- Keep debug output useful without exposing private information.
- Bound stored data and avoid expensive full-world scans.
- Test commands should bypass rarity/cooldowns without changing normal history unless explicitly requested.

## Verification checklist

Before calling the early phases fully gameplay-verified:

1. Build and launch the mod in Minecraft 1.21.1 with the intended NeoForge version.
2. Run every internal event test command and confirm the visible/audio effect.
3. Confirm test triggers do not change normal cooldowns or event history.
4. Confirm natural events are rare, Survival-only, and do not spam.
5. Build a structure after installing the mod; test detection and the Familiar Structure copy.
6. Visit multiple chunks; test the Follower's previous-visit selection.

The roadmap can expand as development continues. Features should be marked implemented only when code exists, and verified only after the relevant in-game tests pass.
