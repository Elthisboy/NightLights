package com.elthisboy.nightlights.blocks.customs;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
public class MedievalLight3 extends AbstractNightLight {
    public static final MapCodec<MedievalLight3> CODEC = simpleCodec(MedievalLight3::new);
    private static final VoxelShape SU=Block.box(2,0,2,14,12,14),SD=Block.box(2,4,2,14,16,14);
    private static final VoxelShape SN=Block.box(2,2,4,14,14,16),SS=Block.box(2,2,0,14,14,12);
    private static final VoxelShape SW=Block.box(4,2,2,16,14,14),SE=Block.box(0,2,2,12,14,14);
    public MedievalLight3(Properties p) { super(p, 14); }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext c) {
        return switch(s.getValue(FACING)){case DOWN->SD;case NORTH->SN;case SOUTH->SS;case WEST->SW;case EAST->SE;default->SU;};
    }
    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
