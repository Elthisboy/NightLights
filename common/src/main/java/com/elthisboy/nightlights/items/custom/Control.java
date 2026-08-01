package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.blocks.custom.AbstractCandleLight;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.List;

/**
 * El control remoto de las luces.
 *
 * Click derecho al aire: alterna todas las luces de los chunks cargados. Un
 * click las enciende, el siguiente las apaga. Sin agacharse y sin radio.
 *
 * Click derecho en un Wall Switch: lo selecciona.
 * Click derecho en una luz con un switch seleccionado: la vincula o la
 * desvincula de ese switch.
 *
 * Lo que guarda el item va en su CUSTOM_DATA, que es un componente de vanilla,
 * asi que no hace falta registrar nada por loader.
 */
public class Control extends Item {

    private static final String KEY_SWITCH = "SelectedSwitch";
    private static final String KEY_LAST_ON = "LastStateOn";

    public Control(Properties settings) {
        super(settings);
    }

    // ── Encender y apagar todo ────────────────────────────────────────────────

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level instanceof ServerLevel serverLevel) {
            // Alterna respecto de lo ultimo que hizo este control
            boolean turnOn = !wasLastOn(stack);
            int changed = toggleLoadedLights(serverLevel, player, turnOn);
            setLastOn(stack, turnOn);

            player.displayClientMessage(Component.translatable(turnOn
                    ? "item.nightlights.control.activated"
                    : "item.nightlights.control.deactivated", changed), true);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK,
                    SoundSource.PLAYERS, 0.4F, turnOn ? 0.7F : 0.5F);
        }

        return InteractionResultHolder.success(stack);
    }

    /**
     * Enciende o apaga todas las luces de los chunks cargados alrededor del
     * jugador y devuelve cuantas cambiaron.
     *
     * No recorre bloque por bloque: para cada seccion de chunk primero pregunta
     * a la paleta si contiene alguna luz. La paleta es una lista corta de los
     * estados que esa seccion usa, asi que las secciones sin luces (la enorme
     * mayoria) se descartan sin mirar sus 4096 bloques.
     */
    private static int toggleLoadedLights(ServerLevel level, Player player, boolean activate) {
        int viewDistance = level.getServer().getPlayerList().getViewDistance();
        ChunkPos center = player.chunkPosition();
        int changed = 0;

        for (int cx = center.x - viewDistance; cx <= center.x + viewDistance; cx++) {
            for (int cz = center.z - viewDistance; cz <= center.z + viewDistance; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue; // no cargado

                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir()) continue;
                    if (!section.maybeHas(Control::isControllableLight)) continue;

                    int baseX = chunk.getPos().getMinBlockX();
                    int baseZ = chunk.getPos().getMinBlockZ();
                    int baseY = (chunk.getMinSection() + i) << 4;

                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                BlockState state = section.getBlockState(x, y, z);
                                if (!isControllableLight(state)) continue;
                                BlockPos pos = new BlockPos(baseX + x, baseY + y, baseZ + z);
                                ((ToggleableBlock) state.getBlock()).toggleState(level, pos, state, activate);
                                changed++;
                            }
                        }
                    }
                }
            }
        }
        return changed;
    }

    /** Las velas se prenden a mano, no responden a controles. */
    private static boolean isControllableLight(BlockState state) {
        return state.getBlock() instanceof ToggleableBlock
                && !(state.getBlock() instanceof AbstractCandleLight);
    }

    // ── Vincular ──────────────────────────────────────────────────────────────

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.sidedSuccess(true);

        ItemStack stack = ctx.getItemInHand();
        BlockState state = serverLevel.getBlockState(pos);

        if (state.getBlock() instanceof WallSwitch) {
            setSelectedSwitch(stack, pos);
            player.displayClientMessage(Component.translatable(
                    "item.nightlights.control.switch_selected", pos.getX(), pos.getY(), pos.getZ()), true);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.4F, 1.4F);
            return InteractionResult.SUCCESS;
        }

        if (isControllableLight(state)) {
            BlockPos switchPos = getSelectedSwitch(stack);
            if (switchPos == null) {
                player.displayClientMessage(Component.translatable("item.nightlights.control.no_switch")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }
            if (!(serverLevel.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity be)) {
                clearSelectedSwitch(stack);
                player.displayClientMessage(Component.translatable("item.nightlights.control.switch_gone")
                        .withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }

            boolean linked = be.toggleLink(pos);
            player.displayClientMessage(Component.translatable(linked
                    ? "item.nightlights.control.linked"
                    : "item.nightlights.control.unlinked", be.linkedLights().size()), true);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS,
                    0.4F, linked ? 1.8F : 1.0F);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    // ── Tooltip ───────────────────────────────────────────────────────────────

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.nightlights.control.tip.use").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.nightlights.control.tip.link").withStyle(ChatFormatting.GRAY));

        BlockPos selected = getSelectedSwitch(stack);
        if (selected != null) {
            lines.add(Component.translatable("item.nightlights.control.tip.selected",
                    selected.getX(), selected.getY(), selected.getZ()).withStyle(ChatFormatting.AQUA));
        }
    }

    // ── Estado guardado en el item ────────────────────────────────────────────

    public static BlockPos getSelectedSwitch(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(KEY_SWITCH) ? BlockPos.of(tag.getLong(KEY_SWITCH)) : null;
    }

    private static void setSelectedSwitch(ItemStack stack, BlockPos pos) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLong(KEY_SWITCH, pos.asLong()));
    }

    private static void clearSelectedSwitch(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(KEY_SWITCH));
    }

    private static boolean wasLastOn(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(KEY_LAST_ON);
    }

    private static void setLastOn(ItemStack stack, boolean on) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(KEY_LAST_ON, on));
    }
}
