package com.beyondthesystem.events;

import com.beyondthesystem.BeyondTheSystem;
import com.beyondthesystem.data.WorldMemory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = BeyondTheSystem.MOD_ID)
public final class CoreEventHandlers {
    private CoreEventHandlers() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        EventManager.get(event.getServer()).tick(event.getServer());
    }

    @SubscribeEvent
    public static void onPlayerBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        String blockId = BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock()).toString();
        WorldMemory.get(level).recordPlacedBlock(player, blockId, event.getPos());
    }
}
