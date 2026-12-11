package com.elthisboy.nightlights.compat.viewer;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;

/** Plugin de REI para Fabric (entrypoint rei_client); el contenido esta en ReiContent. */
public class NightLightsReiFabric implements REIClientPlugin {
    @Override
    public void registerDisplays(DisplayRegistry registry) {
        ReiContent.registerDisplays(registry);
    }
}
