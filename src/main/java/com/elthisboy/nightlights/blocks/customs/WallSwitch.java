package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * Wall Switch — Controls nearby electric lights (non-candle) within 5 blocks.
 *
 * Normal click:     toggle + play sound + propagate
 * Shift+Click:      cycle channel 0→1→2...→8→0
 * Redstone signal:  when powered state changes, propagate accordingly
 *                   (POWERED tracks redstone; ACTIVATED tracks click state)
 *
 * Channel 0:  controls ALL lights regardless of their channel
 * Channel 1–8: only controls lights on the same channel (or lights on channel 0)
 *
 * Candle lights (AbstractCandleLight) are always ignored.
 */
public class WallSwitch extends Block implements ToggleableBlockSwitch {
    public static final DirectionProperty FACING     = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED  = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** True when a redstone signal is currently applied. */
    public static final BooleanProperty   POWERED    = BooleanProperty.create("powered");
    /** Channel 0 = no channel (controls all). 1–8 = specific channel. */
    public static final IntegerProperty   CHANNEL    = IntegerProperty.create("channel", 0, 8);

    private static final VoxelShape SHAPE_UP    = Block.box(5.0, 0.0, 5.0, 11.0,  5.0, 11.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(5.0,11.0, 5.0, 11.0, 16.0, 11.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(5.0, 5.0,11.0, 11.0, 11.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(5.0, 5.0, 0.0, 11.0, 11.0,  5.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(11.0,5.0, 5.0, 16.0, 11.0, 11.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 5.0, 5.0,  5.0, 11.0, 11.0);

    public WallSwitch(Properties properties) {
        super(properties.lightLevel(state -> state.getValue(ACTIVATED) ? 1 : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, POWERED, CHANNEL);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, context.getClickedFace())
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case DOWN  -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;
            case EAST  -> SHAPE_EAST;
            default    -> SHAPE_UP;
        };
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult result) {
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                // Cycle channel
                int next = (state.getValue(CHANNEL) + 1) % 9;
                level.setBlock(pos, state.setValue(CHANNEL, next), 3);
                player.displayClientMessage(Component.translatable(
                        next == 0 ? "block.nightlights.channel.none"
                                  : "block.nightlights.channel.set", next), true);
            } else {
                // Toggle
                BlockState newState = state.cycle(ACTIVATED);
                level.setBlock(pos, newState, 3);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK,
                        SoundSource.BLOCKS, 0.3f, newState.getValue(ACTIVATED) ? 0.6f : 0.5f);
                propagate(level, pos, newState.getValue(ACTIVATED), state.getValue(CHANNEL));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Respond to redstone signals. */
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                 BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, powered), 3);
                if (powered != state.getValue(ACTIVATED)) {
                    propagate(level, pos, powered, state.getValue(CHANNEL));
                }
            }
        }
    }

    private void propagate(Level level, BlockPos switchPos, boolean activate, int switchChannel) {
        int radius = 5;
        for (BlockPos targetPos : BlockPos.betweenClosed(
                switchPos.offset(-radius, -radius, -radius),
                switchPos.offset(radius, radius, radius))) {
            if (targetPos.equals(switchPos)) continue;
            BlockPos immutable = targetPos.immutable();
            BlockState targetState = level.getBlockState(immutable);

            if (!(targetState.getBlock() instanceof ToggleableBlock toggleable)) continue;
            // Skip candle lights — they don't respond to switches
            if (targetState.getBlock() instanceof AbstractCandleLight) continue;

            // Channel logic:
            // Switch channel 0   → controls ALL lights regardless of their channel
            // Switch channel 1-8 → controls ONLY lights with that exact channel (channel 0 lights do NOT respond)
            if (targetState.hasProperty(AbstractNightLight.CHANNEL)) {
                int lightChannel = targetState.getValue(AbstractNightLight.CHANNEL);
                if (switchChannel != 0 && lightChannel != switchChannel) continue;
            }

            toggleable.toggleState((ServerLevel) level, immutable, targetState, activate);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public void toggleState(Level level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }
}
