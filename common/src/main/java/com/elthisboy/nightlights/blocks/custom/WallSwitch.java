package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.config.NightLightsConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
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
import org.jetbrains.annotations.Nullable;

public class WallSwitch extends Block implements SimpleWaterloggedBlock, ToggleableBlockSwitch {
    public static final MapCodec<WallSwitch> CODEC = simpleCodec(WallSwitch::new);
    public static final DirectionProperty FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty   POWERED     = BooleanProperty.create("powered");
    // Channel 0 = controls ALL lights regardless of their channel
    // Channel 1-8 = controls only lights on the same channel
    public static final IntegerProperty CHANNEL = IntegerProperty.create("channel", 0, 8);

    private static final VoxelShape SHAPE_UP    = Block.box(5.0, 0.0, 5.0, 11.0,  5.0, 11.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(5.0,11.0, 5.0, 11.0, 16.0, 11.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(5.0, 5.0,11.0, 11.0, 11.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(5.0, 5.0, 0.0, 11.0, 11.0,  5.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(11.0,5.0, 5.0, 16.0, 11.0, 11.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 5.0, 5.0,  5.0, 11.0, 11.0);

    public WallSwitch(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? 1 : 0));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(POWERED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, POWERED, CHANNEL);
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case DOWN  -> SHAPE_DOWN;  case NORTH -> SHAPE_NORTH; case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;  case EAST  -> SHAPE_EAST;  default    -> SHAPE_UP;
        };
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            if (player.isShiftKeyDown()) {
                // Shift+Click: cycle channel
                int next = (state.getValue(CHANNEL) + 1) % 9;
                level.setBlock(pos, state.setValue(CHANNEL, next), 3);
                player.displayClientMessage(Component.translatable(next == 0
                    ? "block.nightlights.channel.none"
                    : "block.nightlights.channel.set", next), true);
            } else {
                // Normal click: toggle and propagate
                BlockState newState = state.cycle(ACTIVATED);
                level.setBlock(pos, newState, 3);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK,
                        SoundSource.BLOCKS, 0.3F, newState.getValue(ACTIVATED) ? 0.6F : 0.5F);
                propagate(serverLevel, pos, newState.getValue(ACTIVATED), state.getValue(CHANNEL));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (level instanceof ServerLevel serverLevel) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, powered), 3);
                if (powered != state.getValue(ACTIVATED)) {
                    propagate(serverLevel, pos, powered, state.getValue(CHANNEL));
                }
            }
        }
    }

    private void propagate(ServerLevel level, BlockPos switchPos, boolean activate, int switchChannel) {
        int radius = NightLightsConfig.get().wallSwitchRadius;
        for (BlockPos targetPos : BlockPos.betweenClosed(
                switchPos.offset(-radius, -radius, -radius),
                switchPos.offset(radius, radius, radius))) {
            if (targetPos.equals(switchPos)) continue;
            BlockPos immutable = targetPos.immutable();
            BlockState targetState = level.getBlockState(immutable);
            if (!(targetState.getBlock() instanceof ToggleableBlock toggleable)) continue;
            if (targetState.getBlock() instanceof AbstractCandleLight) continue;

            // Channel 0 on switch = affects all lights
            // Channel 1-8 on switch = only affects lights with same channel OR lights on channel 0
            if (targetState.hasProperty(AbstractNightLight.CHANNEL)) {
                int lightChannel = targetState.getValue(AbstractNightLight.CHANNEL);
                if (switchChannel != 0 && lightChannel != 0 && lightChannel != switchChannel) continue;
            }
            toggleable.toggleState(level, immutable, targetState, activate);
        }
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
