package com.elthisboy.nightlights.test;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Prueba en el juego (solo desarrollo): ver SmokeTest. ./gradlew :neoforge:runClientTest */
@Mod(value = "nightlights_test", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "nightlights_test", value = Dist.CLIENT)
public final class NeoForgeSmokeTest {

    public NeoForgeSmokeTest() {}

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        SmokeTest.tick(Minecraft.getInstance(), "neoforge");
    }
}
