package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MedievalLight5 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight5> CODEC = createCodec(MedievalLight5::new);
    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public MedievalLight5(Settings settings) { super(settings, 14); }

    @Nullable @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE_UP;
    }

    @Override
    protected void spawnFlameParticles(World world, BlockPos pos, BlockState state) {
        Direction facing = state.get(FACING);
        double x = pos.getX() + 0.88, y = pos.getY() + 0.95, z = pos.getZ() + 0.5;
        double x2 = pos.getX() + 0.13, y2 = pos.getY() + 0.95, z2 = pos.getZ() + 0.5;
        double x3 = pos.getX() + 0.5,  y3 = pos.getY() + 0.95, z3 = pos.getZ() + 0.88;
        double x4 = pos.getX() + 0.5,  y4 = pos.getY() + 0.95, z4 = pos.getZ() + 0.13;
        switch (facing) {
            case NORTH, SOUTH -> {
                world.addParticle(ParticleTypes.FLAME, x,  y,  z,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x2, y2, z2, 0, 0.005, 0);
            }
            case EAST, WEST -> {
                world.addParticle(ParticleTypes.FLAME, x3, y3, z3, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x4, y4, z4, 0, 0.005, 0);
            }
            default -> {}
        }
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
