package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.config.NightLightsConfig;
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
 * Luz de emergencia — se enciende sola cuando hay mobs hostiles a menos de 16
 * bloques. Usa randomTick para detectar, y solo mientras AUTO=true.
 *
 * Shift+Click alterna entre automatico y manual.
 * En manual, el click normal la enciende/apaga como cualquier luz.
 *
 * Hereda de AbstractNightLight, asi que tiene CHANNEL como el resto de las luces.
 */
public class EmergencyLight extends AbstractNightLight {
    public static final MapCodec<EmergencyLight> CODEC = Mc.blockCodec(EmergencyLight::new);

    /** true = automatico (detecta mobs), false = manual */
    public static final BooleanProperty AUTO = BooleanProperty.create("auto");


    private static final VoxelShape SHAPE_UP    = Block.box(3.0, 0.0, 3.0, 13.0,  4.0, 13.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(3.0,12.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(3.0, 3.0,12.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(3.0, 3.0, 0.0, 13.0, 13.0,  4.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(12.0,3.0, 3.0, 16.0, 13.0, 13.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 3.0, 3.0,  4.0, 13.0, 13.0);

    public EmergencyLight(Properties settings) {
        super(settings, 15);
        registerDefaultState(getStateDefinition().any()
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

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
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
                // Shift+click: alternar modo automatico / manual
                boolean newAuto = !state.getValue(AUTO);
                level.setBlock(pos, state.setValue(AUTO, newAuto), 3);
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(newAuto
                    ? "block.nightlights.emergency_light.mode_auto"
                    : "block.nightlights.emergency_light.mode_manual"));
            } else if (!state.getValue(AUTO)) {
                // Click en modo manual: toggle normal
                level.setBlock(pos, state.cycle(ACTIVATED), 3);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Solo tickea (y por lo tanto solo busca mobs) en modo AUTO. */
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AUTO);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AUTO)) {
            AABB box = new AABB(pos).inflate(NightLightsConfig.get().emergencyLightRadius);
            List<Monster> hostiles = level.getEntitiesOfClass(Monster.class, box, e -> true);
            boolean shouldBeActive = !hostiles.isEmpty();
            if (shouldBeActive != state.getValue(ACTIVATED)) {
                level.setBlock(pos, state.setValue(ACTIVATED, shouldBeActive), 3);
            }
        }
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() { return CODEC; }

    /** Pegada a la cara donde hiciste click: el apoyo es esa misma cara. */
    @org.jetbrains.annotations.Nullable @Override
    protected Direction supportDirection(BlockState state) {
        return com.elthisboy.nightlights.blocks.Placement.CLICKED_FACE.support(state.getValue(FACING));
    }
}
