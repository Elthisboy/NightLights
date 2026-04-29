package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MedievalLight7 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight7> CODEC = createCodec(MedievalLight7::new);
    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 12.0, 15.0);

    public MedievalLight7(Settings settings) { super(settings, 14); }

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
        double x = pos.getX() + 0.5, y = pos.getY() + 0.85, z = pos.getZ() + 0.5;
        world.addParticle(ParticleTypes.FLAME, x - 0.25, y, z - 0.25, 0, 0.005, 0);
        world.addParticle(ParticleTypes.FLAME, x + 0.25, y, z + 0.25, 0, 0.005, 0);
        world.addParticle(ParticleTypes.FLAME, x - 0.25, y, z + 0.25, 0, 0.005, 0);
        world.addParticle(ParticleTypes.FLAME, x + 0.25, y, z - 0.25, 0, 0.005, 0);
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
