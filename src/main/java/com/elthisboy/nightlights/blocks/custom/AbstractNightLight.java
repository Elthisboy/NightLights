package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

/**
 * Base class for all electric lights.
 * - Normal click: toggle on/off with sound
 * - Shift+Click: cycle channel (0=no channel / 1-8)
 * - Channel 0 means "responds to all switches"
 * - Channel 1-8 means "only responds to a switch on the same channel"
 */
public abstract class AbstractNightLight extends Block implements Waterloggable, ToggleableBlock {

    public static final DirectionProperty FACING    = Properties.FACING;
    public static final BooleanProperty ACTIVATED   = BooleanProperty.of("activated");
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    public static final IntProperty CHANNEL         = IntProperty.of("channel", 0, 8);

    public AbstractNightLight(Settings settings, int lightLevel) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? lightLevel : 0));
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)
                .with(WATERLOGGED, false)
                .with(CHANNEL, 0));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, CHANNEL);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            if (player.isSneaking()) {
                // Shift+Click: cycle channel 0→1→2...→8→0
                int next = (state.get(CHANNEL) + 1) % 9;
                world.setBlockState(pos, state.with(CHANNEL, next), 3);
                String msg = next == 0
                    ? Text.translatable("block.nightlights.channel.none").getString()
                    : Text.translatable("block.nightlights.channel.set", next).getString();
                player.sendMessage(Text.translatable(next == 0
                    ? "block.nightlights.channel.none"
                    : "block.nightlights.channel.set", next), true);
            } else {
                // Normal click: toggle
                boolean nowOn = !state.get(ACTIVATED);
                world.setBlockState(pos, state.with(ACTIVATED, nowOn), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK,
                        SoundCategory.BLOCKS, 0.3F, nowOn ? 0.6F : 0.5F);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) {
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK,
                    SoundCategory.BLOCKS, 0.3F, activate ? 0.6F : 0.5F);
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
}
