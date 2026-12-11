package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Luz con 4 niveles de intensidad: 0 (apagado), 5, 10, 15.
 * Click: sube un nivel. Shift+Click: apaga directamente.
 */
public class DimmableLight extends Block implements SimpleWaterloggedBlock, ToggleableBlock {
    public static final MapCodec<DimmableLight> CODEC = Mc.blockCodec(DimmableLight::new);

    public static final EnumProperty<Direction> FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    // 0 = apagado, 1 = tenue (5), 2 = medio (10), 3 = máximo (15)
    public static final IntegerProperty LIGHT_LEVEL = IntegerProperty.create("light_level", 0, 3);

    private static final VoxelShape SHAPE_UP    = Block.box(1.0, 0.0, 1.0, 15.0,  3.0, 15.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(1.0,13.0, 1.0, 15.0, 16.0, 15.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(1.0, 1.0,13.0, 15.0, 15.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(1.0, 1.0, 0.0, 15.0, 15.0,  3.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(13.0,1.0, 1.0, 16.0, 15.0, 15.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 1.0, 1.0,  3.0, 15.0, 15.0);

    public DimmableLight(Properties settings) {
        super(settings.lightLevel(state -> switch (state.getValue(LIGHT_LEVEL)) {
            case 1 -> 5; case 2 -> 10; case 3 -> 15; default -> 0;
        }));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(LIGHT_LEVEL, 0)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIGHT_LEVEL, WATERLOGGED);
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Mc.waterSource() : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case DOWN  -> SHAPE_DOWN;  case NORTH -> SHAPE_NORTH; case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;  case EAST  -> SHAPE_EAST;  default    -> SHAPE_UP;
        };
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Con el cable en la mano el click es para cablear, no para accionar:
        // dejarlo pasar hace que lo atienda el item.
        if (com.elthisboy.nightlights.items.custom.Cable.isHolding(player)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                // Shift+click: apagar
                level.setBlock(pos, state.setValue(LIGHT_LEVEL, 0), 3);
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable("block.nightlights.dimmable_light.off"));
            } else {
                // Click: subir nivel (cicla 0→1→2→3→0)
                int next = (state.getValue(LIGHT_LEVEL) + 1) % 4;
                level.setBlock(pos, state.setValue(LIGHT_LEVEL, next), 3);
                String[] keys = {
                    "block.nightlights.dimmable_light.level_0",
                    "block.nightlights.dimmable_light.level_1",
                    "block.nightlights.dimmable_light.level_2",
                    "block.nightlights.dimmable_light.level_3"
                };
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(keys[next]));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        boolean isOff = state.getValue(LIGHT_LEVEL) == 0;
        // Solo actua si el estado actual no coincide ya con lo pedido
        if (isOff == activate) {
            level.setBlock(pos, state.setValue(LIGHT_LEVEL, activate ? 3 : 0), 3);
        }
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
                state, direction, level, pos, support(state));
        if (fallen != null) return fallen;

        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** Es un panel fino pegado a una cara: sin esa cara queda flotando. */
    private static Direction support(BlockState state) {
        return com.elthisboy.nightlights.blocks.Placement.CLICKED_FACE.support(state.getValue(FACING));
    }

    @Override
    public boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return com.elthisboy.nightlights.blocks.LightSupport.canSurvive(level, pos, support(state));
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() { return CODEC; }
}
