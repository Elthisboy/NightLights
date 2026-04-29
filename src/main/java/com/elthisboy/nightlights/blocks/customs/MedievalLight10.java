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
public class MedievalLight10 extends AbstractCandleLight {
    public static final MapCodec<MedievalLight10> CODEC = simpleCodec(MedievalLight10::new);
    private static final VoxelShape SU=Block.box(3,0,3,13,16,13),SD=Block.box(3,0,3,13,16,13);
    private static final VoxelShape SH=Block.box(3,3,0,13,13,16);
    public MedievalLight10(Properties p) { super(p, 14); }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext c) {
        return switch(s.getValue(FACING)){case DOWN->SD;case NORTH,SOUTH,WEST,EAST->SH;default->SU;};
    }
    @Override protected void spawnFlameParticles(Level world, BlockPos pos, BlockState state) {
        Direction f=state.getValue(FACING);
        double x=pos.getX()+0.5,y=pos.getY()+0.75,z=pos.getZ()+0.5;
        switch(f){
            case NORTH->{world.addParticle(ParticleTypes.FLAME,x,y+0.2,z-0.115,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.4,y+0.2,z+0.2,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x-0.4,y+0.2,z+0.2,0,0.005,0);}
            case SOUTH->{world.addParticle(ParticleTypes.FLAME,x,y+0.2,z+0.115,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.4,y+0.2,z-0.2,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x-0.4,y+0.2,z-0.2,0,0.005,0);}
            case EAST->{world.addParticle(ParticleTypes.FLAME,x+0.115,y+0.2,z,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x-0.2,y+0.2,z+0.4,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x-0.2,y+0.2,z-0.4,0,0.005,0);}
            case WEST->{world.addParticle(ParticleTypes.FLAME,x-0.115,y+0.2,z,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.2,y+0.2,z+0.4,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x+0.2,y+0.2,z-0.4,0,0.005,0);}
            case UP->{world.addParticle(ParticleTypes.FLAME,x+0.4,y+0.5,z,0,0.006,0);world.addParticle(ParticleTypes.FLAME,x-0.4,y+0.5,z,0,0.005,0);world.addParticle(ParticleTypes.FLAME,x,y+0.5,z+0.4,0,0.002,0);world.addParticle(ParticleTypes.FLAME,x,y+0.5,z-0.4,0,0.003,0);}
            case DOWN->{world.addParticle(ParticleTypes.FLAME,x+0.4,y+0.1,z,0,0.004,0);world.addParticle(ParticleTypes.FLAME,x-0.4,y+0.1,z,0,0.002,0);world.addParticle(ParticleTypes.FLAME,x,y+0.1,z+0.4,0,0.006,0);world.addParticle(ParticleTypes.FLAME,x,y+0.1,z-0.4,0,0.003,0);}
        }
    }
    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
