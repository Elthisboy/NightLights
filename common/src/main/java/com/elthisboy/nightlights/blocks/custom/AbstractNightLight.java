package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Base class for all electric lights.
 * - Normal click: toggle on/off with sound
 * - Shift+Click: cycle channel (0=no channel / 1-8)
 * - Channel 0 means "responds to all switches"
 * - Channel 1-8 means "only responds to a switch on the same channel"
 */
public abstract class AbstractNightLight extends Block implements SimpleWaterloggedBlock, ToggleableBlock {

    public static final EnumProperty<Direction> FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty   CHANNEL     = IntegerProperty.create("channel", 0, 8);

    public AbstractNightLight(Properties settings, int lightLevel) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? lightLevel : 0));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, CHANNEL);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Mc.waterSource() : super.getFluidState(state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Con el cable en la mano el click es para cablear, no para accionar:
        // dejarlo pasar hace que lo atienda el item.
        if (com.elthisboy.nightlights.items.custom.Cable.isHolding(player)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                // Shift+Click: cycle channel 0→1→2...→8→0
                int next = (state.getValue(CHANNEL) + 1) % 9;
                level.setBlock(pos, state.setValue(CHANNEL, next), 3);
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(next == 0
                    ? "block.nightlights.channel.none"
                    : "block.nightlights.channel.set", next));
            } else {
                // Normal click: toggle
                boolean nowOn = !state.getValue(ACTIVATED);
                level.setBlock(pos, state.setValue(ACTIVATED, nowOn), 3);
                level.playSound(null, pos, ModSounds.lightOn,
                        SoundSource.BLOCKS, 0.6F, ModSounds.lightPitch(nowOn));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
            level.playSound(null, pos, ModSounds.lightOn,
                    SoundSource.BLOCKS, 0.6F, ModSounds.lightPitch(activate));
        }
    }

    // ── Sujecion ──────────────────────────────────────────────────────────────

    /**
     * Hacia donde queda el bloque que sostiene esta luz, o null si se sostiene
     * sola.
     *
     * Por defecto null: una luz no pide apoyo salvo que su clase diga lo
     * contrario. Las que lo piden lo devuelven segun como se colocan (pegada a
     * la cara donde hiciste click, o apoyada en el piso).
     */
    @org.jetbrains.annotations.Nullable
    protected Direction supportDirection(BlockState state) {
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return com.elthisboy.nightlights.blocks.LightSupport.canSurvive(level, pos, supportDirection(state));
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
                                     net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     net.minecraft.util.RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        BlockState fallen = com.elthisboy.nightlights.blocks.LightSupport.dropIfUnsupported(
                state, direction, level, pos, supportDirection(state));
        if (fallen != null) return fallen;

        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }
}
