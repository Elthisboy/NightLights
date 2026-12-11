package com.elthisboy.nightlights;

import com.elthisboy.nightlights.network.WallSwitchConfigPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Registro de los paquetes del mod en Fabric. */
public final class NightLightsNetworkFabric {

    private NightLightsNetworkFabric() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(WallSwitchConfigPayload.TYPE, WallSwitchConfigPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(WallSwitchConfigPayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> WallSwitchConfigPayload.handle(context.player(), payload)));
    }
}
