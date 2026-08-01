package com.elthisboy.nightlights;

import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.world.level.block.Block;
import com.elthisboy.nightlights.client.BlockInfoOverlay;
import com.elthisboy.nightlights.client.EmissiveModel;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.elthisboy.nightlights.client.WallSwitchScreen;
import com.elthisboy.nightlights.network.ClientHooks;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.elthisboy.nightlights.blocks.custom.LightSource;
import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.items.custom.PortableLantern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class NightLightsClient implements ClientModInitializer {

    private BlockPos lastLightPos   = null;
    private int      lastLightLevel = 0;

    // LambDynamicLights v4 is data-driven — no Java registration needed.
    // If installed, it reads assets/nightlights/dynamiclights/item/lantern.json automatically.
    // If NOT installed, we use the block-swap fallback below.
    private boolean hasDynamicLights = false;

    @Override
    public void onInitializeClient() {
        // Enganches que common usa sin conocer clases de cliente
        ClientHooks.openWallSwitchScreen = pos ->
                Minecraft.getInstance().setScreen(new WallSwitchScreen(pos));
        ClientHooks.sendToServer = ClientPlayNetworking::send;

        registerDyeTints();
        registerEmissiveModels();

        // Si el jugador ya tiene Jade o TOP, se muestran ellos y no duplicamos
        BlockInfoOverlay.suppressed =
                FabricLoader.getInstance().isModLoaded("jade")
                        || FabricLoader.getInstance().isModLoaded("theoneprobe");
        HudRenderCallback.EVENT.register((gfx, tickDelta) -> BlockInfoOverlay.render(gfx));

        hasDynamicLights = FabricLoader.getInstance().isModLoaded("lambdynlights");

        if (hasDynamicLights) {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights detected — using dynamic lighting for lantern.");
        } else {
            NightLights.LOGGER.info("[NightLights] LambDynamicLights not found — using block light fallback for lantern.");
        }

        // Aviso por chat al entrar al mundo. Apagado por defecto: no hace falta
        // avisarle al jugador en cada mundo que otro mod esta instalado.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (hasDynamicLights && NightLightsConfig.get().showJoinMessage) {
                client.execute(() -> {
                    if (client.player != null) {
                        client.player.displayClientMessage(
                            Component.translatable("message.nightlights.dynamic_lights_found"),
                            false
                        );
                    }
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.player == null) return;
            if (!hasDynamicLights && NightLightsConfig.get().lanternBlockFallback) {
                updateLanternLight(client);
            } else {
                // Lo maneja LambDynamicLights, o el fallback esta apagado:
                // limpiar cualquier bloque de luz que haya quedado colgado
                cleanupLightSource(client.level);
            }
        });
    }

    /**
     * Pinta las luces teñibles multiplicando su textura por el color elegido.
     *
     * Las caras del modelo llevan tintindex 0, asi que Minecraft pregunta aca
     * que color usar para cada una.
     */
    private static void registerDyeTints() {
        for (Block block : DyeableNightLightBlock.allDyeable()) {
            var fallback = DyeableNightLightBlock.defaultColorOf(block);
            ColorProviderRegistry.BLOCK.register(
                    (state, view, pos, tintIndex) -> DyeableNightLightBlock.tintOf(state, tintIndex), block);
            ColorProviderRegistry.ITEM.register(
                    (stack, tintIndex) -> DyeableNightLightBlock.tintOfStack(stack, fallback, tintIndex), block);
        }
    }

    /**
     * Envuelve los modelos del mod para que su parte encendida brille.
     *
     * Se envuelven todos los del namespace y no solo los encendidos: la
     * transformacion solo toca las caras marcadas, asi que envolver de mas no
     * cambia nada de lo que se ve, y evita mantener una lista de nombres al dia.
     */
    private static void registerEmissiveModels() {
        if (!EmissiveModel.prepare()) {
            NightLights.LOGGER.info("[NightLights] No renderer available — lights will render without glow.");
            return;
        }

        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register((model, context) -> {
            if (model == null) return null;

            // Segun de donde venga el modelo llega uno de los dos ids, nunca ambos:
            // resourceId si salio de un JSON suelto, topLevelId si salio de un blockstate
            var resourceId = context.resourceId();
            var topLevelId = context.topLevelId();
            String namespace = resourceId != null ? resourceId.getNamespace()
                    : topLevelId != null ? topLevelId.id().getNamespace()
                    : null;

            return NightLights.MOD_ID.equals(namespace) ? new EmissiveModel(model) : model;
        }));
    }

    // ── Block-swap fallback (only used without LambDynamicLights) ─────────────────

    private void updateLanternLight(Minecraft client) {
        LocalPlayer player = client.player;
        Level level = client.level;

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
                removeLightAt(level, lastLightPos);
                BlockState current = level.getBlockState(playerPos);
                if (current.isAir() || current.getBlock() instanceof LightSource) {
                    level.setBlock(playerPos,
                        BlockInit.LIGHT_SOURCE.defaultBlockState()
                            .setValue(LightSource.LEVEL, lightLevel), 3);
                    lastLightPos    = playerPos;
                    lastLightLevel  = lightLevel;
                }
            }
        } else {
            removeLightAt(level, lastLightPos);
            lastLightPos    = null;
            lastLightLevel  = 0;
        }
    }

    private void cleanupLightSource(Level level) {
        if (lastLightPos != null) {
            removeLightAt(level, lastLightPos);
            lastLightPos    = null;
            lastLightLevel  = 0;
        }
    }

    private void removeLightAt(Level level, BlockPos pos) {
        if (pos == null) return;
        if (level.getBlockState(pos).getBlock() instanceof LightSource) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
}
