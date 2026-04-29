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

public class ModernLight1 extends AbstractNightLight {
    public static final MapCodec<ModernLight1> CODEC = simpleCodec(ModernLight1::new);
    private static final VoxelShape SHAPE_UP    = Block.box(3,0,3,13,4,13);
    private static final VoxelShape SHAPE_DOWN  = Block.box(3,12,3,13,16,13);
    private static final VoxelShape SHAPE_NORTH = Block.box(3,3,12,13,13,16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(3,3,0,13,13,4);
    private static final VoxelShape SHAPE_WEST  = Block.box(12,3,3,16,13,13);
    private static final VoxelShape SHAPE_EAST  = Block.box(0,3,3,4,13,13);
    public ModernLight1(Properties p) { super(p, 14); }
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
