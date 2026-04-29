package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.blocks.customs.LightSource;
import com.elthisboy.nightlights.items.ModItem;
import com.elthisboy.nightlights.items.PortableLantern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Client-side logic for NightLights (NeoForge).
 *
 * Portable Lantern lighting:
 *  - If LambDynamicLights is installed → data-driven files in
 *    assets/nightlights/dynamiclights/ handle the light automatically.
 *    We just clean up any leftover LightSource blocks.
 *  - If LambDynamicLights is NOT installed → block-swap fallback:
 *    places an invisible LightSource block at the player's feet while
 *    they hold the lantern, removes it when they put it away.
 */
@EventBusSubscriber(modid = NightLights.MODID, value = Dist.CLIENT)
public class NightLightsClient {

    private static BlockPos lastLightPos   = null;
    private static int      lastLightLevel = 0;
    private static boolean  hasDynamicLights = false;
    private static boolean  initialized      = false;

    /** Called once on the first client tick after joining a world. */
    private static void init() {
        hasDynamicLights = ModList.get().isLoaded("lambdynlights");
        if (hasDynamicLights) {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights detected — using dynamic lighting for lantern.");
        } else {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights not found — using block light fallback for lantern.");
        }
        initialized = true;
    }

    /** Reset state when the player logs out / changes world. */
    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        lastLightPos   = null;
        lastLightLevel = 0;
        initialized    = false;
    }

    /** Runs every client tick for the local player. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        // Only handle the local player
        if (event.getEntity() != mc.player) return;

        if (!initialized) {
            init();
            // Show confirmation message if LambDynamicLights is present
            if (hasDynamicLights) {
                mc.player.displayClientMessage(
                    Component.literal("§a[Night Lights] §fLambDynamicLights detected ✔ — lantern emits dynamic light."),
                    false
                );
            }
        }

        if (!hasDynamicLights) {
            updateLanternLight(mc);
        } else {
            // LambDynamicLights handles everything — clean up any leftover block
            cleanupLightSource(mc.level);
        }
    }

    // ── Block-swap fallback ───────────────────────────────────────────────────

    private static void updateLanternLight(Minecraft mc) {
        LocalPlayer player = mc.player;
        Level world = mc.level;

        ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand  = player.getItemInHand(InteractionHand.OFF_HAND);

        int lightLevel = 0;
        if (mainHand.getItem() instanceof PortableLantern) {
            lightLevel = PortableLantern.LEVEL_MAIN; // 15
        } else if (offHand.getItem() instanceof PortableLantern) {
            lightLevel = PortableLantern.LEVEL_OFF;  // 10
        }

        BlockPos playerPos = player.blockPosition();

        if (lightLevel > 0) {
            if (!playerPos.equals(lastLightPos) || lightLevel != lastLightLevel) {
                removeLightAt(world, lastLightPos);
                BlockState current = world.getBlockState(playerPos);
                if (current.isAir() || current.getBlock() instanceof LightSource) {
                    world.setBlock(playerPos,
                        ModBlock.LIGHT_SOURCE.get().defaultBlockState()
                            .setValue(LightSource.LEVEL, lightLevel),
                        3);
                    lastLightPos   = playerPos;
                    lastLightLevel = lightLevel;
                }
            }
        } else {
            removeLightAt(world, lastLightPos);
            lastLightPos   = null;
            lastLightLevel = 0;
        }
    }

    private static void cleanupLightSource(Level world) {
        if (lastLightPos != null) {
            removeLightAt(world, lastLightPos);
            lastLightPos   = null;
            lastLightLevel = 0;
        }
    }

    private static void removeLightAt(Level world, BlockPos pos) {
        if (pos == null) return;
        if (world.getBlockState(pos).getBlock() instanceof LightSource) {
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
}
