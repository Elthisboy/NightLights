package com.elthisboy.nightlights.blocks.custom;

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

    public static final MapCodec<SmartWallSwitch> CODEC = simpleCodec(SmartWallSwitch::new);

    /**
     * Color con el que se dibuja, para distinguirlo del switch comun.
     *
     * Comparte modelo y textura con el Wall Switch normal, y sus caras llevan
     * tintindex: en vez de una textura propia se lo tiñe de celeste. Es
     * provisorio, hasta que tenga arte propio.
     */
    public static final int TINT = 0x8ADFFF;

    public SmartWallSwitch(Properties settings) {
        super(settings);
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

            if (smart.hasPendingSequence()) {
                smart.tickSequence((target, on) -> apply(server, target, on, ANY_CHANNEL));
            }

            // El reloj se mira una vez por segundo: la franja que compara el
            // BlockEntity cubre lo que paso en el medio, asi que no se pierde
            // ningun horario por no mirar cada tick.
            if (smart.hasSchedule() && server.getGameTime() % 20 == 0) {
                Boolean action = smart.dueAction(server.getDayTime());
                if (action != null) {
                    fire(server, pos, st, action);
                }
            }
        };
    }

    /** Acciona el switch como si alguien lo hubiera tocado. */
    private void fire(ServerLevel level, BlockPos pos, BlockState state, boolean on) {
        if (state.getValue(ACTIVATED) == on) return;

        level.setBlock(pos, state.setValue(ACTIVATED, on), 3);
        level.playSound(null, pos, on ? ModSounds.switchOn : ModSounds.switchOff,
                SoundSource.BLOCKS, 0.7F, 1.0F);
        propagate(level, pos, on);
        // Un horario mueve el circuito entero, igual que si alguien lo tocara
        mirrorToGroup(level, pos, state.getValue(CHANNEL), on);
    }

    @Override public MapCodec<? extends Block> codec() { return CODEC; }
}
