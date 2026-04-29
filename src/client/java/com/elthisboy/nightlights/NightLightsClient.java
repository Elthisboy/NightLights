package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.custom.LightSource;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.items.custom.PortableLantern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class NightLightsClient implements ClientModInitializer {

    private BlockPos lastLightPos   = null;
    private int      lastLightLevel = 0;

    // LambDynamicLights v4 is data-driven — no Java registration needed.
    // If installed, it reads assets/nightlights/dynamiclights/item/lantern.json automatically.
    // If NOT installed, we use the block-swap fallback below.
    private boolean hasDynamicLights = false;

    @Override
    public void onInitializeClient() {
        hasDynamicLights = FabricLoader.getInstance().isModLoaded("lambdynlights");

        if (hasDynamicLights) {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights detected — using dynamic lighting for lantern.");
        } else {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights not found — using block light fallback for lantern.");
        }

        // Show status in chat once when joining a world, only if the mod IS present (confirmation)
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (hasDynamicLights) {
                client.execute(() -> {
                    if (client.player != null) {
                        client.player.sendMessage(
                            Text.literal("§a[Night Lights] §fLambDynamicLights detected ✔ — lantern emits dynamic light."),
                            false
                        );
                    }
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) return;
            // Only run block-swap if LambDynamicLights is NOT installed
            if (!hasDynamicLights) {
                updateLanternLight(client);
            } else {
                // LambDynamicLights handles the light — just clean up any leftover block
                cleanupLightSource(client.world);
            }
        });
    }

    // ── Block-swap fallback (only used without LambDynamicLights) ─────────────────

    private void updateLanternLight(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        World world = client.world;

        ItemStack mainHand = player.getStackInHand(Hand.MAIN_HAND);
        ItemStack offHand  = player.getStackInHand(Hand.OFF_HAND);

        int lightLevel = 0;
        if (mainHand.getItem() instanceof PortableLantern) {
            lightLevel = PortableLantern.LEVEL_MAIN; // 15
        } else if (offHand.getItem() instanceof PortableLantern) {
            lightLevel = PortableLantern.LEVEL_OFF;  // 12
        }

        BlockPos playerPos = player.getBlockPos();

        if (lightLevel > 0) {
            if (!playerPos.equals(lastLightPos) || lightLevel != lastLightLevel) {
                removeLightAt(world, lastLightPos);
                BlockState current = world.getBlockState(playerPos);
                if (current.isAir() || current.getBlock() instanceof LightSource) {
                    world.setBlockState(playerPos,
                        BlockInit.LIGHT_SOURCE.getDefaultState()
                            .with(LightSource.LEVEL, lightLevel));
                    lastLightPos    = playerPos;
                    lastLightLevel  = lightLevel;
                }
            }
        } else {
            removeLightAt(world, lastLightPos);
            lastLightPos    = null;
            lastLightLevel  = 0;
        }
    }

    private void cleanupLightSource(World world) {
        if (lastLightPos != null) {
            removeLightAt(world, lastLightPos);
            lastLightPos    = null;
            lastLightLevel  = 0;
        }
    }

    private void removeLightAt(World world, BlockPos pos) {
        if (pos == null) return;
        if (world.getBlockState(pos).getBlock() instanceof LightSource) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState());
        }
    }
}
