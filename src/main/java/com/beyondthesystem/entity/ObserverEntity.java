package com.beyondthesystem.entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
/** Silent, non-living, player-sized figure used by The Observer. */
public final class ObserverEntity extends Entity {
    public ObserverEntity(EntityType<? extends ObserverEntity> type, Level level) {
        super(type, level); setNoGravity(true); setInvulnerable(true); setSilent(true);
    }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public void tick() { super.tick(); setDeltaMovement(0.0, 0.0, 0.0); }
}