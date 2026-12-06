# Phase 5 — Advanced Events

## Status
Implementation committed; CI build and in-game verification are pending.

## Implemented
- Player-built structure recognition from recorded block placements, grouped into nearby build clusters.
- Heuristic house detection: at least 28 recorded placements with minimum horizontal and vertical dimensions.
- `/test world detect_structure` and `/test world detect_house` report results for the executing player and current dimension.
- The Familiar Structure duplicates a recognized build elsewhere. It copies only currently loaded, solid-rendering blocks without block entities or fluids, applies strict size limits, checks that destinations are empty and supported, and leaves the original untouched.
- The Follower uses a previously visited chunk belonging to the player and attempts to appear outside the player's immediate view.
- Both Phase 5 events can be triggered with `/test event internal familiar_structure` and `/test event internal follower`. Test triggers bypass rarity/cooldowns and do not write event history.
- Natural event selection now includes both encounters at low weight.

## Limitations
- Only blocks placed while the mod was installed and recording placement events can be recognized.
- House detection is approximate.
- Familiar Structure copies safe solid-rendering blocks only; containers, block entities, fluids, and decorative non-solid blocks are excluded.
- No Desktop files, external services, IP lookups, or Phase 6 integration are used.

## In-game test checklist
1. Build a small house after installing the mod (at least 28 placed blocks, about 5 blocks wide and 3 blocks tall).
2. Run `/test world detect_structure` and `/test world detect_house`.
3. Run `/test event internal familiar_structure` in an open area. Confirm the copy appears elsewhere and the original is unchanged.
4. Visit several chunks, wait for the visit recorder, then run `/test event internal follower`. It should appear in a previously visited loaded chunk, outside your immediate view when possible.
5. Confirm both events are non-aggressive and test triggers do not change cooldowns or event history.
