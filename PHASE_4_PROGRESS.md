# Phase 4 — Initial Events

## Status
Implementation is committed and the GitHub Actions Java 21 build passed for commit dbadf6bfbc4c8a94ac3ecb5b6986d44f20939343. In-game behavior still needs to be tested in Minecraft 1.21.1 with NeoForge.

## Implemented
- The Observer (the_observer): spawns a motionless, dark, custom Steve-proportioned player model about 42–70 blocks away. It is invulnerable, silent, does not attack, and expires after 60 seconds. Looking directly at it removes it and creates a visual-only lightning strike, avoiding lightning damage and fire.
- The Wrong Sign (wrong_sign): attempts to place an oak sign in a nearby air block with a solid support block. It writes the triggering player's Minecraft username. It will not replace plants, blocks, or other existing terrain.
- The Footsteps (footsteps): plays footsteps behind the player with varied pitch/volume and timed follow-up sounds. Some sequences stop when the player stops; others continue briefly.
- Natural encounters are uncommon, survival-only, weighted toward footsteps, and use per-player event cooldowns. Successful natural encounters are written to world memory.
- /test event internal <id> triggers the three Phase 4 effects without changing normal cooldowns or event history. Phase 5 events remain registered for visibility but cannot be triggered as Phase 4 effects.
- Event ID for The Observer matches the roadmap: the_observer.

## Not included in Phase 4
- House detection and house-specific Observer placement.
- The Familiar Structure and The Follower.
- Desktop file generation, IP lookup, and external integrations.

## Verification still required
1. GitHub Actions ./gradlew build: PASSED (run 47691156396).
2. Load the JAR in a Minecraft 1.21.1 NeoForge client.
3. Test /test event internal the_observer, /test event internal wrong_sign, and /test event internal footsteps.
4. Confirm Observer appearance/disappearance, sign placement and username, and footsteps timing in-game.
5. Let the world run in Survival to confirm natural rarity and cooldown behavior.

A successful CI build confirms compilation, not visual or gameplay behavior.