package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

public abstract class AbstractNightLight extends Block implements SimpleWaterloggedBlock, ToggleableBlock {

    public static final DirectionProperty FACING     = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED  = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty   CHANNEL    = IntegerProperty.create("channel", 0, 8);

    public AbstractNightLight(Properties settings, int lightLevel) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? lightLevel : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, CHANNEL);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult result) {
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                int next = (state.getValue(CHANNEL) + 1) % 9;
                level.setBlock(pos, state.setValue(CHANNEL, next), 3);
                level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON,
                        SoundSource.BLOCKS, 0.3f, 0.6f + next * 0.04f);
                player.displayClientMessage(Component.translatable(
                        next == 0 ? "block.nightlights.channel.none"
                                  : "block.nightlights.channel.set", next), true);
            } else {
                boolean nowOn = !state.getValue(ACTIVATED);
                level.setBlock(pos, state.setValue(ACTIVATED, nowOn), 3);
                level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON,
                        SoundSource.BLOCKS, 0.3f, nowOn ? 0.6f : 0.5f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON,
                    SoundSource.BLOCKS, 0.3f, activate ? 0.6f : 0.5f);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }
}
