package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

public class WallSwitch extends Block implements Waterloggable, ToggleableBlockSwitch {
    public static final MapCodec<WallSwitch> CODEC = createCodec(WallSwitch::new);
    public static final DirectionProperty FACING    = Properties.FACING;
    public static final BooleanProperty ACTIVATED   = BooleanProperty.of("activated");
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    public static final BooleanProperty POWERED     = BooleanProperty.of("powered");
    // Channel 0 = controls ALL lights regardless of their channel
    // Channel 1-8 = controls only lights on the same channel
    public static final IntProperty CHANNEL = IntProperty.of("channel", 0, 8);

    private static final VoxelShape SHAPE_UP    = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0,  5.0, 11.0);
    private static final VoxelShape SHAPE_DOWN  = Block.createCuboidShape(5.0,11.0, 5.0, 11.0, 16.0, 11.0);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(5.0, 5.0,11.0, 11.0, 11.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(5.0, 5.0, 0.0, 11.0, 11.0,  5.0);
    private static final VoxelShape SHAPE_WEST  = Block.createCuboidShape(11.0,5.0, 5.0, 16.0, 11.0, 11.0);
    private static final VoxelShape SHAPE_EAST  = Block.createCuboidShape(0.0, 5.0, 5.0,  5.0, 11.0, 11.0);

    public WallSwitch(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 1 : 0));
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)
                .with(POWERED, false)
                .with(CHANNEL, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, POWERED, CHANNEL);
    }

    @Nullable @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState()
                .with(FACING, ctx.getSide())
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case DOWN  -> SHAPE_DOWN;  case NORTH -> SHAPE_NORTH; case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;  case EAST  -> SHAPE_EAST;  default    -> SHAPE_UP;
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            if (player.isSneaking()) {
                // Shift+Click: cycle channel
                int next = (state.get(CHANNEL) + 1) % 9;
                world.setBlockState(pos, state.with(CHANNEL, next), 3);
                player.sendMessage(Text.translatable(next == 0
                    ? "block.nightlights.channel.none"
                    : "block.nightlights.channel.set", next), true);
            } else {
                // Normal click: toggle and propagate
                BlockState newState = state.cycle(ACTIVATED);
                world.setBlockState(pos, newState, 3);
                world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK,
                        SoundCategory.BLOCKS, 0.3F, newState.get(ACTIVATED) ? 0.6F : 0.5F);
                propagate(world, pos, newState.get(ACTIVATED), state.get(CHANNEL));
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (!world.isClient()) {
            boolean powered = world.isReceivingRedstonePower(pos);
            if (powered != state.get(POWERED)) {
                world.setBlockState(pos, state.with(POWERED, powered), 3);
                if (powered != state.get(ACTIVATED)) {
                    propagate(world, pos, powered, state.get(CHANNEL));
                }
            }
        }
    }

    private void propagate(World world, BlockPos switchPos, boolean activate, int switchChannel) {
        int radius = 5;
        for (BlockPos targetPos : BlockPos.iterate(
                switchPos.add(-radius, -radius, -radius),
                switchPos.add(radius, radius, radius))) {
            if (targetPos.equals(switchPos)) continue;
            BlockPos immutable = targetPos.toImmutable();
            BlockState targetState = world.getBlockState(immutable);
            if (!(targetState.getBlock() instanceof ToggleableBlock toggleable)) continue;
            if (targetState.getBlock() instanceof AbstractCandleLight) continue;

            // Channel 0 on switch = affects all lights
            // Channel 1-8 on switch = only affects lights with same channel OR lights on channel 0
            if (targetState.contains(AbstractNightLight.CHANNEL)) {
                int lightChannel = targetState.get(AbstractNightLight.CHANNEL);
                if (switchChannel != 0 && lightChannel != 0 && lightChannel != switchChannel) continue;
            }
            toggleable.toggleState(world, immutable, targetState, activate);
        }
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) {
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
