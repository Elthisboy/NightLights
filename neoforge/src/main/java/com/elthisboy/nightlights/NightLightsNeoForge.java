package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.items.ModCreativeModeTab;
import com.elthisboy.nightlights.items.ModItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Entrypoint de NeoForge. Solo dispara el registro; toda la logica de bloques
 * e items vive en el modulo common.
 */
@Mod(NightLights.MOD_ID)
public class NightLightsNeoForge {

    public NightLightsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NightLights.LOGGER.info("Loading...");
        NightLightsConfig.load(FMLPaths.CONFIGDIR.get());
        ModItem.register(modEventBus);
        ModBlock.register(modEventBus);
        ModCreativeModeTab.register(modEventBus);
        com.elthisboy.nightlights.compat.EnergyNeoForge.register(modEventBus);
        if (net.neoforged.fml.ModList.get().isLoaded("computercraft")) {
            com.elthisboy.nightlights.compat.ComputerCraftNeoForge.register(modEventBus);
        }
    }
}
