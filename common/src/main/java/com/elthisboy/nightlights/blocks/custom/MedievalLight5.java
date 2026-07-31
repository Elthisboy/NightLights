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

public class MedievalLight5 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight5> CODEC = simpleCodec(MedievalLight5::new);
    private static final VoxelShape SHAPE_UP = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public MedievalLight5(Properties settings) { super(settings, 14); }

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
        double x = pos.getX() + 0.88, y = pos.getY() + 0.95, z = pos.getZ() + 0.5;
        double x2 = pos.getX() + 0.13, y2 = pos.getY() + 0.95, z2 = pos.getZ() + 0.5;
        double x3 = pos.getX() + 0.5,  y3 = pos.getY() + 0.95, z3 = pos.getZ() + 0.88;
        double x4 = pos.getX() + 0.5,  y4 = pos.getY() + 0.95, z4 = pos.getZ() + 0.13;
        switch (facing) {
            case NORTH, SOUTH -> {
                level.addParticle(ParticleTypes.FLAME, x,  y,  z,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x2, y2, z2, 0, 0.005, 0);
            }
            case EAST, WEST -> {
                level.addParticle(ParticleTypes.FLAME, x3, y3, z3, 0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x4, y4, z4, 0, 0.005, 0);
            }
            default -> {}
        }
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
