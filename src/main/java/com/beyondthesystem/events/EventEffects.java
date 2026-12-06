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
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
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
    private static final String OBSERVER_TAG = "beyondthesystem_observer";
    private static final Map<UUID, FootstepSequence> FOOTSTEPS = new HashMap<>();

    private EventEffects() {
    }

    public static boolean trigger(String eventId, ServerPlayer player) {
        return switch (eventId) {
            case "the_observer", "observer" -> spawnObserver(player);
            case "wrong_sign" -> placeWrongSign(player);
            case "footsteps" -> startFootsteps(player);
            default -> false;
        };
    }

    private static boolean spawnObserver(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Random random = new Random();
        double angle = random.nextDouble() * Math.PI * 2.0;
        double distance = 42.0 + random.nextDouble() * 28.0;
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

        ArmorStand figure = new ArmorStand(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5);
        figure.addTag(OBSERVER_TAG);
        figure.setNoGravity(true);
        figure.setInvulnerable(true);
        figure.setSilent(true);
        figure.setShowArms(true);
        figure.setNoBasePlate(true);
        figure.setCustomNameVisible(false);
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, dyedLeather(Items.LEATHER_HELMET));
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, dyedLeather(Items.LEATHER_CHESTPLATE));
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, dyedLeather(Items.LEATHER_LEGGINGS));
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, dyedLeather(Items.LEATHER_BOOTS));
        figure.setYRot((float) (random.nextDouble() * 360.0));
        return level.addFreshEntity(figure);
    }

    public static void tickObservers(MinecraftServer server) {
        Set<UUID> checked = new HashSet<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer nearbyPlayer : level.players()) {
                for (ArmorStand figure : level.getEntitiesOfClass(ArmorStand.class,
                        nearbyPlayer.getBoundingBox().inflate(80.0, 40.0, 80.0),
                        entity -> entity.getTags().contains(OBSERVER_TAG))) {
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

    private static void createHarmlessLightning(ServerLevel level, ArmorStand figure) {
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

    private static ItemStack dyedLeather(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(net.minecraft.core.component.DataComponents.DYED_COLOR,
                new DyedItemColor(0x080808, false));
        return stack;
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
                5 + random.nextInt(5),
                continueAfterStop,
                30 + random.nextInt(61)
        ));
        playFootstepBehind(player, random);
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
                playFootstepBehind(player, new Random());
                sequence.stepsRemaining--;
                sequence.ticksUntilNext = 7 + new Random().nextInt(7);
            }
            if (sequence.stepsRemaining <= 0) {
                iterator.remove();
            }
        }
    }

    private static void playFootstepBehind(ServerPlayer player, Random random) {
        ServerLevel level = player.serverLevel();
        Vec3 behind = player.position().subtract(player.getLookAngle().scale(3.5));
        BlockPos soundPos = BlockPos.containing(behind).offset(
                random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
        if (level.hasChunkAt(soundPos)) {
            level.playSound(null, soundPos, SoundEvents.STONE_STEP, SoundSource.BLOCKS,
                    0.55F + random.nextFloat() * 0.2F,
                    0.72F + random.nextFloat() * 0.38F);
        }
    }

    private static final class FootstepSequence {
        private int ticksUntilNext;
        private int stepsRemaining;
        private final boolean continueAfterStop;
        private int stopTicksRemaining;

        private FootstepSequence(int stepsRemaining, boolean continueAfterStop, int stopTicksRemaining) {
            this.stepsRemaining = stepsRemaining;
            this.continueAfterStop = continueAfterStop;
            this.stopTicksRemaining = stopTicksRemaining;
        }
    }
}
