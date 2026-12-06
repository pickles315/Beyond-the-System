package com.beyondthesystem.events;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import com.beyondthesystem.entity.ModEntities;
import com.beyondthesystem.entity.ObserverEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Server-side effects for the first playable event set.
 * Effects are non-damaging and never replace player-placed blocks.
 */
public final class EventEffects {
    private static final Map<UUID, FootstepSequence> FOOTSTEPS = new HashMap<>();

    private EventEffects() {
    }

    public static boolean trigger(String eventId, ServerPlayer player) {
        return switch (eventId) {
            case "the_observer", "observer" -> spawnObserver(player, false);
            case "wrong_sign" -> placeWrongSign(player);
            case "footsteps" -> startFootsteps(player);
            case "familiar_structure", "follower" -> PhaseFiveEvents.trigger(eventId, player);
            default -> false;
        };
    }

    public static boolean triggerTest(String eventId, ServerPlayer player) {
        if ("the_observer".equals(eventId) || "observer".equals(eventId)) {
            return spawnObserver(player, true);
        }
        return trigger(eventId, player);
    }

    private static boolean spawnObserver(ServerPlayer player, boolean testSpawn) {
        ServerLevel level = player.serverLevel();
        Random random = new Random();
        double angle = random.nextDouble() * Math.PI * 2.0;
        double distance = testSpawn ? 14.0 + random.nextDouble() * 6.0
                : 42.0 + random.nextDouble() * 28.0;
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new BlockPos(x, player.blockPosition().getY(), z)
        );
        if (!level.hasChunkAt(ground) || !level.getBlockState(ground.below()).isSolid()
                || !level.getBlockState(ground).isAir()) {
            return false;
        }

        ObserverEntity figure = ModEntities.OBSERVER.get().create(level);
        if (figure == null) return false;
        figure.moveTo(ground.getX()+0.5,ground.getY(),ground.getZ()+0.5,(float)(random.nextDouble()*360.0),0.0F);
        figure.setNoGravity(true); figure.setInvulnerable(true); figure.setSilent(true);
        return level.addFreshEntity(figure);
    }

    public static void tickObservers(MinecraftServer server) {
        Set<UUID> checked = new HashSet<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer nearbyPlayer : level.players()) {
                for (ObserverEntity figure : level.getEntitiesOfClass(ObserverEntity.class,
                        nearbyPlayer.getBoundingBox().inflate(80.0, 40.0, 80.0))) {
                    if (!checked.add(figure.getUUID())) {
                        continue;
                    }
                    boolean noticed = false;
                    for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(figure) <= 70.0 * 70.0)) {
                        Vec3 direction = figure.position().add(0, 1.0, 0)
                                .subtract(player.getEyePosition()).normalize();
                        if (player.hasLineOfSight(figure) && player.getLookAngle().dot(direction) > 0.985) {
                            noticed = true;
                            break;
                        }
                    }
                    if (noticed) {
                        createHarmlessLightning(level, figure);
                        figure.discard();
                    } else if (figure.tickCount > 1200) {
                        figure.discard();
                    }
                }
            }
        }
    }

    private static void createHarmlessLightning(ServerLevel level, ObserverEntity figure) {
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.setVisualOnly(true);
            lightning.moveTo(figure.getX(), figure.getY(), figure.getZ());
            level.addFreshEntity(lightning);
        } else {
            level.sendParticles(ParticleTypes.FLASH, figure.getX(), figure.getY() + 1.0,
                    figure.getZ(), 1, 0, 0, 0, 0);
        }
    }

    private static boolean placeWrongSign(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        Random random = new Random();
        for (int attempt = 0; attempt < 32; attempt++) {
            int dx = random.nextInt(17) - 8;
            int dz = random.nextInt(17) - 8;
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            int y = level.getHeight(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos signPos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(signPos) || signPos.distSqr(origin) < 16.0
                    || !level.getBlockState(signPos).isAir()
                    || !level.getBlockState(signPos.below()).isSolid()) {
                continue;
            }

            BlockState state = Blocks.OAK_SIGN.defaultBlockState()
                    .setValue(StandingSignBlock.ROTATION, random.nextInt(16));
            if (!level.setBlock(signPos, state, 3)) {
                continue;
            }
            if (level.getBlockEntity(signPos) instanceof SignBlockEntity sign) {
                var text = sign.getFrontText()
                        .setMessage(0, Component.literal(player.getGameProfile().getName()))
                        .setMessage(1, Component.literal(""));
                sign.setText(text, true);
                sign.setChanged();
                level.sendBlockUpdated(signPos, state, state, 3);
                return true;
            }
            level.removeBlock(signPos, false);
        }
        return false;
    }

    private static boolean startFootsteps(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Random random = new Random();
        boolean continueAfterStop = random.nextBoolean();
        FOOTSTEPS.put(player.getUUID(), new FootstepSequence(
                1 + random.nextInt(6),
                continueAfterStop,
                30 + random.nextInt(61)
        ));
        playFootstepBehind(player, random, 0);
        return true;
    }

    public static void tickFootsteps(MinecraftServer server) {
        var iterator = FOOTSTEPS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            FootstepSequence sequence = entry.getValue();
            if (player == null || !player.isAlive()) {
                iterator.remove();
                continue;
            }

            boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
            if (!moving) {
                if (!sequence.continueAfterStop || sequence.stopTicksRemaining <= 0) {
                    iterator.remove();
                    continue;
                }
                sequence.stopTicksRemaining--;
            }

            sequence.ticksUntilNext--;
            if (sequence.ticksUntilNext <= 0) {
                playFootstepBehind(player, new Random(), sequence.stepIndex);
                sequence.stepIndex++;
                sequence.stepsRemaining--;
                sequence.ticksUntilNext = 9 + new Random().nextInt(5);
            }
            if (sequence.stepsRemaining <= 0) {
                iterator.remove();
            }
        }
    }

    private static void playFootstepBehind(ServerPlayer player, Random random, int stepIndex) {
        ServerLevel level = player.serverLevel();
        Vec3 forward = player.getLookAngle().multiply(1.0, 0.0, 1.0);
        if (forward.lengthSqr() < 1.0E-4) {
            forward = new Vec3(0.0, 0.0, 1.0);
        } else {
            forward = forward.normalize();
        }
        Vec3 sideways = new Vec3(-forward.z, 0.0, forward.x);
        double sideStep = (stepIndex % 2 == 0 ? -0.18 : 0.18)
                + (random.nextDouble() - 0.5) * 0.08;
        Vec3 soundPosition = player.position()
                .subtract(forward.scale(3.25 + stepIndex * 0.12))
                .add(sideways.scale(sideStep));
        BlockPos soundPos = BlockPos.containing(soundPosition);
        if (!level.hasChunkAt(soundPos)) {
            return;
        }

        BlockPos underPlayer = player.blockPosition().below();
        var surfaceState = level.getBlockState(underPlayer);
        var soundType = surfaceState.getSoundType();
        level.playSound(null, soundPos, soundType.getStepSound(), SoundSource.BLOCKS,
                soundType.getVolume(), soundType.getPitch() * (0.94F + random.nextFloat() * 0.12F));
    }

    private static final class FootstepSequence {
        private int ticksUntilNext;
        private int stepsRemaining;
        private final boolean continueAfterStop;
        private int stopTicksRemaining;
        private int stepIndex;

        private FootstepSequence(int stepsRemaining, boolean continueAfterStop, int stopTicksRemaining) {
            this.stepsRemaining = stepsRemaining;
            this.continueAfterStop = continueAfterStop;
            this.stopTicksRemaining = stopTicksRemaining;
        }
    }
}
