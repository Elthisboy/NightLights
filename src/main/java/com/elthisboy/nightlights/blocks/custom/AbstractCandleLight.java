package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Clase base para luces MEDIEVALES DE FUEGO (velas, antorchas).
 * NO implementa ToggleableBlock — el WallSwitch las ignora completamente.
 * Solo responden al jugador con Flint and Steel o mano vacía.
 */
public abstract class AbstractCandleLight extends AbstractNightLight {

    public AbstractCandleLight(Settings settings, int lightLevel) {
        super(settings, lightLevel);
    }

    // Sobreescribe toggleState para NO hacer nada — el switch las ignora
    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        // Intencional: las velas no responden al WallSwitch
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;

        boolean isLit = state.get(ACTIVATED);
        ItemStack hand = player.getMainHandStack();

        if (hand.isOf(Items.FLINT_AND_STEEL)) {
            world.setBlockState(pos, state.with(ACTIVATED, !isLit), 3);
            if (!isLit) {
                world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE,
                        SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.SUCCESS;
        }

        if (hand.isEmpty() && isLit) {
            world.setBlockState(pos, state.with(ACTIVATED, false), 3);
            // Blow-out sound
            world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_EXTINGUISH,
                    SoundCategory.BLOCKS, 1.0F, 1.0F);
            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(ACTIVATED)) {
            spawnFlameParticles(world, pos, state);
        }
    }

    protected abstract void spawnFlameParticles(World world, BlockPos pos, BlockState state);
}
