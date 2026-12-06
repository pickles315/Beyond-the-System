package com.beyondthesystem;

import com.mojang.logging.LogUtils;
import com.beyondthesystem.entity.ModEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(BeyondTheSystem.MOD_ID)
public final class BeyondTheSystem {
    public static final String MOD_ID = "beyondthesystem";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BeyondTheSystem(IEventBus modEventBus) {
        ModEntities.ENTITY_TYPES.register(modEventBus);
        LOGGER.info("Beyond the System is initializing.");
    }
}
