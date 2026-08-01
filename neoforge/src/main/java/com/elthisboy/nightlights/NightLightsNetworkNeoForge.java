package com.elthisboy.nightlights;

import com.elthisboy.nightlights.network.WallSwitchConfigPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.server.level.ServerPlayer;

/** Registro de los paquetes del mod en NeoForge. */
@EventBusSubscriber(modid = NightLights.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class NightLightsNetworkNeoForge {

    private NightLightsNetworkNeoForge() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");

        registrar.playToServer(
                WallSwitchConfigPayload.TYPE,
                WallSwitchConfigPayload.CODEC,
                (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        WallSwitchConfigPayload.handle(player, payload);
                    }
                });
    }
}
