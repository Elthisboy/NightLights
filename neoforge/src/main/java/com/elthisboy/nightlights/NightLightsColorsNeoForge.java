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
@EventBusSubscriber(modid = NightLights.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NightLightsColorsNeoForge {

    private NightLightsColorsNeoForge() {}

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        for (Block block : DyeableNightLightBlock.allDyeable()) {
            event.register((state, view, pos, tintIndex) -> DyeableNightLightBlock.tintOf(state, tintIndex), block);
        }
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (Block block : DyeableNightLightBlock.allDyeable()) {
            var fallback = DyeableNightLightBlock.defaultColorOf(block);
            event.register((stack, tintIndex) -> DyeableNightLightBlock.tintOfStack(stack, fallback, tintIndex), block);
        }
    }
}
