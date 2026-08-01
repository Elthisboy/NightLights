package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.entity.SwitchNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * El control remoto: prende y apaga a distancia.
 *
 * Solo acciona luces que esten conectadas a algun Wall Switch con el cable. Si
 * no hay ninguna conectada no hace nada, y lo dice. Asi el jugador decide que
 * entra al circuito en vez de que el item toque todo lo que encuentra.
 *
 * Funciona igual apuntando al aire o a un bloque, y alterna: un click prende,
 * el siguiente apaga.
 */
public class Control extends Item {

    private static final String KEY_LAST_ON = "LastStateOn";

    public Control(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            trigger(serverLevel, player, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    /** Apuntar a un bloque hace lo mismo que apuntar al aire. */
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (ctx.getLevel() instanceof ServerLevel serverLevel) {
            trigger(serverLevel, player, ctx.getItemInHand());
        }
        return InteractionResult.SUCCESS;
    }

    private static void trigger(ServerLevel level, Player player, ItemStack stack) {
        boolean turnOn = !wasLastOn(stack);
        int changed = toggleLinkedLights(level, player, turnOn);

        if (changed == 0) {
            player.displayClientMessage(Component.translatable("item.nightlights.control.nothing_linked")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        setLastOn(stack, turnOn);
        player.displayClientMessage(Component.translatable(turnOn
                ? "item.nightlights.control.activated"
                : "item.nightlights.control.deactivated", changed), true);
        level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK,
                SoundSource.PLAYERS, 0.4F, turnOn ? 0.7F : 0.5F);
    }

    /**
     * Acciona las luces conectadas a algun switch de los chunks cargados.
     *
     * Recorre los block entities de cada chunk, que es un mapa ya armado, en
     * vez de barrer bloques. Una luz conectada a dos switches se acciona una
     * sola vez.
     */
    private static int toggleLinkedLights(ServerLevel level, Player player, boolean activate) {
        BlockPos center = player.blockPosition();
        int[] changed = {0};

        SwitchNetwork.forEachLinkedLight(level, center, SwitchNetwork.defaultChunkRadius(level), pos -> {
            if (!level.isLoaded(pos)) return;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ToggleableBlock toggleable) {
                toggleable.toggleState(level, pos, state, activate);
                changed[0]++;
            }
        });

        return changed[0];
    }

    // ── Tooltip ───────────────────────────────────────────────────────────────

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.nightlights.control.tip.use").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.nightlights.control.tip.linked_only").withStyle(ChatFormatting.GRAY));
    }

    // ── Estado guardado en el item ────────────────────────────────────────────

    private static boolean wasLastOn(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(KEY_LAST_ON);
    }

    private static void setLastOn(ItemStack stack, boolean on) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(KEY_LAST_ON, on));
    }
}
