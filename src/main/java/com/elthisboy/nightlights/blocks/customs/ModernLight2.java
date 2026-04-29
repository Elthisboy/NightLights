package com.elthisboy.nightlights.blocks.customs;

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

public class ModernLight2 extends AbstractNightLight {
    public static final MapCodec<ModernLight2> CODEC = simpleCodec(ModernLight2::new);
    private static final VoxelShape SHAPE_UP    = Block.box(1,0,5,15,3,11);
    private static final VoxelShape SHAPE_DOWN  = Block.box(1,13,5,15,16,11);
    private static final VoxelShape SHAPE_NORTH = Block.box(1,5,13,15,11,16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(1,5,0,15,11,3);
    private static final VoxelShape SHAPE_WEST  = Block.box(13,5,1,16,11,15);
    private static final VoxelShape SHAPE_EAST  = Block.box(0,5,1,3,11,15);
    public ModernLight2(Properties p) { super(p, 14); }
    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }
    @Override
    public VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext c) {
        return switch (s.getValue(FACING)) {
            case DOWN->SHAPE_DOWN; case NORTH->SHAPE_NORTH; case SOUTH->SHAPE_SOUTH;
            case WEST->SHAPE_WEST; case EAST->SHAPE_EAST;  default->SHAPE_UP;
        };
    }
    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
