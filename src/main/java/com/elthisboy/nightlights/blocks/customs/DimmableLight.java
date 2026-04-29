package com.elthisboy.nightlights.blocks.customs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Dimmable Light — Panel light with 3 brightness levels.
 *   Level 0 = off
 *   Level 1 = dim   (light 5)
 *   Level 2 = medium (light 10)
 *   Level 3 = max    (light 15)
 * Click: cycle up 0→1→2→3→0.  Shift+Click: turn off immediately.
 * Recipe: QQQ / GRG  (Q=Quartz Block, G=Glowstone Dust, R=Redstone)
 */
public class DimmableLight extends AbstractNightLight {
    public static final MapCodec<DimmableLight> CODEC = simpleCodec(DimmableLight::new);

    /** 0=off, 1=dim(5), 2=medium(10), 3=max(15) */
    public static final IntegerProperty LIGHT_LEVEL = IntegerProperty.create("light_level", 0, 3);

    private static final int[] LUMINANCE = {0, 5, 10, 15};

    private static final VoxelShape SHAPE_UP    = Block.box(1.0, 0.0, 1.0, 15.0,  3.0, 15.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(1.0,13.0, 1.0, 15.0, 16.0, 15.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(1.0, 1.0,13.0, 15.0, 15.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(1.0, 1.0, 0.0, 15.0, 15.0,  3.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(13.0,1.0, 1.0, 16.0, 15.0, 15.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 1.0, 1.0,  3.0, 15.0, 15.0);

    public DimmableLight(Properties properties) {
        // Pass 0 as placeholder — we override lightLevel via the LIGHT_LEVEL property below
        super(properties.lightLevel(state -> {
            // ACTIVATED is irrelevant here; use LIGHT_LEVEL
            if (!state.hasProperty(LIGHT_LEVEL)) return 0;
            return LUMINANCE[state.getValue(LIGHT_LEVEL)];
        }), 0);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(LIGHT_LEVEL, 0)
                .setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        // Include parent properties + LIGHT_LEVEL
        builder.add(FACING, ACTIVATED, WATERLOGGED, CHANNEL, LIGHT_LEVEL);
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
        return switch (state.getValue(FACING)) {
            case DOWN  -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;
            case EAST  -> SHAPE_EAST;
            default    -> SHAPE_UP;
        };
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult result) {
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                level.setBlock(pos, state.setValue(LIGHT_LEVEL, 0).setValue(ACTIVATED, false), 3);
                player.displayClientMessage(
                        Component.translatable("block.nightlights.dimmable_light.off"), true);
            } else {
                int next = (state.getValue(LIGHT_LEVEL) + 1) % 4;
                level.setBlock(pos, state.setValue(LIGHT_LEVEL, next).setValue(ACTIVATED, next > 0), 3);
                String[] keys = {
                    "block.nightlights.dimmable_light.level_0",
                    "block.nightlights.dimmable_light.level_1",
                    "block.nightlights.dimmable_light.level_2",
                    "block.nightlights.dimmable_light.level_3"
                };
                player.displayClientMessage(Component.translatable(keys[next]), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        int newLevel = activate ? 3 : 0;
        boolean currentlyOff = state.getValue(LIGHT_LEVEL) == 0;
        if (currentlyOff != !activate) {
            level.setBlock(pos, state.setValue(LIGHT_LEVEL, newLevel).setValue(ACTIVATED, activate), 3);
        }
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
