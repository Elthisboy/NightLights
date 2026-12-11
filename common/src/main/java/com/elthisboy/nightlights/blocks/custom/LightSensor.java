package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.config.NightLightsConfig;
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
import net.minecraft.world.level.LightLayer;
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
 * Sensor de luz — controla automaticamente las luces electricas cercanas,
 * revisando cada tanto con un scheduled tick. Radio, intervalo y umbral salen
 * de la config.
 *
 * Modo NOCHE (DARK_MODE=false): enciende cuando el tiempo esta entre 13000 y 23000.
 * Modo OSCURIDAD (DARK_MODE=true): enciende cuando max(luz de cielo, luz de bloque)
 * esta por debajo del umbral, asi que tambien funciona bajo tierra.
 *
 * El barrido de las luces cercanas solo corre cuando el sensor cambia de estado,
 * no en cada tick.
 *
 * Shift+Click alterna el modo.
 *
 * Hereda de AbstractNightLight, asi que tiene CHANNEL como el resto de las luces.
 * Ignora las velas (AbstractCandleLight), que no responden a controles.
 */
public class LightSensor extends AbstractNightLight {
    public static final MapCodec<LightSensor> CODEC = Mc.blockCodec(LightSensor::new);

    /** false = modo noche (por hora), true = modo oscuridad (por nivel de luz) */
    public static final BooleanProperty DARK_MODE = BooleanProperty.create("dark_mode");

    private static final long NIGHT_START = 13000L;
    private static final long NIGHT_END   = 23000L;

    // Sin variantes por cara: siempre plano, como un daylight detector
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 3.0, 15.0);

    public LightSensor(Properties settings) {
        // Brilla suave (8) cuando esta activo, para que se vea que esta funcionando
        super(settings, 8);
        registerDefaultState(getStateDefinition().any()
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

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Con el cable en la mano el click es para cablear, no para accionar:
        // dejarlo pasar hace que lo atienda el item.
        if (com.elthisboy.nightlights.items.custom.Cable.isHolding(player)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide() && player.isShiftKeyDown()) {
            boolean newMode = !state.getValue(DARK_MODE);
            level.setBlock(pos, state.setValue(DARK_MODE, newMode), 3);
            com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(newMode
                ? "block.nightlights.light_sensor.mode_dark"
                : "block.nightlights.light_sensor.mode_night"));
            level.playSound(null, pos, SoundEvents.LEVER_CLICK,
                    SoundSource.BLOCKS, 0.3F, 0.7F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean notify) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, NightLightsConfig.get().lightSensorIntervalTicks);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean shouldActivate = shouldLightsBeOn(state, level, pos);
        if (shouldActivate != state.getValue(ACTIVATED)) {
            level.setBlock(pos, state.setValue(ACTIVATED, shouldActivate), 3);
            propagate(level, pos, shouldActivate);
        }
        // Siempre reprograma
        level.scheduleTick(pos, this, NightLightsConfig.get().lightSensorIntervalTicks);
    }

    private boolean shouldLightsBeOn(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.getValue(DARK_MODE)) {
            // Modo oscuridad: cubre tanto la noche como estar bajo tierra
            int skyLight   = level.getBrightness(LightLayer.SKY,   pos);
            int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
            return Math.max(skyLight, blockLight) < NightLightsConfig.get().lightSensorDarkThreshold;
        } else {
            // Modo noche: sigue el ciclo dia/noche
            long time = level.getDayTime() % 24000L;
            return time >= NIGHT_START && time <= NIGHT_END;
        }
    }

    private void propagate(ServerLevel level, BlockPos sensorPos, boolean activate) {
        int radius = NightLightsConfig.get().lightSensorRadius;
        for (BlockPos targetPos : BlockPos.betweenClosed(
                sensorPos.offset(-radius, -radius, -radius),
                sensorPos.offset(radius, radius, radius))) {
            if (targetPos.equals(sensorPos)) continue;
            BlockPos immutable = targetPos.immutable();
            BlockState targetState = level.getBlockState(immutable);
            // Solo luces electricas: las velas no responden a controles
            if (targetState.getBlock() instanceof AbstractNightLight
                    && !(targetState.getBlock() instanceof AbstractCandleLight)) {
                ((ToggleableBlock) targetState.getBlock()).toggleState(level, immutable, targetState, activate);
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
