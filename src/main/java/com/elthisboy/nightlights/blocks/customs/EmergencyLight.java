package com.elthisboy.nightlights.blocks.customs;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Emergency Light — Auto-activates when hostile mobs are within 16 blocks.
 * Uses randomTick for detection (enabled only when AUTO=true).
 * Shift+Click toggles between automatic and manual mode.
 * In manual mode, Click toggles on/off normally.
 * Recipe: IRI / IGI / IDI  (I=Iron, G=Glowstone block, R=Redstone, D=Daylight Detector)
 */
public class EmergencyLight extends AbstractNightLight {
    public static final MapCodec<EmergencyLight> CODEC = simpleCodec(EmergencyLight::new);

    /** true = automatic (detects mobs), false = manual */
    public static final BooleanProperty AUTO = BooleanProperty.create("auto");

    private static final int DETECTION_RADIUS = 16;

    private static final VoxelShape SHAPE_UP    = Block.box(3.0, 0.0, 3.0, 13.0,  4.0, 13.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(3.0,12.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(3.0, 3.0,12.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(3.0, 3.0, 0.0, 13.0, 13.0,  4.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(12.0,3.0, 3.0, 16.0, 13.0, 13.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 3.0, 3.0,  4.0, 13.0, 13.0);

    public EmergencyLight(Properties properties) {
        super(properties, 15);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(AUTO, true)
                .setValue(WATERLOGGED, false)
                .setValue(CHANNEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, AUTO, WATERLOGGED, CHANNEL);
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
                                             Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                boolean newAuto = !state.getValue(AUTO);
                level.setBlock(pos, state.setValue(AUTO, newAuto), 3);
                player.displayClientMessage(Component.translatable(
                        newAuto ? "block.nightlights.emergency_light.mode_auto"
                                : "block.nightlights.emergency_light.mode_manual"), true);
            } else if (!state.getValue(AUTO)) {
                // Manual mode: normal toggle
                boolean nowOn = !state.getValue(ACTIVATED);
                level.setBlock(pos, state.setValue(ACTIVATED, nowOn), 3);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Only tick (and detect mobs) when in AUTO mode. */
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AUTO);
    }

    /** Called by random tick — detect hostile mobs within radius. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AUTO)) {
            AABB box = new AABB(
                    pos.getX() - DETECTION_RADIUS, pos.getY() - DETECTION_RADIUS, pos.getZ() - DETECTION_RADIUS,
                    pos.getX() + DETECTION_RADIUS + 1, pos.getY() + DETECTION_RADIUS + 1, pos.getZ() + DETECTION_RADIUS + 1);
            List<Monster> hostiles = level.getEntitiesOfClass(Monster.class, box, e -> true);
            boolean shouldBeActive = !hostiles.isEmpty();
            if (shouldBeActive != state.getValue(ACTIVATED)) {
                level.setBlock(pos, state.setValue(ACTIVATED, shouldBeActive), 3);
            }
        }
    }

    /** In manual mode, don't let WallSwitch override AUTO lights either. */
    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
