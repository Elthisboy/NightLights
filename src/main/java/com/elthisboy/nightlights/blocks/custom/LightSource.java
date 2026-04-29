package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/**
 * Invisible light-emitting block used by the Portable Lantern.
 * No collision, no drops, no model. Light level set by LEVEL property.
 * Placed and removed automatically — never shows in inventory.
 */
public class LightSource extends Block {
    public static final MapCodec<LightSource> CODEC = createCodec(LightSource::new);
    public static final IntProperty LEVEL = IntProperty.of("level", 1, 15);

    public LightSource(Settings settings) {
        super(settings.luminance(state -> state.get(LEVEL)));
        setDefaultState(getStateManager().getDefaultState().with(LEVEL, 15));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext ctx) {
        return VoxelShapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext ctx) {
        return VoxelShapes.empty();
    }

    @Override public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) { return true; }
    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
