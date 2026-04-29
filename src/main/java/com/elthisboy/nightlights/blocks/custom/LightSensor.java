package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.tick.TickPriority;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

/**
 * Light sensor that automatically controls nearby lights.
 * Mode A (NIGHT): turns lights ON at night/dark, OFF during day.
 * Mode B (DARK):  turns lights ON when block light level < 8 (underground too).
 * Shift+Click to toggle between modes.
 */
public class LightSensor extends Block implements Waterloggable, ToggleableBlock {
    public static final MapCodec<LightSensor> CODEC = createCodec(LightSensor::new);

    public static final DirectionProperty FACING    = Properties.FACING;
    public static final BooleanProperty ACTIVATED   = BooleanProperty.of("activated");
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    // false = night mode (sky light), true = dark mode (any light)
    public static final BooleanProperty DARK_MODE   = BooleanProperty.of("dark_mode");

    private static final int SENSOR_RADIUS = 8;

    private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 3.0, 15.0);

    public LightSensor(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 8 : 0));
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)
                .with(DARK_MODE, false)
                .with(WATERLOGGED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, DARK_MODE, WATERLOGGED);
    }

    @Nullable @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState()
                .with(FACING, ctx.getSide())
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext ctx) {
        return SHAPE;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            if (player.isSneaking()) {
                boolean newMode = !state.get(DARK_MODE);
                world.setBlockState(pos, state.with(DARK_MODE, newMode), 3);
                player.sendMessage(Text.translatable(newMode
                    ? "block.nightlights.light_sensor.mode_dark"
                    : "block.nightlights.light_sensor.mode_night"), true);
                world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK,
                        SoundCategory.BLOCKS, 0.3F, 0.7F);
            }
        }
        return ActionResult.SUCCESS;
    }

    private static final int TICK_INTERVAL = 40; // check every 2 seconds

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        if (!world.isClient()) {
            world.scheduleBlockTick(pos, this, TICK_INTERVAL);
        }
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        boolean shouldActivate = shouldLightsBeOn(state, world, pos);
        if (shouldActivate != state.get(ACTIVATED)) {
            world.setBlockState(pos, state.with(ACTIVATED, shouldActivate), 3);
            propagate(world, pos, shouldActivate);
        }
        // Always reschedule
        world.scheduleBlockTick(pos, this, TICK_INTERVAL);
    }

    @Override
    public boolean hasRandomTicks(BlockState state) { return false; }

    private boolean shouldLightsBeOn(BlockState state, ServerWorld world, BlockPos pos) {
        if (state.get(DARK_MODE)) {
            // Dark mode: ON when the total light level at this position is low
            // This covers underground AND nighttime
            int skyLight   = world.getLightLevel(LightType.SKY,   pos);
            int blockLight = world.getLightLevel(LightType.BLOCK, pos);
            int totalLight = Math.max(skyLight, blockLight);
            return totalLight < 8;
        } else {
            // Night mode: follows the day/night cycle
            // isDay() returns true during daytime even underground if there is sky access
            // We check timeOfDay directly for reliability
            long time = world.getTimeOfDay() % 24000;
            boolean isNight = time >= 13000 && time <= 23000;
            return isNight;
        }
    }

    private void propagate(World world, BlockPos sensorPos, boolean activate) {
        for (BlockPos targetPos : BlockPos.iterate(
                sensorPos.add(-SENSOR_RADIUS, -SENSOR_RADIUS, -SENSOR_RADIUS),
                sensorPos.add(SENSOR_RADIUS, SENSOR_RADIUS, SENSOR_RADIUS))) {
            BlockPos immutable = targetPos.toImmutable();
            BlockState targetState = world.getBlockState(immutable);
            if (targetState.getBlock() instanceof AbstractNightLight
                    && !(targetState.getBlock() instanceof AbstractCandleLight)) {
                ((ToggleableBlock) targetState.getBlock()).toggleState(world, immutable, targetState, activate);
            }
        }
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) {
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
