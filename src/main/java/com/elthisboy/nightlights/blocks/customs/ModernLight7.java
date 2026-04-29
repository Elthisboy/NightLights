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

public class ModernLight7 extends AbstractNightLight {
    public static final MapCodec<ModernLight7> CODEC = simpleCodec(ModernLight7::new);
    private static final VoxelShape SHAPE_UP    = Block.box(6,0,6,10,16,10);
    private static final VoxelShape SHAPE_DOWN  = Block.box(6,0,6,10,16,10);
    private static final VoxelShape SHAPE_NORTH = Block.box(6,6,0,10,10,16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(6,6,0,10,10,16);
    private static final VoxelShape SHAPE_WEST  = Block.box(0,6,6,16,10,10);
    private static final VoxelShape SHAPE_EAST  = Block.box(0,6,6,16,10,10);
    public ModernLight7(Properties p) { super(p, 15); }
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
