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

public class MedievalLight11 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight11> CODEC = createCodec(MedievalLight11::new);
    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public MedievalLight11(Settings settings) { super(settings, 14); }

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
        double x = pos.getX(), y = pos.getY(), z = pos.getZ();
        switch (facing) {
            case NORTH -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.125, y + 1,   z + 0.5,  0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 1.2, z + 0.5,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.8, z + 0.85, 0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.65,z + 0.125,0, 0.0003,0);
            }
            case SOUTH -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.125, y + 1.2, z + 0.5,  0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 1,   z + 0.5,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.65,z + 0.85, 0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.8, z + 0.125,0, 0.0003,0);
            }
            case EAST -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.125, y + 0.8, z + 0.5,  0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 0.65,z + 0.5,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1.2, z + 0.85, 0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1,   z + 0.125,0, 0.0003,0);
            }
            case WEST -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.125, y + 0.65,z + 0.5,  0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 0.8, z + 0.5,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1,   z + 0.85, 0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1.2, z + 0.125,0, 0.0003,0);
            }
            default -> {}
        }
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
