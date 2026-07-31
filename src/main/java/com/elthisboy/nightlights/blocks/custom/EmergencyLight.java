package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Monster;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Luz de emergencia que se activa automáticamente cuando hay mobs hostiles
 * dentro de un radio de 16 bloques. Se puede desactivar el modo automático
 * con shift+click para usarla como luz normal.
 */
public class EmergencyLight extends Block implements SimpleWaterloggedBlock, ToggleableBlock {
    public static final MapCodec<EmergencyLight> CODEC = simpleCodec(EmergencyLight::new);

    public static final DirectionProperty FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    // Si AUTO=true, detecta mobs automáticamente. Si AUTO=false, funciona como luz normal.
    public static final BooleanProperty   AUTO        = BooleanProperty.create("auto");

    private static final int DETECTION_RADIUS = 16;

    private static final VoxelShape SHAPE_UP    = Block.box(3.0, 0.0, 3.0, 13.0,  4.0, 13.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(3.0,12.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(3.0, 3.0,12.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(3.0, 3.0, 0.0, 13.0, 13.0,  4.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(12.0,3.0, 3.0, 16.0, 13.0, 13.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 3.0, 3.0,  4.0, 13.0, 13.0);

    public EmergencyLight(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? 15 : 0));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(AUTO, true)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, AUTO, WATERLOGGED);
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                // Shift+click: alternar modo automático / manual
                boolean newAuto = !state.getValue(AUTO);
                level.setBlock(pos, state.setValue(AUTO, newAuto), 3);
                player.displayClientMessage(Component.translatable(newAuto
                    ? "block.nightlights.emergency_light.mode_auto"
                    : "block.nightlights.emergency_light.mode_manual"), true);
            } else if (!state.getValue(AUTO)) {
                // Click en modo manual: toggle normal
                level.setBlock(pos, state.cycle(ACTIVATED), 3);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // Deteccion de mobs — usa randomTick (servidor, requiere isRandomlyTicking=true)
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AUTO)) {
            AABB box = new AABB(pos).inflate(DETECTION_RADIUS);
            List<Monster> hostiles = level.getEntitiesOfClass(Monster.class, box, e -> true);
            boolean shouldBeActive = !hostiles.isEmpty();
            if (shouldBeActive != state.getValue(ACTIVATED)) {
                level.setBlock(pos, state.setValue(ACTIVATED, shouldBeActive), 3);
            }
        }
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AUTO);
    }

    @Override
    public void toggleState(Level level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
