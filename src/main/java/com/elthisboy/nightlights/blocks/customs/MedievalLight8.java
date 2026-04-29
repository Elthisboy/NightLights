package com.elthisboy.nightlights.blocks.customs;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
public class MedievalLight8 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight8> CODEC = simpleCodec(MedievalLight8::new);
    private static final VoxelShape S = Block.box(1,0,1,15,12,15);
    public MedievalLight8(Properties p) { super(p, 14); }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext c) { return S; }
    @Override protected void spawnFlameParticles(Level world, BlockPos pos, BlockState state) {
        double x=pos.getX()+0.5,y=pos.getY()+0.85,z=pos.getZ()+0.5;
        world.addParticle(ParticleTypes.FLAME,x-0.25,y,z-0.25,0,0.005,0);
        world.addParticle(ParticleTypes.FLAME,x+0.25,y,z+0.25,0,0.005,0);
        world.addParticle(ParticleTypes.FLAME,x-0.25,y,z+0.25,0,0.005,0);
        world.addParticle(ParticleTypes.FLAME,x+0.25,y,z-0.25,0,0.005,0);
    }
    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
