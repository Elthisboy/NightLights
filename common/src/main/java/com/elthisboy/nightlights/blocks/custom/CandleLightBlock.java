package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.blocks.FlamePattern;
import com.elthisboy.nightlights.blocks.Placement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Luz de fuego generica (velas, candelabros, antorchas).
 *
 * Como toda {@link AbstractCandleLight}, ignora switches y sensores: solo se
 * prende y apaga con flint and steel o con la mano vacia.
 *
 * Reemplaza a las 4 clases de vela, que solo se diferenciaban en el hitbox y
 * en donde salen las llamas.
 */
public class CandleLightBlock extends AbstractCandleLight {

    private final Map<Direction, VoxelShape> shapes;
    private final Placement placement;
    private final FlamePattern flames;

    public CandleLightBlock(Properties settings, int lightLevel,
                            Map<Direction, VoxelShape> shapes,
                            Placement placement, FlamePattern flames) {
        super(settings, lightLevel);
        this.shapes = shapes;
        this.placement = placement;
        this.flames = flames;
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, placement.facing(ctx))
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    protected void spawnFlameParticles(Level level, BlockPos pos, BlockState state) {
        flames.spawn(level, pos, state, state.getValue(FACING));
    }
}
