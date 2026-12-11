package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * Pinta las luces teñibles multiplicando su textura por el color elegido.
 *
 * Las caras del modelo llevan tintindex 0, asi que Minecraft pregunta aca que
 * color usar para cada una.
 */
@EventBusSubscriber(modid = NightLights.MOD_ID, value = Dist.CLIENT)
public final class NightLightsColorsNeoForge {

    private NightLightsColorsNeoForge() {}

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        // Una fuente por tintindex: 0 se tiñe, 1 brilla en blanco, 2 las dos cosas
        event.register(com.elthisboy.nightlights.client.LightTints.sources(),
                DyeableNightLightBlock.allDyeable().toArray(Block[]::new));
    }
}
