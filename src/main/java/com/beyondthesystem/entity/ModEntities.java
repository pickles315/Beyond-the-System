package com.beyondthesystem.entity;
import com.beyondthesystem.BeyondTheSystem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, BeyondTheSystem.MOD_ID);
    public static final Supplier<EntityType<ObserverEntity>> OBSERVER = ENTITY_TYPES.register("observer",
        () -> EntityType.Builder.<ObserverEntity>of(ObserverEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.8F).clientTrackingRange(10).updateInterval(2).build("observer"));
    private ModEntities() {}
}