package ru.giantvr;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(GiantVR.MOD_ID)
public final class GiantVR {
    public static final String MOD_ID = "giantvr";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public GiantVR() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::commonSetup);
        LOGGER.info("GiantVR initialized. Vivecraft supplies SteamVR tracking and stick locomotion.");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("GiantVR common setup complete.");
    }
}
