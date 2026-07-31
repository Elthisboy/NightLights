package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Clase base para luces MEDIEVALES DE FUEGO (velas, antorchas).
 * NO implementa ToggleableBlock — el WallSwitch las ignora completamente.
 * Solo responden al jugador con Flint and Steel o mano vacía.
 */
public abstract class AbstractCandleLight extends AbstractNightLight {

    public AbstractCandleLight(Properties settings, int lightLevel) {
        super(settings, lightLevel);
    }

    // Sobreescribe toggleState para NO hacer nada — el switch las ignora
    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        // Intencional: las velas no responden al WallSwitch
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        boolean isLit = state.getValue(ACTIVATED);
        ItemStack hand = player.getMainHandItem();

        if (hand.is(Items.FLINT_AND_STEEL)) {
            level.setBlock(pos, state.setValue(ACTIVATED, !isLit), 3);
            if (!isLit) {
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
                level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

        if (hand.isEmpty() && isLit) {
            level.setBlock(pos, state.setValue(ACTIVATED, false), 3);
            // Blow-out sound
            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVATED)) {
            spawnFlameParticles(level, pos, state);
        }
    }

    protected abstract void spawnFlameParticles(Level level, BlockPos pos, BlockState state);
}
