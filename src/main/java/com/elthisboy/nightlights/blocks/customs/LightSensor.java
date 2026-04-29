package com.elthisboy.nightlights.blocks.customs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Light Sensor — Automatically controls nearby lights (non-candle) within 8 blocks.
 * Checks every 2 seconds via scheduled tick.
 *
 * Mode A (DARK_MODE=false) — Night mode:
 *   Turns lights ON when time >= 13000 && <= 23000 (nighttime).
 *
 * Mode B (DARK_MODE=true) — Dark mode:
 *   Turns lights ON when max(skyLight, blockLight) < 8 — works underground too.
 *
 * Shift+Click: switch between modes.
 * Recipe: QQQ / RDR  (Q=Quartz, D=Daylight Detector, R=Redstone)
 *
 * Propagation skips AbstractCandleLight blocks (they are not controlled by switches).
 */
public class LightSensor extends AbstractNightLight {
    public static final MapCodec<LightSensor> CODEC = simpleCodec(LightSensor::new);

    /** false = Night Mode (time-based), true = Dark Mode (light-level-based) */
    public static final BooleanProperty DARK_MODE = BooleanProperty.create("dark_mode");

    private static final int SENSOR_RADIUS  = 8;
    private static final int TICK_INTERVAL  = 40; // 2 seconds
    private static final long NIGHT_START   = 13000L;
    private static final long NIGHT_END     = 23000L;
    private static final int DARK_THRESHOLD = 8;   // total light < 8 → dark

    // Sensor has no facing variants — always flat like a daylight detector
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 3.0, 15.0);

    public LightSensor(Properties properties) {
        // Emits a faint glow (8) when activated to show it's powered
        super(properties, 8);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(DARK_MODE, false)
                .setValue(WATERLOGGED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, DARK_MODE, WATERLOGGED, CHANNEL);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult hit) {
        if (!level.isClientSide && player.isShiftKeyDown()) {
            boolean newMode = !state.getValue(DARK_MODE);
            level.setBlock(pos, state.setValue(DARK_MODE, newMode), 3);
            player.displayClientMessage(Component.translatable(
                    newMode ? "block.nightlights.light_sensor.mode_dark"
                            : "block.nightlights.light_sensor.mode_night"), true);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK,
                    SoundSource.BLOCKS, 0.3f, 0.7f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, TICK_INTERVAL);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean shouldActivate = shouldLightsBeOn(state, level, pos);
        if (shouldActivate != state.getValue(ACTIVATED)) {
            level.setBlock(pos, state.setValue(ACTIVATED, shouldActivate), 3);
            propagate(level, pos, shouldActivate);
        }
        // Always reschedule
        level.scheduleTick(pos, this, TICK_INTERVAL);
    }

    private boolean shouldLightsBeOn(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.getValue(DARK_MODE)) {
            // Dark mode: ON when the total light at this position is low (covers underground)
            int skyLight   = level.getBrightness(LightLayer.SKY,   pos);
            int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
            return Math.max(skyLight, blockLight) < DARK_THRESHOLD;
        } else {
            // Night mode: time-based
            long time = level.getDayTime() % 24000L;
            return time >= NIGHT_START && time <= NIGHT_END;
        }
    }

    private void propagate(ServerLevel level, BlockPos sensorPos, boolean activate) {
        for (BlockPos targetPos : BlockPos.betweenClosed(
                sensorPos.offset(-SENSOR_RADIUS, -SENSOR_RADIUS, -SENSOR_RADIUS),
                sensorPos.offset(SENSOR_RADIUS, SENSOR_RADIUS, SENSOR_RADIUS))) {
            if (targetPos.equals(sensorPos)) continue;
            BlockPos immutable = targetPos.immutable();
            BlockState targetState = level.getBlockState(immutable);
            // Only affect electric lights — skip candles (AbstractCandleLight)
            if (targetState.getBlock() instanceof AbstractNightLight
                    && !(targetState.getBlock() instanceof AbstractCandleLight)) {
                ((ToggleableBlock) targetState.getBlock()).toggleState(level, immutable, targetState, activate);
            }
        }
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
