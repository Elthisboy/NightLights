package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.blocks.customs.ToggleableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Control extends Item {
    public Control(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            BlockPos playerPos = player.blockPosition();
            int radius = 3; // Radio de 3 en cada dirección para un área de 7x7x7

            boolean shouldActivate = !player.isShiftKeyDown(); // Si está agachado, apagará; si no, encenderá

            for (BlockPos pos : BlockPos.betweenClosed(
                    playerPos.offset(-radius, -radius, -radius),
                    playerPos.offset(radius, radius, radius))) {

                BlockState state = serverLevel.getBlockState(pos);
                if (state.getBlock() instanceof ToggleableBlock toggleableBlock) {
                    toggleableBlock.toggleState(serverLevel, pos, state, shouldActivate);
                }
            }

            // Mensaje dinámico dependiendo de si se activaron o desactivaron los bloques
            String messageKey = shouldActivate ? "item.nightlights.control.activated" : "item.nightlights.control.deactivated";
            player.displayClientMessage(Component.translatable(messageKey), true);
        }

        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
