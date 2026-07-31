package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.blocks.Placement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Luz electrica generica: se enciende y apaga, responde a switches y sensores,
 * y lo unico que la distingue de otra son sus hitboxes y su nivel de luz.
 *
 * Reemplaza a las ~14 clases que solo se diferenciaban en seis numeros.
 * Ver {@link com.elthisboy.nightlights.blocks.LightCatalog}.
 */
public class NightLightBlock extends AbstractNightLight {

    private final Map<Direction, VoxelShape> shapes;
    private final Placement placement;

    public NightLightBlock(Properties settings, int lightLevel,
                           Map<Direction, VoxelShape> shapes, Placement placement) {
        super(settings, lightLevel);
        this.shapes = shapes;
        this.placement = placement;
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
}
