# Phase 3 — Testing and Debugging System

The `/test` command tree is registered on NeoForge's server command dispatcher and requires permission level 2 (operator/cheats).

## Commands

- `/test` — show the command groups.
- `/test event list` — list registered event definitions.
- `/test event info <event>` — display metadata for an event.
- `/test event internal <event>` — submit an internal event test request.
- `/test event external desktop_file` — report the Phase 6 status without creating files.
- `/test event external connection_log` — report the Phase 6 status without creating files.
- `/test event external corrupted_file` — report the Phase 6 status without creating files.
- `/test world detect_house` — report the current house-detection implementation status.
- `/test world detect_structure` — report the current structure-recognition implementation status.
- `/test world show_memory` — display persistent memory statistics.
- `/test system show_events` — show the most recent recorded event history.
- `/test system reset_memory` — clear the mod's saved event and world memory.
- `/test system clear_cooldowns` — clear runtime event cooldowns.

## Important current behavior

The internal event test command validates the event and submits a test request through the event manager. It deliberately does not modify persistent event history or cooldowns. Actual event effects are not implemented until later phases, so the command reports that the request was accepted rather than pretending an entity, sound, or sign appeared.

External tests are placeholders until Phase 6. They do not create files, open programs, or contact external services.

House and structure detection are also placeholders. The current command reports that placement samples are being collected; it does not claim that a house or structure has been detected.

## Memory reset

The reset command clears only the mod's own `WorldMemory` data: event history, visited chunks, playtime counters, and block-placement samples. It does not delete Minecraft builds, player data, or files outside the world save.

## Permissions

Commands require permission level 2 so regular players cannot accidentally erase saved memory or invoke development-only utilities.
