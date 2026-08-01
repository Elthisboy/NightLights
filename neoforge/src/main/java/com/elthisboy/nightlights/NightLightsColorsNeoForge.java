package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import com.elthisboy.nightlights.blocks.custom.SmartWallSwitch;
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
        event.register((state, view, pos, tintIndex) -> SmartWallSwitch.TINT,
                ModBlock.SMART_WALL_SWITCH.get());

        for (Block block : DyeableNightLightBlock.allDyeable()) {
            event.register((state, view, pos, tintIndex) -> DyeableNightLightBlock.tintOf(state), block);
        }
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> SmartWallSwitch.TINT, ModBlock.SMART_WALL_SWITCH.get());

        for (Block block : DyeableNightLightBlock.allDyeable()) {
            event.register((stack, tintIndex) -> DyeableNightLightBlock.tintOfStack(stack), block);
        }
    }
}
