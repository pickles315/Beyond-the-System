# Phase 5 — Advanced Events and World Awareness

## Status
Implementation is in the repository. The GitHub Actions build has succeeded for recent main-branch commits, but the latest Follower parsing fix needs a fresh CI result and in-game verification.

## Implemented
- Player-built structure recognition from recorded player block placements, grouped into nearby clusters.
- Approximate house-like detection using a minimum placement count and bounding dimensions.
- `/test world detect_structure` and `/test world detect_house` report results for the executing player and current dimension.
- The Familiar Structure creates a separate copy elsewhere, with bounds on dimensions and block count. It copies only loaded, solid-rendering blocks without block entities or fluids, checks candidate destinations, and leaves the original untouched.
- The Follower chooses from the player's previously visited chunks and attempts to appear outside the player's immediate view.
- Natural event selection includes both Phase 5 encounters at low weight.
- Test commands: `/test event internal familiar_structure` and `/test event internal follower`. Test effects bypass normal cooldowns and do not write event history.

## Important implementation details and limitations
- Only blocks placed while the mod was installed and recording placement events can be recognized.
- House detection is approximate; it is not a full house or structure understanding system.
- Familiar Structure excludes containers, block entities, fluids, and non-solid/decorative blocks. A copy may therefore be incomplete by design.
- The Follower requires a suitable previously visited chunk that is currently loaded; it may fail to spawn if no candidate is available.
- A bug in parsing the saved visited-chunk key was corrected after review. The updated code must pass CI and be tested in-game before the Follower is considered verified.
- No Desktop files, external services, IP lookups, or Phase 6 integration are implemented.

## In-game test checklist
1. Install the latest build in Minecraft Java 1.21.1 with the project's NeoForge version.
2. Build a small house after installing the mod (at least 28 recorded placed blocks, roughly 5 blocks wide and 3 blocks tall).
3. Run `/test world detect_structure` and `/test world detect_house`.
4. Run `/test event internal familiar_structure` in an open area. Confirm a copy appears elsewhere and the original remains unchanged.
5. Visit several chunks and allow the visit recorder to sample them. Run `/test event internal follower`; confirm it can select a previously visited place and appears outside the immediate view when possible.
6. Confirm both events are non-aggressive and test triggers do not change cooldowns or event history.
7. Test with a second player present to check that the effects remain appropriately scoped.
