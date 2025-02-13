package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;

public class ModernLight10 extends Block implements Waterloggable, ToggleableBlock {
    public static final DirectionProperty FACING = Properties.FACING;
    public static final BooleanProperty ACTIVATED = BooleanProperty.of("activated");
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;

    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty WEST = BooleanProperty.of("west");

    public ModernLight10(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 15 : 0));
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)
                .with(WATERLOGGED, false)
                .with(NORTH, false)
                .with(SOUTH, false)
                .with(EAST, false)
                .with(WEST, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, NORTH, SOUTH, EAST, WEST);
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) { // Solo cambia si el estado es diferente
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        World world = ctx.getWorld();
        BlockPos pos = ctx.getBlockPos();
        boolean waterlogged = world.getFluidState(pos).isOf(Fluids.WATER);

        return this.getDefaultState()
                .with(FACING, ctx.getSide())
                .with(WATERLOGGED, waterlogged)
                .with(NORTH, hasSolidSide(world, pos.north()))
                .with(SOUTH, hasSolidSide(world, pos.south()))
                .with(EAST, hasSolidSide(world, pos.east()))
                .with(WEST, hasSolidSide(world, pos.west()));
    }

    private boolean hasSolidSide(World world, BlockPos pos) {
        return world.getBlockState(pos).isOpaqueFullCube(world, pos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        VoxelShape shape = VoxelShapes.empty();

        if (state.get(WEST)) shape = VoxelShapes.union(shape, Block.createCuboidShape(14.0, 0.0, 0.0, 16.0, 16.0, 0.0));

        if (state.get(NORTH)) shape = VoxelShapes.union(shape, Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 2.0, 2.0));

        if (state.get(SOUTH)) shape = VoxelShapes.union(shape, Block.createCuboidShape(0.0, 0.0, 14.0, 16.0, 2.0, 16.0)); //listo

        if (state.get(EAST)) shape = VoxelShapes.union(shape, Block.createCuboidShape(14.0, 0.0, 0.0, 16.0, 2.0, 16.0));

        return shape.isEmpty() ? Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 1.0, 16.0) : shape;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState newState = state.cycle(ACTIVATED);
            world.setBlockState(pos, newState, 3);
        }
        return ActionResult.SUCCESS;
    }
}
