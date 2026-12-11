package com.elthisboy.nightlights.compat.viewer;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.forge.REIPluginClient;

/** Plugin de REI para NeoForge (se encuentra por la anotacion); el contenido esta en ReiContent. */
@REIPluginClient
public class NightLightsReiNeoForge implements REIClientPlugin {
    @Override
    public void registerDisplays(DisplayRegistry registry) {
        ReiContent.registerDisplays(registry);
    }
}
