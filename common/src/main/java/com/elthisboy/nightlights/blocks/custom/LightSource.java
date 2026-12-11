package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Invisible light-emitting block used by the Portable Lantern.
 * No collision, no drops, no model. Light level set by LEVEL property.
 * Placed and removed automatically — never shows in inventory.
 */
public class LightSource extends Block {
    public static final MapCodec<LightSource> CODEC = Mc.blockCodec(LightSource::new);
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 15);

    public LightSource(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(LEVEL)));
        registerDefaultState(getStateDefinition().any().setValue(LEVEL, 15));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override public boolean propagatesSkylightDown(BlockState state) { return true; }
    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() { return CODEC; }
}
