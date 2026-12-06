package com.beyondthesystem.commands;

import com.beyondthesystem.BeyondTheSystem;
import com.beyondthesystem.data.WorldMemory;
import com.beyondthesystem.events.EventDefinition;
import com.beyondthesystem.events.EventEffects;
import com.beyondthesystem.events.EventManager;
import com.beyondthesystem.events.EventRegistry;
import com.beyondthesystem.events.PhaseFiveEvents;
import com.beyondthesystem.events.StructureDetector;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Locale;
import java.util.List;

@EventBusSubscriber(modid = BeyondTheSystem.MOD_ID)
public final class TestCommands {
    private TestCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("test")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Beyond the System test commands: /test event, /test world, /test system"),
                                    false
                            );
                            return 1;
                        })
                        .then(Commands.literal("event")
                                .then(Commands.literal("list")
                                        .executes(context -> listEvents(context.getSource())))
                                .then(Commands.literal("info")
                                        .then(Commands.argument("event", StringArgumentType.word())
                                                .executes(context -> eventInfo(
                                                        context.getSource(),
                                                        StringArgumentType.getString(context, "event")
                                                ))))
                                .then(Commands.literal("internal")
                                        .then(Commands.argument("event", StringArgumentType.word())
                                                .suggests((context, builder) -> {
                                                    for (EventDefinition definition : EventRegistry.all()) {
                                                        builder.suggest(definition.id());
                                                    }
                                                    return builder.buildFuture();
                                                })
                                                .executes(context -> triggerInternal(
                                                        context.getSource(),
                                                        StringArgumentType.getString(context, "event")
                                                ))))
                                .then(Commands.literal("external")
                                        .then(Commands.literal("desktop_file")
                                                .executes(context -> externalNotReady(context.getSource(), "Desktop file generation")))
                                        .then(Commands.literal("connection_log")
                                                .executes(context -> externalNotReady(context.getSource(), "Connection log generation")))
                                        .then(Commands.literal("corrupted_file")
                                                .executes(context -> externalNotReady(context.getSource(), "Generated text file testing")))))
                        .then(Commands.literal("world")
                                .then(Commands.literal("detect_house")
                                        .executes(context -> detectBuild(context.getSource(), true)))
                                .then(Commands.literal("detect_structure")
                                        .executes(context -> detectBuild(context.getSource(), false)))
                                .then(Commands.literal("show_memory")
                                        .executes(context -> showMemory(context.getSource()))))
                        .then(Commands.literal("system")
                                .then(Commands.literal("show_events")
                                        .executes(context -> showEventHistory(context.getSource())))
                                .then(Commands.literal("reset_memory")
                                        .executes(context -> resetMemory(context.getSource())))
                                .then(Commands.literal("clear_cooldowns")
                                        .executes(context -> clearCooldowns(context.getSource()))))
        );
    }

    private static int listEvents(net.minecraft.commands.CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("Registered events (" + EventRegistry.size() + "):"), false);
        for (EventDefinition definition : EventRegistry.all()) {
            source.sendSuccess(() -> Component.literal(
                    "• " + definition.id() + " — " + definition.displayName()
                            + " [" + definition.category().name().toLowerCase(Locale.ROOT) + "]"
            ), false);
        }
        return EventRegistry.size();
    }

    private static int eventInfo(net.minecraft.commands.CommandSourceStack source, String id) {
        EventDefinition definition = EventRegistry.get(id.toLowerCase(Locale.ROOT)).orElse(null);
        if (definition == null) {
            source.sendFailure(Component.literal("Unknown event: " + id + ". Use /test event list."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Event: " + definition.displayName()), false);
        source.sendSuccess(() -> Component.literal("ID: " + definition.id()), false);
        source.sendSuccess(() -> Component.literal("Category: " + definition.category()), false);
        source.sendSuccess(() -> Component.literal("Rarity weight: " + definition.rarityWeight()), false);
        source.sendSuccess(() -> Component.literal("Cooldown: " + definition.cooldownTicks() + " ticks"), false);
        source.sendSuccess(() -> Component.literal("Description: " + definition.description()), false);
        source.sendSuccess(() -> Component.literal("Implementation: " + (List.of("the_observer", "wrong_sign", "footsteps", "familiar_structure", "follower").contains(definition.id()) ? "implemented" : "planned for a later phase")), false);
        return 1;
    }

    private static int triggerInternal(net.minecraft.commands.CommandSourceStack source, String id) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Run this command in-game as a player."));
            return 0;
        }

        EventDefinition definition = EventRegistry.get(id.toLowerCase(Locale.ROOT)).orElse(null);
        if (definition == null || definition.category().name().equals("EXTERNAL")) {
            source.sendFailure(Component.literal("Unknown internal event: " + id + ". Use /test event list."));
            return 0;
        }

        if (!List.of("the_observer", "wrong_sign", "footsteps", "familiar_structure", "follower").contains(definition.id())) {
            source.sendFailure(Component.literal(definition.displayName() + " is not an internal test event."));
            return 0;
        }
        boolean created = definition.id().equals("follower")
                ? PhaseFiveEvents.spawnFollowerForTest(player)
                : EventEffects.triggerTest(definition.id(), player);
        if (!created) {
            source.sendFailure(Component.literal("The event could not be created here. Try a more open area."));
            return 0;
        }
        boolean accepted = EventManager.get(player.serverLevel().getServer()).forceTrigger(definition.id(), player, false);
        if (!accepted) {
            source.sendFailure(Component.literal("The event effect occurred, but its test request could not be recorded."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
                definition.displayName() + " test effect created. Cooldowns and event history were not changed."
        ), false);
        return 1;
    }

    private static int externalNotReady(net.minecraft.commands.CommandSourceStack source, String feature) {
        source.sendSuccess(() -> Component.literal(
                feature + " is planned for Phase 6. No files or external connections were created."
        ), false);
        return 1;
    }

    private static int detectBuild(net.minecraft.commands.CommandSourceStack source, boolean houseOnly) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Run this command in-game as a player."));
            return 0;
        }
        var build = StructureDetector.detect(player, houseOnly ? 28 : 12);
        if (build == null || (houseOnly && !build.houseLike())) {
            source.sendFailure(Component.literal(houseOnly
                    ? "No house-like player build detected in recorded placement history."
                    : "No recognizable player-built structure found in recorded placement history."));
            return 0;
        }
        int usable = StructureDetector.countUsableBlocks(player.serverLevel(), build);
        source.sendSuccess(() -> Component.literal((houseOnly ? "House-like build" : "Player structure")
                + " detected: " + build.size() + " placed blocks; safe-copy blocks: " + usable
                + "; dimensions: " + build.width() + " x " + build.height() + " x " + build.depth() + "."), false);
        return build.size();
    }

    private static int showMemory(net.minecraft.commands.CommandSourceStack source) {
        WorldMemory memory = WorldMemory.get(source.getServer());
        source.sendSuccess(() -> Component.literal("Beyond the System — World Memory"), false);
        source.sendSuccess(() -> Component.literal("Recorded event encounters: " + memory.getEventHistorySize()), false);
        source.sendSuccess(() -> Component.literal("Visited player-chunks: " + memory.getVisitedChunkCount()), false);
        source.sendSuccess(() -> Component.literal("Stored block-placement samples: " + memory.getPlacedBlockSampleCount()), false);
        source.sendSuccess(() -> Component.literal("Remembered players: " + memory.getRememberedPlayerCount()), false);
        return 1;
    }

    private static int showEventHistory(net.minecraft.commands.CommandSourceStack source) {
        WorldMemory memory = WorldMemory.get(source.getServer());
        var history = memory.getRecentEventHistory();
        source.sendSuccess(() -> Component.literal("Event history: " + history.size() + " recorded encounter(s)."), false);

        int start = Math.max(0, history.size() - 10);
        for (int i = start; i < history.size(); i++) {
            var entry = history.get(i);
            String line = entry.getString("event_id")
                    + " at " + entry.getString("dimension")
                    + " (" + entry.getInt("x") + ", " + entry.getInt("y") + ", " + entry.getInt("z") + ")";
            source.sendSuccess(() -> Component.literal(line), false);
        }
        return history.size();
    }

    private static int resetMemory(net.minecraft.commands.CommandSourceStack source) {
        WorldMemory.get(source.getServer()).clearAllMemory();
        source.sendSuccess(() -> Component.literal(
                "World memory cleared: event history, visited chunks, playtime, and placement samples were reset."
        ), true);
        return 1;
    }

    private static int clearCooldowns(net.minecraft.commands.CommandSourceStack source) {
        EventManager.get(source.getServer()).clearCooldowns();
        source.sendSuccess(() -> Component.literal("All active event cooldowns were cleared."), true);
        return 1;
    }
}
