package com.beyondthesystem.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * World-persistent memory shared by all dimensions through the Overworld's
 * data storage. Stores gameplay facts only; it never stores network addresses
 * or other external identifying information.
 */
public final class WorldMemory extends SavedData {
    private static final String DATA_NAME = "beyondthesystem_world_memory";
    private static final int MAX_EVENT_HISTORY = 512;
    private static final int MAX_PLACED_BLOCK_SAMPLES = 4096;
    private static final int MAX_VISITED_CHUNKS = 8192;

    public static final Factory<WorldMemory> FACTORY =
            new Factory<>(WorldMemory::new, WorldMemory::load, null);

    private final List<CompoundTag> eventHistory = new ArrayList<>();
    private final List<CompoundTag> placedBlockSamples = new ArrayList<>();
    private final Set<String> visitedChunks = new HashSet<>();
    private final Map<String, Integer> placedBlockCounts = new HashMap<>();
    private final Map<String, Long> playerPlaytimeTicks = new HashMap<>();

    public static WorldMemory get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public static WorldMemory get(ServerLevel level) {
        return get(level.getServer());
    }

    public void recordEvent(String eventId, UUID playerId, ResourceKey<Level> dimension,
                            BlockPos position, long gameTime) {
        CompoundTag entry = new CompoundTag();
        entry.putString("event_id", eventId);
        entry.putString("player", playerId.toString());
        entry.putString("dimension", dimension.location().toString());
        entry.putInt("x", position.getX());
        entry.putInt("y", position.getY());
        entry.putInt("z", position.getZ());
        entry.putLong("game_time", gameTime);

        eventHistory.add(entry);
        while (eventHistory.size() > MAX_EVENT_HISTORY) {
            eventHistory.remove(0);
        }
        setDirty();
    }

    public void recordVisitedChunk(ServerPlayer player) {
        String key = player.getUUID() + "|" + player.level().dimension().location()
                + "|" + player.chunkPosition().x + "|" + player.chunkPosition().z;
        if (visitedChunks.add(key)) {
            trimSet(visitedChunks, MAX_VISITED_CHUNKS);
            setDirty();
        }
    }

    public void addPlaytimeTick(UUID playerId) {
        String key = playerId.toString();
        playerPlaytimeTicks.merge(key, 1L, Long::sum);
        setDirty();
    }

    public long getPlaytimeTicks(UUID playerId) {
        return playerPlaytimeTicks.getOrDefault(playerId.toString(), 0L);
    }

    public void recordPlacedBlock(ServerPlayer player, String blockId, BlockPos position) {
        placedBlockCounts.merge(blockId, 1, Integer::sum);

        CompoundTag sample = new CompoundTag();
        sample.putString("player", player.getUUID().toString());
        sample.putString("block", blockId);
        sample.putString("dimension", player.level().dimension().location().toString());
        sample.putInt("x", position.getX());
        sample.putInt("y", position.getY());
        sample.putInt("z", position.getZ());

        placedBlockSamples.add(sample);
        while (placedBlockSamples.size() > MAX_PLACED_BLOCK_SAMPLES) {
            placedBlockSamples.remove(0);
        }
        setDirty();
    }

    public int getPlacedBlockCount(String blockId) {
        return placedBlockCounts.getOrDefault(blockId, 0);
    }

    public int getVisitedChunkCount() {
        return visitedChunks.size();
    }

    public List<String> getVisitedChunkKeys(UUID playerId, String dimension) {
        String prefix = playerId + "|" + dimension + "|";
        return visitedChunks.stream().filter(key -> key.startsWith(prefix)).toList();
    }

    public int getEventHistorySize() {
        return eventHistory.size();
    }

    public int getPlacedBlockSampleCount() {
        return placedBlockSamples.size();
    }

    public int getRememberedPlayerCount() {
        return (int) playerPlaytimeTicks.keySet().stream().distinct().count();
    }

    public void clearAllMemory() {
        eventHistory.clear();
        placedBlockSamples.clear();
        visitedChunks.clear();
        placedBlockCounts.clear();
        playerPlaytimeTicks.clear();
        setDirty();
    }

    public List<CompoundTag> getRecentEventHistory() {
        return eventHistory.stream().map(CompoundTag::copy).toList();
    }

    public List<CompoundTag> getPlacedBlockSamples() {
        return placedBlockSamples.stream().map(CompoundTag::copy).toList();
    }

    private static void trimSet(Set<String> values, int maximum) {
        if (values.size() <= maximum) {
            return;
        }
        var iterator = values.iterator();
        while (values.size() > maximum && iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
    }

    public static WorldMemory load(CompoundTag tag, HolderLookup.Provider registries) {
        WorldMemory memory = new WorldMemory();

        ListTag events = tag.getList("event_history", Tag.TAG_COMPOUND);
        for (int i = 0; i < events.size(); i++) {
            memory.eventHistory.add(events.getCompound(i).copy());
        }
        while (memory.eventHistory.size() > MAX_EVENT_HISTORY) {
            memory.eventHistory.remove(0);
        }

        ListTag placements = tag.getList("placed_block_samples", Tag.TAG_COMPOUND);
        for (int i = Math.max(0, placements.size() - MAX_PLACED_BLOCK_SAMPLES);
             i < placements.size(); i++) {
            CompoundTag sample = placements.getCompound(i).copy();
            memory.placedBlockSamples.add(sample);
            String blockId = sample.getString("block");
            memory.placedBlockCounts.merge(blockId, 1, Integer::sum);
        }

        ListTag visits = tag.getList("visited_chunks", Tag.TAG_STRING);
        for (int i = 0; i < visits.size(); i++) {
            memory.visitedChunks.add(visits.getString(i));
        }
        trimSet(memory.visitedChunks, MAX_VISITED_CHUNKS);

        CompoundTag playtime = tag.getCompound("player_playtime_ticks");
        for (String key : playtime.getAllKeys()) {
            memory.playerPlaytimeTicks.put(key, playtime.getLong(key));
        }

        return memory;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag events = new ListTag();
        eventHistory.forEach(entry -> events.add(entry.copy()));
        tag.put("event_history", events);

        ListTag placements = new ListTag();
        placedBlockSamples.forEach(entry -> placements.add(entry.copy()));
        tag.put("placed_block_samples", placements);

        ListTag visits = new ListTag();
        visitedChunks.forEach(value -> visits.add(net.minecraft.nbt.StringTag.valueOf(value)));
        tag.put("visited_chunks", visits);

        CompoundTag playtime = new CompoundTag();
        playerPlaytimeTicks.forEach(playtime::putLong);
        tag.put("player_playtime_ticks", playtime);

        return tag;
    }
}
