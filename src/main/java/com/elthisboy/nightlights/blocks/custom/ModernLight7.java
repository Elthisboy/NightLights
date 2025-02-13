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
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

public class ModernLight7 extends Block implements Waterloggable, ToggleableBlock {
    public static final DirectionProperty FACING = Properties.FACING;
    public static final BooleanProperty ACTIVATED = BooleanProperty.of("activated");
    public static final MapCodec<ModernLight7> CODEC = createCodec(ModernLight7::new);
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;


    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 16.0, 11.0); //el suelo

    private static final VoxelShape SHAPE_DOWN = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
    //el techo
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(5.0, 5.0, 0.0, 11.0, 11.0, 16.0); //pared mirando al sur
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(5.0, 5.0, 0.0, 11.0, 11.0, 16.0); //pared mirando al norte

    private static final VoxelShape SHAPE_WEST = Block.createCuboidShape(0.0, 5.0, 5.0, 16.0, 11.0, 11.0);  //pared mirando al oeste
    private static final VoxelShape SHAPE_EAST = Block.createCuboidShape(0.0, 5.0, 5.0, 16.0, 11.0, 11.0);  //pared mirando al este


    public ModernLight7(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 14 : 0)); // Cambia la luz según el estado
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)); // Estado inicial apagado
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) { // Solo cambia si el estado es diferente
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
        }
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Direction side = ctx.getSide();
        return this.getDefaultState()
                .with(FACING, side) // Mantiene la dirección según la cara donde se coloca
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER)); // Maneja el agua
    }


    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case DOWN -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_UP;
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState newState = state.cycle(ACTIVATED);  // Cambia el estado de "ACTIVATED"
            world.setBlockState(pos, newState, 3);  // Actualiza el bloque en el mundo
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            // For 1.17 and below:
            // world.getFluidTickScheduler().schedule(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
            // For versions since 1.18 below 1.21.2:
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public MapCodec<? extends Block> getCodec() {
        return CODEC;
    }


}
