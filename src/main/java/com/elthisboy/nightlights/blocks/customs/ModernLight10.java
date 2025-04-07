package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;

public class ModernLight10 extends Block implements SimpleWaterloggedBlock, ToggleableBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty WEST = BooleanProperty.create("west");

    public ModernLight10(BlockBehaviour.Properties properties) {
        super(properties.lightLevel(state -> state.getValue(ACTIVATED) ? 15 : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false)
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, NORTH, SOUTH, EAST, WEST);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean waterlogged = world.getFluidState(pos).getType() == Fluids.WATER;

        return this.defaultBlockState()
                .setValue(FACING, context.getClickedFace())
                .setValue(WATERLOGGED, waterlogged)
                .setValue(NORTH, hasSolidSide(world, pos.north()))
                .setValue(SOUTH, hasSolidSide(world, pos.south()))
                .setValue(EAST, hasSolidSide(world, pos.east()))
                .setValue(WEST, hasSolidSide(world, pos.west()));
    }

    private boolean hasSolidSide(Level world, BlockPos pos) {
        return world.getBlockState(pos).isSolidRender(world, pos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        VoxelShape shape = Shapes.empty();

        if (state.getValue(WEST)) shape = Shapes.or(shape, Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 0.0));
        if (state.getValue(NORTH)) shape = Shapes.or(shape, Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 2.0));
        if (state.getValue(SOUTH)) shape = Shapes.or(shape, Block.box(0.0, 0.0, 14.0, 16.0, 2.0, 16.0));
        if (state.getValue(EAST)) shape = Shapes.or(shape, Block.box(14.0, 0.0, 0.0, 16.0, 2.0, 16.0));

        return shape.isEmpty() ? Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0) : shape;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
        if (!level.isClientSide) { // Solo ejecuta en el servidor
            BlockState newState = state.cycle(ACTIVATED);
            level.setBlock(pos, newState, 3);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) { // Solo cambia si el estado es diferente
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }
}
