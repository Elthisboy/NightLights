package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.blocks.custom.AbstractCandleLight;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.config.NightLightsConfig;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/**
 * El control remoto de las luces.
 *
 * Click derecho al aire: enciende las luces alrededor. Agachado, las apaga.
 *
 * Click derecho en un Wall Switch: lo selecciona.
 * Click derecho en una luz con un switch seleccionado: la vincula o la
 * desvincula de ese switch. Un switch con luces vinculadas deja de barrer por
 * radio y controla exactamente esas.
 *
 * El switch seleccionado se guarda en el CUSTOM_DATA del propio item, que es
 * un componente de vanilla, asi que no hace falta registrar nada por loader.
 */
public class Control extends Item {

    private static final String KEY_SWITCH = "SelectedSwitch";

    public Control(Properties settings) {
        super(settings);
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

        // Seleccionar un switch
        if (state.getBlock() instanceof WallSwitch) {
            setSelectedSwitch(stack, pos);
            player.displayClientMessage(Component.translatable(
                    "item.nightlights.control.switch_selected", pos.getX(), pos.getY(), pos.getZ()), true);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.4F, 1.4F);
            return InteractionResult.SUCCESS;
        }

        // Vincular o desvincular una luz
        if (state.getBlock() instanceof ToggleableBlock && !(state.getBlock() instanceof AbstractCandleLight)) {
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

    // ── Encender y apagar el area ─────────────────────────────────────────────

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos playerPos = player.blockPosition();
            int radius = NightLightsConfig.get().controlRadius;
            boolean shouldActivate = !player.isShiftKeyDown();

            for (BlockPos pos : BlockPos.betweenClosed(
                    playerPos.offset(-radius, -radius, -radius),
                    playerPos.offset(radius, radius, radius))) {

                BlockState state = serverLevel.getBlockState(pos);
                if (state.getBlock() instanceof ToggleableBlock toggleable) {
                    toggleable.toggleState(serverLevel, pos.immutable(), state, shouldActivate);
                }
            }

            player.displayClientMessage(Component.translatable(shouldActivate
                    ? "item.nightlights.control.activated"
                    : "item.nightlights.control.deactivated"), true);
        }

        return InteractionResultHolder.success(player.getItemInHand(hand));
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

    // ── Switch seleccionado ───────────────────────────────────────────────────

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
}
