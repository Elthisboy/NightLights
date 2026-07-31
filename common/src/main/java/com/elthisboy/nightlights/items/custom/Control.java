package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Control extends Item {
    public Control(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos playerPos = player.blockPosition();
            int radius = NightLightsConfig.get().controlRadius;

            boolean shouldActivate = !player.isShiftKeyDown(); // Si el jugador está agachado, apagará; si no, encenderá

            for (BlockPos pos : BlockPos.betweenClosed(
                    playerPos.offset(-radius, -radius, -radius),  // Extiende en todas las direcciones
                    playerPos.offset(radius, radius, radius))) {

                BlockState state = serverLevel.getBlockState(pos);
                if (state.getBlock() instanceof ToggleableBlock toggleable) {
                    toggleable.toggleState(serverLevel, pos.immutable(), state, shouldActivate);
                }
            }

            // Mensaje dinámico dependiendo de si se activaron o desactivaron los bloques
            String messageKey = shouldActivate ? "item.nightlights.control.activated" : "item.nightlights.control.deactivated";
            player.displayClientMessage(Component.translatable(messageKey), true);
        }

        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
