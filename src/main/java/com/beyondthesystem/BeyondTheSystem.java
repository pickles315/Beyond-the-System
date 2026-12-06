package com.beyondthesystem;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(BeyondTheSystem.MOD_ID)
public final class BeyondTheSystem {
    public static final String MOD_ID = "beyondthesystem";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BeyondTheSystem(IEventBus modEventBus) {
        LOGGER.info("Beyond the System is initializing.");
    }
}
