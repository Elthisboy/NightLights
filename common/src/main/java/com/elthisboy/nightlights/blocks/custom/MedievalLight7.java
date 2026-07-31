package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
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

public class MedievalLight7 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight7> CODEC = simpleCodec(MedievalLight7::new);
    private static final VoxelShape SHAPE_UP = Block.box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0);

    public MedievalLight7(Properties settings) { super(settings, 14); }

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
        double x = pos.getX() + 0.5, y = pos.getY() + 0.85, z = pos.getZ() + 0.5;
        level.addParticle(ParticleTypes.FLAME, x - 0.25, y, z - 0.25, 0, 0.005, 0);
        level.addParticle(ParticleTypes.FLAME, x + 0.25, y, z + 0.25, 0, 0.005, 0);
        level.addParticle(ParticleTypes.FLAME, x - 0.25, y, z + 0.25, 0, 0.005, 0);
        level.addParticle(ParticleTypes.FLAME, x + 0.25, y, z - 0.25, 0, 0.005, 0);
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
