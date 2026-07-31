package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ModernLight4 extends AbstractNightLight {
    public static final MapCodec<ModernLight4> CODEC = simpleCodec(ModernLight4::new);

    private static final VoxelShape SHAPE_UP    = Block.box(1.0, 0.0, 1.0, 15.0,  3.0, 15.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(1.0,13.0, 1.0, 15.0, 16.0, 15.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(1.0, 1.0,13.0, 15.0, 15.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(1.0, 1.0, 0.0, 15.0, 15.0,  3.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(13.0,1.0, 1.0, 16.0, 15.0, 15.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 1.0, 1.0,  3.0, 15.0, 15.0);

    public ModernLight4(Properties settings) { super(settings, 15); }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case DOWN  -> SHAPE_DOWN;  case NORTH -> SHAPE_NORTH; case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;  case EAST  -> SHAPE_EAST;  default    -> SHAPE_UP;
        };
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
