package com.beyondthesystem.events;

import com.beyondthesystem.data.WorldMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Runtime event coordinator. It owns cooldown decisions and forwards
 * successful natural encounters to persistent world memory.
 */
public final class EventManager {
    private static final Map<MinecraftServer, EventManager> INSTANCES = new WeakHashMap<>();

    private final Map<String, Long> cooldowns = new HashMap<>();
    private long serverTick;

    private EventManager() {
    }

    public static EventManager get(MinecraftServer server) {
        synchronized (INSTANCES) {
            return INSTANCES.computeIfAbsent(server, ignored -> new EventManager());
        }
    }

    public void tick(MinecraftServer server) {
        serverTick++;
        EventEffects.tickObservers(server);
        EventEffects.tickFootsteps(server);
        WorldMemory memory = WorldMemory.get(server);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            memory.addPlaytimeTick(player.getUUID());

            if (player.tickCount % 200 == 0) {
                memory.recordVisitedChunk(player);
            }

            if (player.tickCount % 1200 == 0
                    && player.gameMode.getGameModeForPlayer() == net.minecraft.world.level.GameType.SURVIVAL
                    && server.overworld().random.nextInt(240) == 0) {
                List<String> naturalEvents = List.of("the_observer", "wrong_sign", "footsteps", "footsteps", "footsteps",
                        "familiar_structure", "follower");
                String selected = naturalEvents.get(server.overworld().random.nextInt(naturalEvents.size()));
                if (canTrigger(selected, player.getUUID())
                        && EventEffects.trigger(selected, player)) {
                    trigger(selected, player);
                }
            }
        }
    }

    public boolean canTrigger(String eventId, UUID playerId) {
        EventDefinition definition = EventRegistry.get(eventId).orElse(null);
        if (definition == null) {
            return false;
        }

        long readyAt = cooldowns.getOrDefault(cooldownKey(eventId, playerId), 0L);
        return serverTick >= readyAt;
    }

    /**
     * Records a normal trigger only if the definition exists and its
     * per-player cooldown has elapsed. Returns false when it is rejected.
     */
    public boolean trigger(String eventId, ServerPlayer player) {
        EventDefinition definition = EventRegistry.get(eventId).orElse(null);
        if (definition == null || !canTrigger(eventId, player.getUUID())) {
            return false;
        }

        recordTrigger(definition, player);
        cooldowns.put(cooldownKey(eventId, player.getUUID()),
                serverTick + definition.cooldownTicks());
        return true;
    }

    /**
     * Test entry point. It bypasses rarity/cooldowns and can optionally avoid
     * changing persistent event history.
     */
    public boolean forceTrigger(String eventId, ServerPlayer player, boolean recordHistory) {
        EventDefinition definition = EventRegistry.get(eventId).orElse(null);
        if (definition == null) {
            return false;
        }

        if (recordHistory) {
            recordTrigger(definition, player);
        }
        return true;
    }

    private void recordTrigger(EventDefinition definition, ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        WorldMemory.get(level).recordEvent(
                definition.id(),
                player.getUUID(),
                level.dimension(),
                BlockPos.containing(player.position()),
                level.getGameTime()
        );
    }

    public void clearCooldowns() {
        cooldowns.clear();
    }

    public long getServerTick() {
        return serverTick;
    }

    public int getActiveCooldownCount() {
        return cooldowns.size();
    }

    private static String cooldownKey(String eventId, UUID playerId) {
        return eventId + "|" + playerId;
    }
}
