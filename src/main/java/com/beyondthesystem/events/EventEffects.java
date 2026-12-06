package com.beyondthesystem.events;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Random;

/**
 * Server-side effects for the first playable event set.
 * All effects are non-damaging and avoid changing player movement.
 */
public final class EventEffects {
    private EventEffects() {
    }

    public static boolean trigger(String eventId, ServerPlayer player) {
        return switch (eventId) {
            case "observer" -> spawnObserver(player);
            case "wrong_sign" -> placeWrongSign(player);
            case "footsteps" -> playFootsteps(player);
            default -> false;
        };
    }

    private static boolean spawnObserver(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Random random = new Random();
        double angle = random.nextDouble() * Math.PI * 2.0;
        double distance = 42.0 + random.nextDouble() * 24.0;
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
        BlockPos ground = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new BlockPos(x, player.blockPosition().getY(), z)
        );
        if (!level.hasChunkAt(ground) || !level.getBlockState(ground.below()).isSolid()) {
            return false;
        }

        ArmorStand figure = new ArmorStand(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5);
        figure.addTag("beyondthesystem_observer");
        figure.setNoGravity(true);
        figure.setInvulnerable(true);
        figure.setSilent(true);
        figure.setShowArms(true);
        figure.setNoBasePlate(true);
        figure.setCustomName(Component.literal(" "));
        figure.setCustomNameVisible(false);

        ItemStack helmet = dyedLeather(Items.LEATHER_HELMET);
        ItemStack chest = dyedLeather(Items.LEATHER_CHESTPLATE);
        ItemStack legs = dyedLeather(Items.LEATHER_LEGGINGS);
        ItemStack boots = dyedLeather(Items.LEATHER_BOOTS);
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, helmet);
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, chest);
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, legs);
        figure.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, boots);
        figure.setYRot((float) (random.nextDouble() * 360.0));
        return level.addFreshEntity(figure);
    }


    public static void tickObservers(MinecraftServer server) {
        java.util.Set<java.util.UUID> checked = new java.util.HashSet<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer nearbyPlayer : level.players()) {
                for (ArmorStand figure : level.getEntitiesOfClass(ArmorStand.class,
                        nearbyPlayer.getBoundingBox().inflate(80.0, 40.0, 80.0),
                        entity -> entity.getTags().contains("beyondthesystem_observer"))) {
                    if (!checked.add(figure.getUUID())) {
                        continue;
                    }
                    boolean noticed = false;
                    for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(figure) <= 70.0 * 70.0)) {
                        Vec3 direction = figure.position().add(0, 1.0, 0).subtract(player.getEyePosition()).normalize();
                        if (player.hasLineOfSight(figure) && player.getLookAngle().dot(direction) > 0.985) {
                            noticed = true;
                            break;
                        }
                    }
                    if (noticed || figure.tickCount > 1200) {
                        if (noticed) {
                            level.sendParticles(ParticleTypes.FLASH, figure.getX(), figure.getY() + 1.0,
                                    figure.getZ(), 1, 0, 0, 0, 0);
                        }
                        figure.discard();
                    }
                }
            }
        }
    }

    private static ItemStack dyedLeather(net.minecraft.world.item.Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(net.minecraft.core.component.DataComponents.DYED_COLOR, new DyedItemColor(0x080808));
        return stack;
    }

    private static boolean placeWrongSign(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        Random random = new Random();
        for (int attempt = 0; attempt < 24; attempt++) {
            int dx = random.nextInt(13) - 6;
            int dz = random.nextInt(13) - 6;
            BlockPos below = origin.offset(dx, 0, dz);
            int y = level.getHeight( net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, below.getX(), below.getZ());
            BlockPos signPos = new BlockPos(below.getX(), y, below.getZ());
            if (!level.getBlockState(signPos).canBeReplaced()
                    || !level.getBlockState(signPos.below()).isSolid()
                    || signPos.distSqr(origin) < 16.0) {
                continue;
            }

            BlockState state = Blocks.OAK_SIGN.defaultBlockState()
                    .setValue(SignBlock.ROTATION, random.nextInt(16));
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

    private static boolean playFootsteps(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 behind = player.position().subtract(player.getLookAngle().scale(3.5));
        BlockPos base = BlockPos.containing(behind);
        Random random = new Random();
        for (int i = 0; i < 4; i++) {
            BlockPos soundPos = base.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
            if (!level.hasChunkAt(soundPos)) {
                continue;
            }
            level.playSound(null, soundPos, SoundEvents.STONE_STEP, SoundSource.BLOCKS,
                    0.65F, 0.75F + random.nextFloat() * 0.25F);
        }
        return true;
    }
}
