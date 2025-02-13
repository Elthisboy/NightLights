package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.blocks.custom.ModernLight0;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Control extends Item {
    public Control(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            BlockPos playerPos = user.getBlockPos();
            int radius = 3; // Radio de 3 en cada dirección para un área de 7x7x7 (cubo)

            boolean shouldActivate = !user.isSneaking(); // Si el jugador está agachado, apagará; si no, encenderá

            for (BlockPos pos : BlockPos.iterate(
                    playerPos.add(-radius, -radius, -radius),  // Extiende en todas las direcciones
                    playerPos.add(radius, radius, radius))) {

                BlockState state = world.getBlockState(pos);
                if (state.getBlock() instanceof ToggleableBlock) {
                    ((ToggleableBlock) state.getBlock()).toggleState(world, pos, state, shouldActivate);
                }
            }

            // Mensaje dinámico dependiendo de si se activaron o desactivaron los bloques
            String messageKey = shouldActivate ? "item.nightlights.control.activated" : "item.nightlights.control.deactivated";
            user.sendMessage(Text.translatable(messageKey), true);
        }

        return TypedActionResult.success(user.getStackInHand(hand));
    }

}
