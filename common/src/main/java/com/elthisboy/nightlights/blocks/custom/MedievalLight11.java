package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MedievalLight11 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight11> CODEC = simpleCodec(MedievalLight11::new);
    private static final VoxelShape SHAPE_UP = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public MedievalLight11(Properties settings) { super(settings, 14); }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_UP;
    }

    @Override
    protected void spawnFlameParticles(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double x = pos.getX(), y = pos.getY(), z = pos.getZ();
        switch (facing) {
            case NORTH -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.125, y + 1,   z + 0.5,  0, 0.006, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 1.2, z + 0.5,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.8, z + 0.85, 0, 0.002, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.65,z + 0.125,0, 0.0003,0);
            }
            case SOUTH -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.125, y + 1.2, z + 0.5,  0, 0.006, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 1,   z + 0.5,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.65,z + 0.85, 0, 0.002, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 0.8, z + 0.125,0, 0.0003,0);
            }
            case EAST -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.125, y + 0.8, z + 0.5,  0, 0.006, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 0.65,z + 0.5,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1.2, z + 0.85, 0, 0.002, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1,   z + 0.125,0, 0.0003,0);
            }
            case WEST -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.125, y + 0.65,z + 0.5,  0, 0.006, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.85,  y + 0.8, z + 0.5,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1,   z + 0.85, 0, 0.002, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.5,   y + 1.2, z + 0.125,0, 0.0003,0);
            }
            default -> {}
        }
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
