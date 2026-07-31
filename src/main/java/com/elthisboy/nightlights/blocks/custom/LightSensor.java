package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Light sensor that automatically controls nearby lights.
 * Mode A (NIGHT): turns lights ON at night/dark, OFF during day.
 * Mode B (DARK):  turns lights ON when block light level < 8 (underground too).
 * Shift+Click to toggle between modes.
 */
public class LightSensor extends Block implements SimpleWaterloggedBlock, ToggleableBlock {
    public static final MapCodec<LightSensor> CODEC = simpleCodec(LightSensor::new);

    public static final DirectionProperty FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    // false = night mode (sky light), true = dark mode (any light)
    public static final BooleanProperty   DARK_MODE   = BooleanProperty.create("dark_mode");

    private static final int SENSOR_RADIUS = 8;
    private static final int TICK_INTERVAL = 40; // check every 2 seconds

    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 3.0, 15.0);

    public LightSensor(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? 8 : 0));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(DARK_MODE, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, DARK_MODE, WATERLOGGED);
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
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                boolean newMode = !state.getValue(DARK_MODE);
                level.setBlock(pos, state.setValue(DARK_MODE, newMode), 3);
                player.displayClientMessage(Component.translatable(newMode
                    ? "block.nightlights.light_sensor.mode_dark"
                    : "block.nightlights.light_sensor.mode_night"), true);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK,
                        SoundSource.BLOCKS, 0.3F, 0.7F);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean notify) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, TICK_INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean shouldActivate = shouldLightsBeOn(state, level, pos);
        if (shouldActivate != state.getValue(ACTIVATED)) {
            level.setBlock(pos, state.setValue(ACTIVATED, shouldActivate), 3);
            propagate(level, pos, shouldActivate);
        }
        // Always reschedule
        level.scheduleTick(pos, this, TICK_INTERVAL);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) { return false; }

    private boolean shouldLightsBeOn(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.getValue(DARK_MODE)) {
            // Dark mode: ON when the total light level at this position is low
            // This covers underground AND nighttime
            int skyLight   = level.getBrightness(LightLayer.SKY,   pos);
            int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
            int totalLight = Math.max(skyLight, blockLight);
            return totalLight < 8;
        } else {
            // Night mode: follows the day/night cycle
            // We check the time of day directly for reliability
            long time = level.getDayTime() % 24000;
            return time >= 13000 && time <= 23000;
        }
    }

    private void propagate(Level level, BlockPos sensorPos, boolean activate) {
        for (BlockPos targetPos : BlockPos.betweenClosed(
                sensorPos.offset(-SENSOR_RADIUS, -SENSOR_RADIUS, -SENSOR_RADIUS),
                sensorPos.offset(SENSOR_RADIUS, SENSOR_RADIUS, SENSOR_RADIUS))) {
            BlockPos immutable = targetPos.immutable();
            BlockState targetState = level.getBlockState(immutable);
            if (targetState.getBlock() instanceof AbstractNightLight
                    && !(targetState.getBlock() instanceof AbstractCandleLight)) {
                ((ToggleableBlock) targetState.getBlock()).toggleState(level, immutable, targetState, activate);
            }
        }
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
