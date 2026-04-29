package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Base class for medieval FIRE lights (candles, torches).
 * Does NOT respond to the WallSwitch or LightSensor — toggleState() is a no-op.
 * Only the player can interact:
 *   - Flint and Steel:  toggle lit/unlit
 *   - Empty hand:       extinguish (with candle extinguish sound)
 */
public abstract class AbstractCandleLight extends AbstractNightLight {

    public AbstractCandleLight(Properties settings, int lightLevel) {
        super(settings, lightLevel);
    }

    /** Intentional: candle lights do NOT respond to WallSwitch or LightSensor. */
    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        // no-op
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        boolean isLit  = state.getValue(ACTIVATED);
        var hand = player.getMainHandItem();

        if (hand.is(Items.FLINT_AND_STEEL)) {
            level.setBlock(pos, state.setValue(ACTIVATED, !isLit), 3);
            if (!isLit) {
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE,
                        SoundSource.BLOCKS, 1.0f, 1.0f);
            } else {
                level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH,
                        SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }

        if (hand.isEmpty() && isLit) {
            level.setBlock(pos, state.setValue(ACTIVATED, false), 3);
            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH,
                    SoundSource.BLOCKS, 1.0f, 1.0f);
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

    /** Subclasses define where to spawn flame particles based on facing. */
    protected abstract void spawnFlameParticles(Level level, BlockPos pos, BlockState state);
}
