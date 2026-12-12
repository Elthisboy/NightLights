package com.elthisboy.nightlights.compat.ponder;

import com.elthisboy.nightlights.NightLights;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;

/**
 * Escenas de Ponder (opcional, viene con Create): mantener W sobre un
 * interruptor o una luz muestra como se usa. Solo se carga con Ponder instalado.
 */
public final class NightLightsPonderPlugin implements PonderPlugin {

    public static void register() {
        PonderIndex.addPlugin(new NightLightsPonderPlugin());
    }

    @Override
    public String getModId() {
        return NightLights.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(NightLights.id("wall_switch"), NightLights.id("smart_wall_switch"))
                .addStoryBoard("wall_switch", NightLightsScenes::wallSwitch);

        ResourceLocation[] dyeable = new ResourceLocation[14];
        for (int i = 0; i < 14; i++) dyeable[i] = NightLights.id("modern_light_" + i);
        helper.forComponents(dyeable).addStoryBoard("dyeing", NightLightsScenes::dyeing);
    }
}
