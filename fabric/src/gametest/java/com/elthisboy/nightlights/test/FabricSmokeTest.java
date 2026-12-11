package com.elthisboy.nightlights.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Prueba en el juego (solo desarrollo): ver SmokeTest. ./gradlew :fabric:runClientTest */
public final class FabricSmokeTest implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> SmokeTest.tick(mc, "fabric"));
    }
}
