package com.elthisboy.nightlights;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.blocks.custom.LightSource;
import com.elthisboy.nightlights.client.BlockInfoOverlay;
import com.elthisboy.nightlights.client.WallSwitchScreen;
import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.network.ClientHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import com.elthisboy.nightlights.items.custom.PortableLantern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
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
 * Logica de cliente de NeoForge.
 *
 * Fallback del Portable Lantern: si LambDynamicLights no esta instalado,
 * coloca un LightSource invisible a los pies del jugador mientras sostiene
 * la linterna y lo saca cuando la guarda.
 *
 * TODO(fase 6): este fallback escribe bloques en el Level del cliente en cada
 * cambio de posicion, lo que fuerza recalculo de iluminacion y rebuild del
 * chunk. Hay que sacarlo o dejarlo detras de un config desactivado por defecto.
 */
@EventBusSubscriber(modid = NightLights.MOD_ID, value = Dist.CLIENT)
public class NightLightsClientNeoForge {

    private static BlockPos lastLightPos     = null;
    private static int      lastLightLevel   = 0;
    private static boolean  hasDynamicLights = false;
    private static boolean  initialized      = false;

    private static void init() {
        // Enganches que common usa sin conocer clases de cliente
        ClientHooks.openWallSwitchScreen = pos ->
                Mc.setScreen(Minecraft.getInstance(), new WallSwitchScreen(pos));
        ClientHooks.sendToServer = payload -> net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(payload);

        // Si el jugador ya tiene Jade o TOP, se muestran ellos y no duplicamos
        BlockInfoOverlay.suppressed =
                ModList.get().isLoaded("jade");

        hasDynamicLights = ModList.get().isLoaded("lambdynlights");
        if (hasDynamicLights) {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights detected - using dynamic lighting for lantern.");
        } else {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights not found - using block light fallback for lantern.");
        }
        initialized = true;
    }

    /** Resetea el estado al salir del mundo. */
    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        lastLightPos   = null;
        lastLightLevel = 0;
        initialized    = false;
    }

    /** Dibuja el recuadro de informacion sobre el HUD. */
    @SubscribeEvent
    public static void onRenderGui(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        BlockInfoOverlay.render(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (event.getEntity() != mc.player) return;

        if (!initialized) {
            init();
        }

        if (!hasDynamicLights && NightLightsConfig.get().lanternBlockFallback) {
            updateLanternLight(mc);
        } else {
            // Lo maneja LambDynamicLights, o el fallback esta apagado:
            // limpiar cualquier bloque de luz que haya quedado colgado
            cleanupLightSource(mc.level);
        }
    }

    private static void updateLanternLight(Minecraft mc) {
        LocalPlayer player = mc.player;
        Level level = mc.level;

        ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand  = player.getItemInHand(InteractionHand.OFF_HAND);

        int lightLevel = 0;
        if (mainHand.getItem() instanceof PortableLantern) {
            lightLevel = PortableLantern.LEVEL_MAIN;
        } else if (offHand.getItem() instanceof PortableLantern) {
            lightLevel = PortableLantern.LEVEL_OFF;
        }

        BlockPos playerPos = player.blockPosition();

        if (lightLevel > 0) {
            if (!playerPos.equals(lastLightPos) || lightLevel != lastLightLevel) {
                removeLightAt(level, lastLightPos);
                BlockState current = level.getBlockState(playerPos);
                if (current.isAir() || current.getBlock() instanceof LightSource) {
                    level.setBlock(playerPos,
                            ModBlock.LIGHT_SOURCE.get().defaultBlockState()
                                    .setValue(LightSource.LEVEL, lightLevel), 3);
                    lastLightPos   = playerPos;
                    lastLightLevel = lightLevel;
                }
            }
        } else {
            removeLightAt(level, lastLightPos);
            lastLightPos   = null;
            lastLightLevel = 0;
        }
    }

    private static void cleanupLightSource(Level level) {
        if (lastLightPos != null) {
            removeLightAt(level, lastLightPos);
            lastLightPos   = null;
            lastLightLevel = 0;
        }
    }

    private static void removeLightAt(Level level, BlockPos pos) {
        if (pos == null) return;
        if (level.getBlockState(pos).getBlock() instanceof LightSource) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
}
