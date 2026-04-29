package com.elthisboy.nightlights.blocks.customs;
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
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
public class MedievalLight12 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight12> CODEC = simpleCodec(MedievalLight12::new);
    private static final VoxelShape S = Block.box(1,0,1,15,16,15);
    public MedievalLight12(Properties p) { super(p, 14); }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext c) { return S; }
    @Override protected void spawnFlameParticles(Level world, BlockPos pos, BlockState state) {
        Direction f=state.getValue(FACING);
        double x=pos.getX(),y=pos.getY(),z=pos.getZ();
        switch(f){
            case NORTH->{world.addParticle(ParticleTypes.FLAME,x+0.125,y+1,z+0.5,0,0.006,0);world.addParticle(ParticleTypes.FLAME,x+0.85,y+1.2,z+0.5,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+0.8,z+0.85,0,0.002,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+0.65,z+0.125,0,0.0003,0);}
            case SOUTH->{world.addParticle(ParticleTypes.FLAME,x+0.125,y+1.2,z+0.5,0,0.006,0);world.addParticle(ParticleTypes.FLAME,x+0.85,y+1,z+0.5,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+0.65,z+0.85,0,0.002,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+0.8,z+0.125,0,0.0003,0);}
            case EAST->{world.addParticle(ParticleTypes.FLAME,x+0.125,y+0.8,z+0.5,0,0.006,0);world.addParticle(ParticleTypes.FLAME,x+0.85,y+0.65,z+0.5,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+1.2,z+0.85,0,0.002,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+1,z+0.125,0,0.0003,0);}
            case WEST->{world.addParticle(ParticleTypes.FLAME,x+0.125,y+0.65,z+0.5,0,0.006,0);world.addParticle(ParticleTypes.FLAME,x+0.85,y+0.8,z+0.5,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+1,z+0.85,0,0.002,0);world.addParticle(ParticleTypes.FLAME,x+0.5,y+1.2,z+0.125,0,0.0003,0);}
            default->{}
        }
    }
    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
