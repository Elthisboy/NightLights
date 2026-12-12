package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.sound.ModSounds;
import com.elthisboy.nightlights.blocks.entity.SwitchNetwork;
import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.network.ClientHooks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class WallSwitch extends Block implements SimpleWaterloggedBlock, ToggleableBlockSwitch, EntityBlock {
    public static final MapCodec<WallSwitch> CODEC = Mc.blockCodec(WallSwitch::new);
    public static final EnumProperty<Direction> FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty   POWERED     = BooleanProperty.create("powered");
    // Channel 0 = controls ALL lights regardless of their channel
    // Channel 1-8 = controls only lights on the same channel
    public static final IntegerProperty CHANNEL = IntegerProperty.create("channel", 0, 8);

    private static final VoxelShape SHAPE_UP    = Block.box(5.0, 0.0, 5.0, 11.0,  5.0, 11.0);
    private static final VoxelShape SHAPE_DOWN  = Block.box(5.0,11.0, 5.0, 11.0, 16.0, 11.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(5.0, 5.0,11.0, 11.0, 11.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(5.0, 5.0, 0.0, 11.0, 11.0,  5.0);
    private static final VoxelShape SHAPE_WEST  = Block.box(11.0,5.0, 5.0, 16.0, 11.0, 11.0);
    private static final VoxelShape SHAPE_EAST  = Block.box(0.0, 5.0, 5.0,  5.0, 11.0, 11.0);

    public WallSwitch(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? 1 : 0));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(POWERED, false)
                .setValue(CHANNEL, 0)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, POWERED, CHANNEL);
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Mc.waterSource() : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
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

        // Agachado abre la pantalla de configuracion. Solo en el cliente: la
        // pantalla se pide por ClientHooks, que en un servidor dedicado es un
        // no-op y no carga ninguna clase de render.
        if (player.isShiftKeyDown()) {
            if (level.isClientSide()) {
                ClientHooks.openWallSwitchScreen.accept(pos.immutable());
            }
            return InteractionResult.SUCCESS;
        }

        // Click normal: prende o apaga, propaga y arrastra a su grupo
        if (level instanceof ServerLevel serverLevel) {
            boolean on = !state.getValue(ACTIVATED);
            if (on && !hasPower(level, pos)) {
                player.displayClientMessage(net.minecraft.network.chat.Component
                        .translatable("block.nightlights.wall_switch.no_energy"), true);
                return InteractionResult.SUCCESS;
            }
            switchTo(serverLevel, pos, state, on);
        }
        return InteractionResult.SUCCESS;
    }

    /** Con requireEnergy, solo prende si su BlockEntity tiene energia. */
    public static boolean hasPower(Level level, BlockPos pos) {
        return !(level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be) || be.canTurnOn();
    }

    /**
     * Gasto de energia, una vez por segundo: si no alcanza, el interruptor se
     * apaga con sus luces. Lo llaman el ticker de este bloque y el del inteligente.
     */
    void tickEnergy(ServerLevel level, BlockPos pos, BlockState state, WallSwitchBlockEntity be) {
        if (!NightLightsConfig.get().requireEnergy || !state.getValue(ACTIVATED)) return;
        if (level.getGameTime() % 20 != 0) return;
        if (!be.payOneSecond()) {
            switchTo(level, pos, state, false);
        }
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (lvl, pos, st, be) -> {
            if (lvl instanceof ServerLevel server && be instanceof WallSwitchBlockEntity sw) {
                tickEnergy(server, pos, st, sw);
            }
        };
    }

    /**
     * Prende o apaga el switch como un click: sonido, sus luces y su circuito.
     * Lo usan el click y los perifericos (CC:Tweaked).
     */
    public void switchTo(ServerLevel level, BlockPos pos, BlockState state, boolean on) {
        level.setBlock(pos, state.setValue(ACTIVATED, on), 3);
        level.playSound(null, pos, on ? ModSounds.switchOn : ModSounds.switchOff,
                SoundSource.BLOCKS, 0.7F, 1.0F);
        propagate(level, pos, on);
        mirrorToGroup(level, pos, state.getValue(CHANNEL), on);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block sourceBlock,
            @org.jetbrains.annotations.Nullable net.minecraft.world.level.redstone.Orientation orientation, boolean notify) {
        if (level instanceof ServerLevel serverLevel) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, powered), 3);

                // El modo de redstone decide que hacer con la senal
                var mode = level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be
                        ? be.redstoneMode()
                        : com.elthisboy.nightlights.blocks.entity.RedstoneMode.FOLLOW;
                boolean target = mode.apply(powered, state.getValue(ACTIVATED));

                if (target && !hasPower(level, pos)) target = false;
                if (target != state.getValue(ACTIVATED)) {
                    level.setBlock(pos, level.getBlockState(pos).setValue(ACTIVATED, target), 3);
                    propagate(serverLevel, pos, target);
                    mirrorToGroup(serverLevel, pos, state.getValue(CHANNEL), target);
                }
            }
        }
    }

    /**
     * Enciende o apaga las luces que controla este switch.
     *
     * Si tiene luces conectadas con el cable trabaja solo sobre esa lista, que
     * es una consulta directa en vez de un barrido. Si no tiene ninguna cae al
     * cubo por radio, asi que un switch recien puesto ya hace algo.
     */
    void propagate(ServerLevel level, BlockPos switchPos, boolean activate) {
        WallSwitchBlockEntity be = level.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity w ? w : null;

        int channel = level.getBlockState(switchPos).hasProperty(CHANNEL)
                ? level.getBlockState(switchPos).getValue(CHANNEL) : 0;

        // El cable manda sobre el canal.
        //
        // Si el switch tiene luces cableadas, acciona exactamente esas y ninguna
        // mas: sin importar su canal ni la distancia. Cablear es decir "estas y
        // no otras", asi que el canal no vuelve a filtrar despues.
        if (be != null && be.hasLinks()) {
            be.pruneLinks(pos -> level.getBlockState(pos).getBlock() instanceof ToggleableBlock);
            List<BlockPos> targets = List.copyOf(be.linkedLights());

            // El Smart Switch las enciende de a una, en el orden en que se
            // cablearon, y del resto se encarga su ticker
            if (be instanceof SmartWallSwitchBlockEntity smart
                    && smart.startSequence(targets, activate)) return;

            for (BlockPos target : targets) {
                apply(level, target, activate, ANY_CHANNEL);
            }
            be.setPoweredLights(activate ? targets.size() : 0);
            return;
        }

        // Sin cable: barrido por radio, pero respetando lo que ya es de otro.
        // Una luz cableada a otro switch solo responde si comparten canal; asi
        // un switch nuevo no se roba el circuito del de al lado.
        var claimed = SwitchNetwork.claimedLights(level, switchPos, SwitchNetwork.defaultChunkRadius(level));

        int radius = be != null ? be.radius() : NightLightsConfig.get().wallSwitchRadius;
        boolean sequenced = be instanceof SmartWallSwitchBlockEntity smart && smart.sequenceDelay() > 0;

        // Solo se junta la lista si hace falta ordenarla para la secuencia; en el
        // camino normal se acciona sobre la marcha, como siempre.
        List<BlockPos> found = sequenced ? new java.util.ArrayList<>() : null;
        int count = 0;

        for (BlockPos targetPos : BlockPos.betweenClosed(
                switchPos.offset(-radius, -radius, -radius),
                switchPos.offset(radius, radius, radius))) {
            if (targetPos.equals(switchPos)) continue;
            BlockPos target = targetPos.immutable();

            var owners = claimed.get(target);
            if (owners != null && !owners.contains(channel)) continue;

            if (found == null) {
                if (apply(level, target, activate, channel)) count++;
            } else if (isTarget(level.getBlockState(target), channel)) {
                found.add(target);
            }
        }

        if (found != null) count = found.size();
        if (be != null) be.setPoweredLights(activate ? count : 0);

        if (found != null) {
            // De la mas cercana a la mas lejana: la onda sale del switch
            found.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(switchPos)));
            // Ya quedaron filtradas por canal, asi que el paso a paso no filtra de nuevo
            if (!((SmartWallSwitchBlockEntity) be).startSequence(found, activate)) {
                for (BlockPos target : found) {
                    apply(level, target, activate, ANY_CHANNEL);
                }
            }
        }
    }

    /** Pasado como canal, no filtra: la luz responde sea cual sea el suyo. */
    static final int ANY_CHANNEL = 0;

    /**
     * Aplica el cambio a una posicion, si ahi hay una luz que corresponda.
     *
     * El canal es el circuito: un switch en 1-8 solo toca luces del mismo
     * numero, y no las que quedaron en 0. El canal 0 del switch significa "sin
     * circuito" y toca cualquier luz, que es lo que hace util a un switch
     * recien puesto.
     *
     * Las luces cableadas llegan aca con {@link #ANY_CHANNEL}: el cable ya dijo
     * cuales son, el canal no las vuelve a filtrar.
     */
    static boolean apply(ServerLevel level, BlockPos pos, boolean activate, int switchChannel) {
        BlockState targetState = level.getBlockState(pos);
        if (!isTarget(targetState, switchChannel)) return false;
        ((ToggleableBlock) targetState.getBlock()).toggleState(level, pos, targetState, activate);
        return true;
    }

    /** Si ese bloque es una luz que este switch puede accionar. */
    private static boolean isTarget(BlockState state, int switchChannel) {
        if (!(state.getBlock() instanceof ToggleableBlock)) return false;
        // Las velas se prenden a mano
        if (state.getBlock() instanceof AbstractCandleLight) return false;

        if (switchChannel != ANY_CHANNEL && state.hasProperty(AbstractNightLight.CHANNEL)) {
            return state.getValue(AbstractNightLight.CHANNEL) == switchChannel;
        }
        return true;
    }

    /**
     * Arrastra al resto del grupo.
     *
     * El canal agrupa switches: los que comparten canal 1-8 se espejan, asi que
     * accionar uno mueve todos y cada uno acciona sus propias luces. Es como
     * tener el mismo circuito con varios interruptores, igual que en una casa.
     *
     * El canal 0 significa "sin grupo" y no arrastra a nadie.
     */
    static void mirrorToGroup(ServerLevel level, BlockPos origin, int channel, boolean activate) {
        if (channel == 0) return;

        SwitchNetwork.forEachSwitch(level, origin, SwitchNetwork.defaultChunkRadius(level), (pos, be) -> {
            if (pos.equals(origin)) return;
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof WallSwitch other)) return;
            if (!state.hasProperty(CHANNEL) || state.getValue(CHANNEL) != channel) return;
            if (state.getValue(ACTIVATED) == activate) return;

            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
            // Sin volver a espejar: ya estamos recorriendo todo el grupo
            other.propagate(level, pos, activate);
        });
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) {
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
                                     net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     net.minecraft.util.RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WallSwitchBlockEntity(pos, state);
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() { return CODEC; }
}
