package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.sound.ModSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * El Wall Switch con reloj.
 *
 * Hace todo lo que hace uno normal (canal, alcance, cable, redstone, grupo) y
 * suma dos cosas que necesitan que el bloque tickee: encender sus luces de a
 * una en vez de todas juntas, y accionarse solo a una hora del dia.
 *
 * Por eso es una clase aparte y no una opcion del switch comun: un switch
 * normal no tickea nunca, y son muchos mas.
 */
public class SmartWallSwitch extends WallSwitch {

    public static final MapCodec<SmartWallSwitch> CODEC = Mc.blockCodec(SmartWallSwitch::new);

    /**
     * Nace celeste, no blanco.
     *
     * Comparte modelo y textura con el Wall Switch comun a proposito: son el
     * mismo aparato con mas electronica adentro, y el color es lo que los
     * separa. Sin un color de fabrica se verian iguales, asi que arranca
     * celeste y de ahi se tiñe de cualquiera de los 16.
     */
    public static final net.minecraft.world.item.DyeColor DEFAULT_COLOR =
            net.minecraft.world.item.DyeColor.LIGHT_BLUE;

    public SmartWallSwitch(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(DyeableNightLightBlock.COLOR, DEFAULT_COLOR));
    }

    /** Solo se tiñe la placa: la palanca no lleva tintindex en el modelo. */
    @Override
    protected void createBlockStateDefinition(
            net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DyeableNightLightBlock.COLOR);
    }

    /**
     * Click con un tinte lo pinta en vez de accionarlo.
     *
     * useItemOn corre antes que useWithoutItem, asi que el click sin tinte
     * sigue prendiendo y apagando como siempre.
     */
    @Override
    public net.minecraft.world.InteractionResult useItemOn(
            net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        return DyeableNightLightBlock.tryDye(stack, state, level, pos, player);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
        BlockState placed = super.getStateForPlacement(ctx);
        return placed == null ? null : placed.setValue(DyeableNightLightBlock.COLOR, DEFAULT_COLOR);
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmartWallSwitchBlockEntity(pos, state);
    }

    /**
     * Tickea solo en el servidor, y solo hace trabajo cuando hay algo que hacer:
     * una secuencia a medio terminar o un horario configurado.
     */
    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;

        return (lvl, pos, st, be) -> {
            if (!(be instanceof SmartWallSwitchBlockEntity smart)) return;
            if (!(lvl instanceof ServerLevel server)) return;
            tickEnergy(server, pos, st, smart);

            if (smart.hasPendingSequence()) {
                smart.tickSequence((target, on) -> apply(server, target, on, ANY_CHANNEL));
            }

            // El reloj se mira una vez por segundo: la franja que compara el
            // BlockEntity cubre lo que paso en el medio, asi que no se pierde
            // ningun horario por no mirar cada tick.
            if (smart.hasSchedule() && server.getGameTime() % 20 == 0) {
                Boolean action = smart.dueAction(server.getServer().overworld().getDayTime());
                if (action != null) {
                    fire(server, pos, st, action);
                }
            }
        };
    }

    /** Acciona el switch como si alguien lo hubiera tocado. */
    private void fire(ServerLevel level, BlockPos pos, BlockState state, boolean on) {
        if (state.getValue(ACTIVATED) == on) return;
        if (on && !hasPower(level, pos)) return;

        level.setBlock(pos, state.setValue(ACTIVATED, on), 3);
        level.playSound(null, pos, on ? ModSounds.switchOn : ModSounds.switchOff,
                SoundSource.BLOCKS, 0.7F, 1.0F);
        propagate(level, pos, on);
        // Un horario mueve el circuito entero, igual que si alguien lo tocara
        mirrorToGroup(level, pos, state.getValue(CHANNEL), on);
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() { return CODEC; }
}
