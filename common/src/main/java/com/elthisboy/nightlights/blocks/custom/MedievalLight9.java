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

public class MedievalLight9 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight9> CODEC = simpleCodec(MedievalLight9::new);

    private static final VoxelShape SHAPE_UP    = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);

    public MedievalLight9(Properties settings) { super(settings, 14); }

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

    @Override
    protected void spawnFlameParticles(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.75;
        double z = pos.getZ() + 0.5;
        switch (facing) {
            case NORTH -> {
                level.addParticle(ParticleTypes.FLAME, x,        y + 0.2, z - 0.115, 0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.2, z + 0.2,   0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.2, z + 0.2,   0, 0.005, 0);
            }
            case SOUTH -> {
                level.addParticle(ParticleTypes.FLAME, x,        y + 0.2, z + 0.115, 0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.2, z - 0.2,   0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.2, z - 0.2,   0, 0.005, 0);
            }
            case EAST -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.115, y + 0.2, z,        0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x - 0.2,   y + 0.2, z + 0.4,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x - 0.2,   y + 0.2, z - 0.4,  0, 0.005, 0);
            }
            case WEST -> {
                level.addParticle(ParticleTypes.FLAME, x - 0.115, y + 0.2, z,        0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.2,   y + 0.2, z + 0.4,  0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x + 0.2,   y + 0.2, z - 0.4,  0, 0.005, 0);
            }
            case UP -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.5, z,        0, 0.006, 0);
                level.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.5, z,        0, 0.005, 0);
                level.addParticle(ParticleTypes.FLAME, x,        y + 0.5, z + 0.4,  0, 0.002, 0);
                level.addParticle(ParticleTypes.FLAME, x,        y + 0.5, z - 0.4,  0, 0.003, 0);
            }
            case DOWN -> {
                level.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.1, z,        0, 0.004, 0);
                level.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.1, z,        0, 0.002, 0);
                level.addParticle(ParticleTypes.FLAME, x,        y + 0.1, z + 0.4,  0, 0.006, 0);
                level.addParticle(ParticleTypes.FLAME, x,        y + 0.1, z - 0.4,  0, 0.003, 0);
            }
        }
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
