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

public class MedievalLight9 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight9> CODEC = createCodec(MedievalLight9::new);

    private static final VoxelShape SHAPE_UP    = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_DOWN  = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_WEST  = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_EAST  = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);

    public MedievalLight9(Settings settings) { super(settings, 14); }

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

    @Override
    protected void spawnFlameParticles(World world, BlockPos pos, BlockState state) {
        Direction facing = state.get(FACING);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.75;
        double z = pos.getZ() + 0.5;
        switch (facing) {
            case NORTH -> {
                world.addParticle(ParticleTypes.FLAME, x,        y + 0.2, z - 0.115, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.2, z + 0.2,   0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.2, z + 0.2,   0, 0.005, 0);
            }
            case SOUTH -> {
                world.addParticle(ParticleTypes.FLAME, x,        y + 0.2, z + 0.115, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.2, z - 0.2,   0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.2, z - 0.2,   0, 0.005, 0);
            }
            case EAST -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.115, y + 0.2, z,        0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.2,   y + 0.2, z + 0.4,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.2,   y + 0.2, z - 0.4,  0, 0.005, 0);
            }
            case WEST -> {
                world.addParticle(ParticleTypes.FLAME, x - 0.115, y + 0.2, z,        0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.2,   y + 0.2, z + 0.4,  0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.2,   y + 0.2, z - 0.4,  0, 0.005, 0);
            }
            case UP -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.5, z,        0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.5, z,        0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x,        y + 0.5, z + 0.4,  0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x,        y + 0.5, z - 0.4,  0, 0.003, 0);
            }
            case DOWN -> {
                world.addParticle(ParticleTypes.FLAME, x + 0.4,  y + 0.1, z,        0, 0.004, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4,  y + 0.1, z,        0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x,        y + 0.1, z + 0.4,  0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x,        y + 0.1, z - 0.4,  0, 0.003, 0);
            }
        }
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
