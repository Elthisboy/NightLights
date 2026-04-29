package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class ModernLight10 extends Block implements SimpleWaterloggedBlock, ToggleableBlock {
    public static final DirectionProperty FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty   CHANNEL     = IntegerProperty.create("channel", 0, 8);
    public static final BooleanProperty   NORTH_SIDE  = BooleanProperty.create("north");
    public static final BooleanProperty   SOUTH_SIDE  = BooleanProperty.create("south");
    public static final BooleanProperty   EAST_SIDE   = BooleanProperty.create("east");
    public static final BooleanProperty   WEST_SIDE   = BooleanProperty.create("west");

    public ModernLight10(Properties p) {
        super(p.lightLevel(s -> s.getValue(ACTIVATED) ? 15 : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP).setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false).setValue(CHANNEL, 0)
                .setValue(NORTH_SIDE, false).setValue(SOUTH_SIDE, false)
                .setValue(EAST_SIDE, false).setValue(WEST_SIDE, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ACTIVATED, WATERLOGGED, CHANNEL, NORTH_SIDE, SOUTH_SIDE, EAST_SIDE, WEST_SIDE);
    }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level w = ctx.getLevel(); BlockPos p = ctx.getClickedPos();
        return this.defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, w.getFluidState(p).getType() == Fluids.WATER)
                .setValue(NORTH_SIDE, w.getBlockState(p.north()).isSolidRender(w, p.north()))
                .setValue(SOUTH_SIDE, w.getBlockState(p.south()).isSolidRender(w, p.south()))
                .setValue(EAST_SIDE,  w.getBlockState(p.east()).isSolidRender(w, p.east()))
                .setValue(WEST_SIDE,  w.getBlockState(p.west()).isSolidRender(w, p.west()));
    }
    @Override public FluidState getFluidState(BlockState s) {
        return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(s);
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext c) {
        VoxelShape shape = Shapes.empty();
        if (s.getValue(WEST_SIDE))  shape = Shapes.or(shape, Block.box(14,0,0,16,16,0));
        if (s.getValue(NORTH_SIDE)) shape = Shapes.or(shape, Block.box(0,0,0,16,2,2));
        if (s.getValue(SOUTH_SIDE)) shape = Shapes.or(shape, Block.box(0,0,14,16,2,16));
        if (s.getValue(EAST_SIDE))  shape = Shapes.or(shape, Block.box(14,0,0,16,2,16));
        return shape.isEmpty() ? Block.box(0,0,0,16,1,16) : shape;
    }
    @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                int next = (state.getValue(CHANNEL) + 1) % 9;
                level.setBlock(pos, state.setValue(CHANNEL, next), 3);
                level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.3f, 0.6f + next * 0.04f);
                player.displayClientMessage(Component.translatable(next == 0 ? "block.nightlights.channel.none" : "block.nightlights.channel.set", next), true);
            } else {
                boolean nowOn = !state.getValue(ACTIVATED);
                level.setBlock(pos, state.setValue(ACTIVATED, nowOn), 3);
                level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.3f, nowOn ? 0.6f : 0.5f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState ns, LevelAccessor w, BlockPos p, BlockPos np) {
        if (s.getValue(WATERLOGGED)) w.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(w));
        return super.updateShape(s, d, ns, w, p, np);
    }
    @Override public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.3f, activate ? 0.6f : 0.5f);
        }
    }
}
