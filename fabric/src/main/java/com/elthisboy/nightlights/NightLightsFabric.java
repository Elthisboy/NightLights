package com.elthisboy.nightlights;

import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemGroupInit;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Entrypoint de Fabric. Solo dispara el registro; toda la logica de bloques
 * e items vive en el modulo common.
 */
public class NightLightsFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NightLights.LOGGER.info("Loading...");
        NightLightsConfig.load(FabricLoader.getInstance().getConfigDir());
        NightLightsNetworkFabric.register();
        ItemInit.load();
        BlockInit.load();
        ItemGroupInit.load();
        if (FabricLoader.getInstance().isModLoaded("computercraft")) {
            com.elthisboy.nightlights.compat.ComputerCraftFabric.register();
        }
        if (FabricLoader.getInstance().isModLoaded("team_reborn_energy")) {
            com.elthisboy.nightlights.compat.EnergyFabric.register();
        }
    }
}
