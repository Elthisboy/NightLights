package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class WoodenLamp extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final MapCodec<WoodenLamp> CODEC    = Mc.blockCodec(WoodenLamp::new);
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SHAPE_UP = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);

    public WoodenLamp(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? 15 : 0)); // Cambia la luz según el estado
        // FACING horizontal: la lampara se coloca mirando al jugador y su
        // blockstate JSON solo declara las cuatro caras horizontales. Con
        // FACING=UP por defecto, el estado que da /setblock sin propiedades no
        // tiene variante y sale el cubo de "modelo faltante".
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ACTIVATED, false) // Estado inicial apagado
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                // Mantiene la dirección según la cara donde se coloca
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                // Maneja el agua
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_UP;
    }

    // ── Sujecion ──────────────────────────────────────────────────────────────
    // Es una lampara de pie: se apoya en el piso y sin piso no se sostiene.

    @Override
    public boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return com.elthisboy.nightlights.blocks.LightSupport.canSurvive(level, pos, Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
                                     net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     net.minecraft.util.RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        BlockState fallen = com.elthisboy.nightlights.blocks.LightSupport.dropIfUnsupported(
                state, direction, level, pos, Direction.DOWN);
        if (fallen != null) return fallen;

        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Con el cable en la mano el click es para cablear, no para accionar:
        // dejarlo pasar hace que lo atienda el item.
        if (com.elthisboy.nightlights.items.custom.Cable.isHolding(player)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            BlockState newState = state.cycle(ACTIVATED);  // Cambia el estado de "ACTIVATED"
            level.setBlock(pos, newState, 3);              // Actualiza el bloque en el mundo
        }
        return InteractionResult.SUCCESS;
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
