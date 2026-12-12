package com.elthisboy.nightlights;

import com.elthisboy.nightlights.client.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Boton "Config" de la lista de mods de NeoForge: abre la pantalla de ajustes. */
@Mod(value = NightLights.MOD_ID, dist = Dist.CLIENT)
public class NightLightsNeoForgeConfigScreen {

    public NightLightsNeoForgeConfigScreen(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mc, parent) -> new ConfigScreen(parent));
        if (net.neoforged.fml.ModList.get().isLoaded("ponder")) {
            com.elthisboy.nightlights.compat.ponder.NightLightsPonderPlugin.register();
        }
    }
}
