package com.elthisboy.nightlights.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Lo que el Smart Switch tiene de mas que un Wall Switch normal.
 *
 * Dos cosas: enciende sus luces de a una en vez de todas juntas, y se acciona
 * solo a una hora del dia. Todo lo demas (luces cableadas, alcance, canal,
 * redstone) lo hereda tal cual.
 */
public class SmartWallSwitchBlockEntity extends WallSwitchBlockEntity {

    /** El loader lo completa al registrar. */
    public static BlockEntityType<SmartWallSwitchBlockEntity> TYPE;

    private static final String KEY_SEQUENCE = "SequenceDelay";
    private static final String KEY_ON_AT    = "OnAt";
    private static final String KEY_OFF_AT   = "OffAt";

    /** Ticks entre luz y luz al encender en secuencia. 0 = todas juntas. */
    private int sequenceDelay = 0;

    private TimeOfDay onAt  = TimeOfDay.NEVER;
    private TimeOfDay offAt = TimeOfDay.NEVER;

    // Estado del encendido en curso. No se guarda: si el mundo se descarga a
    // mitad de la secuencia, las que faltaban simplemente no cambian.
    private List<BlockPos> pending = List.of();
    private int pendingIndex;
    private int ticksToNext;
    private boolean pendingActivate;

    /** Ultimo momento del dia visto, para saber que franja acaba de pasar. */
    private long lastDayTime = -1;

    public SmartWallSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    // ── Ajustes ───────────────────────────────────────────────────────────────

    public int sequenceDelay() {
        return sequenceDelay;
    }

    public void setSequenceDelay(int ticks) {
        this.sequenceDelay = Math.clamp(ticks, 0, 40);
        setChangedAndSync();
    }

    public TimeOfDay onAt()  { return onAt; }
    public TimeOfDay offAt() { return offAt; }

    public void setSchedule(TimeOfDay on, TimeOfDay off) {
        this.onAt = on;
        this.offAt = off;
        setChangedAndSync();
    }

    public boolean hasSchedule() {
        return onAt.isSet() || offAt.isSet();
    }

    // ── Temporizador ──────────────────────────────────────────────────────────

    /**
     * Que corresponde hacer segun la hora: TRUE encender, FALSE apagar, null
     * nada.
     *
     * Mira la franja que va desde la ultima vez que se consulto hasta ahora, en
     * vez de comparar con un tick exacto. Asi tambien dispara cuando el jugador
     * duerme y el reloj pega un salto, o cuando el chunk estuvo un rato
     * descargado.
     */
    @Nullable
    public Boolean dueAction(long dayTime) {
        long now = Math.floorMod(dayTime, 24000L);

        // Primera consulta: solo tomar referencia, sin disparar nada
        if (lastDayTime < 0) {
            lastDayTime = now;
            return null;
        }

        long previous = lastDayTime;
        lastDayTime = now;
        if (previous == now) return null;

        if (onAt.isSet()  && crossed(previous, now, onAt.ticks()))  return Boolean.TRUE;
        if (offAt.isSet() && crossed(previous, now, offAt.ticks())) return Boolean.FALSE;
        return null;
    }

    /** Si el momento cae dentro de la franja (previous, now], dando la vuelta al dia. */
    private static boolean crossed(long previous, long now, long target) {
        return previous < now
                ? target > previous && target <= now
                : target > previous || target <= now;
    }

    // ── Encendido en secuencia ────────────────────────────────────────────────

    /**
     * Arranca una secuencia: las luces se van encendiendo de a una en el orden
     * en que llegan, no todas de golpe.
     *
     * Devuelve false si no hay secuencia configurada, para que quien llame
     * accione todo junto como siempre.
     */
    public boolean startSequence(List<BlockPos> lights, boolean activate) {
        if (sequenceDelay <= 0 || lights.isEmpty()) return false;
        pending = List.copyOf(lights);
        pendingIndex = 0;
        ticksToNext = 0;
        pendingActivate = activate;
        return true;
    }

    public boolean hasPendingSequence() {
        return pendingIndex < pending.size();
    }

    /** Un paso de la secuencia. Lo llama el ticker del bloque. */
    public void tickSequence(BiConsumer<BlockPos, Boolean> apply) {
        if (!hasPendingSequence()) return;
        if (ticksToNext-- > 0) return;

        apply.accept(pending.get(pendingIndex++), pendingActivate);
        ticksToNext = sequenceDelay;

        if (!hasPendingSequence()) {
            pending = List.of();
        }
    }

    // ── Guardado ──────────────────────────────────────────────────────────────

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(KEY_SEQUENCE, sequenceDelay);
        tag.putString(KEY_ON_AT, onAt.id());
        tag.putString(KEY_OFF_AT, offAt.id());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        sequenceDelay = tag.getInt(KEY_SEQUENCE);
        onAt  = TimeOfDay.byId(tag.getString(KEY_ON_AT));
        offAt = TimeOfDay.byId(tag.getString(KEY_OFF_AT));
    }
}
