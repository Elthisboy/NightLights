package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

public class MedievalLight3 extends AbstractNightLight {
    public static final MapCodec<MedievalLight3> CODEC = createCodec(MedievalLight3::new);

    private static final VoxelShape SHAPE_UP    = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);
    private static final VoxelShape SHAPE_DOWN  = Block.createCuboidShape(2.0, 4.0, 2.0, 14.0, 16.0, 14.0);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(2.0, 2.0, 4.0, 14.0, 14.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(2.0, 2.0, 0.0, 14.0, 14.0, 12.0);
    private static final VoxelShape SHAPE_WEST  = Block.createCuboidShape(4.0, 2.0, 2.0, 16.0, 14.0, 14.0);
    private static final VoxelShape SHAPE_EAST  = Block.createCuboidShape(0.0, 2.0, 2.0, 12.0, 14.0, 14.0);

    public MedievalLight3(Settings settings) { super(settings, 14); }

    @Nullable @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState()
                .with(FACING, ctx.getSide())
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case DOWN  -> SHAPE_DOWN;  case NORTH -> SHAPE_NORTH; case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;  case EAST  -> SHAPE_EAST;  default    -> SHAPE_UP;
        };
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
