package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.items.ModCreativeModeTab;
import com.elthisboy.nightlights.items.ModItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Entrypoint de NeoForge. Solo dispara el registro; toda la logica de bloques
 * e items vive en el modulo common.
 */
@Mod(NightLights.MOD_ID)
public class NightLightsNeoForge {

    public NightLightsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NightLights.LOGGER.info("Loading...");
        ModItem.register(modEventBus);
        ModBlock.register(modEventBus);
        ModCreativeModeTab.register(modEventBus);
    }
}
