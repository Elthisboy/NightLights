package com.elthisboy.nightlights.blocks.entity;

import com.elthisboy.nightlights.config.NightLightsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Ajustes propios de cada Wall Switch.
 *
 * El canal sigue viviendo en el blockstate, porque el modelo lo usa. Aca va lo
 * que no cabe ahi: el alcance, como reacciona al redstone y, sobre todo, la
 * lista de luces vinculadas a mano.
 *
 * Mientras haya luces vinculadas el switch trabaja solo sobre esa lista. Si no
 * hay ninguna, cae al barrido por radio de siempre, asi que los switches que ya
 * estaban colocados siguen funcionando igual.
 */
public class WallSwitchBlockEntity extends BlockEntity {

    /** El loader lo completa al registrar. */
    public static BlockEntityType<WallSwitchBlockEntity> TYPE;

    private static final String KEY_LINKED = "LinkedLights";
    private static final String KEY_RADIUS = "Radius";
    private static final String KEY_MODE   = "RedstoneMode";
    private static final String KEY_SEQUENCE = "SequenceDelay";

    /** LinkedHashSet para que la lista no se reordene sola entre guardados. */
    private final Set<BlockPos> linkedLights = new LinkedHashSet<>();

    private int radius = -1; // -1 = usar el valor de la config
    private RedstoneMode redstoneMode = RedstoneMode.FOLLOW;

    /** Ticks entre luz y luz al encender en secuencia. 0 = todas juntas. */
    private int sequenceDelay = 0;

    // Estado del encendido en curso. No se guarda: si el mundo se descarga a
    // mitad de la secuencia, las que faltaban simplemente no cambian.
    private java.util.List<BlockPos> pending = java.util.List.of();
    private int pendingIndex;
    private int ticksToNext;
    private boolean pendingActivate;

    public WallSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    // ── Luces vinculadas ──────────────────────────────────────────────────────

    public Set<BlockPos> linkedLights() {
        return linkedLights;
    }

    public boolean hasLinks() {
        return !linkedLights.isEmpty();
    }

    /** Vincula o desvincula. Devuelve true si quedo vinculada. */
    public boolean toggleLink(BlockPos pos) {
        BlockPos key = pos.immutable();
        boolean added = linkedLights.add(key);
        if (!added) {
            linkedLights.remove(key);
        }
        setChangedAndSync();
        return added;
    }

    public boolean isLinked(BlockPos pos) {
        return linkedLights.contains(pos.immutable());
    }

    public void clearLinks() {
        linkedLights.clear();
        setChangedAndSync();
    }

    /** Saca de la lista las posiciones donde ya no hay una luz. */
    public void pruneLinks(java.util.function.Predicate<BlockPos> stillValid) {
        if (linkedLights.removeIf(pos -> !stillValid.test(pos))) {
            setChangedAndSync();
        }
    }

    // ── Ajustes ───────────────────────────────────────────────────────────────

    /** Alcance efectivo: el propio si se configuro, si no el de la config. */
    public int radius() {
        return radius >= 0 ? radius : NightLightsConfig.get().wallSwitchRadius;
    }

    public boolean hasOwnRadius() {
        return radius >= 0;
    }

    public void setRadius(int value) {
        this.radius = Math.clamp(value, 1, 32);
        setChangedAndSync();
    }

    public RedstoneMode redstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode mode) {
        this.redstoneMode = mode;
        setChangedAndSync();
    }

    public int sequenceDelay() {
        return sequenceDelay;
    }

    public void setSequenceDelay(int ticks) {
        this.sequenceDelay = Math.clamp(ticks, 0, 40);
        setChangedAndSync();
    }

    // ── Encendido en secuencia ────────────────────────────────────────────────

    /**
     * Arranca una secuencia: las luces se van encendiendo de a una en el orden
     * en que se cablearon, no todas de golpe.
     *
     * Devuelve false si no hay secuencia configurada, para que quien llame
     * accione todo junto como siempre.
     */
    public boolean startSequence(java.util.List<BlockPos> lights, boolean activate) {
        if (sequenceDelay <= 0 || lights.isEmpty()) return false;
        pending = java.util.List.copyOf(lights);
        pendingIndex = 0;
        ticksToNext = 0;
        pendingActivate = activate;
        return true;
    }

    public boolean hasPendingSequence() {
        return pendingIndex < pending.size();
    }

    /** Un paso de la secuencia. Lo llama el ticker del bloque. */
    public void tickSequence(java.util.function.BiConsumer<BlockPos, Boolean> apply) {
        if (!hasPendingSequence()) return;
        if (ticksToNext-- > 0) return;

        apply.accept(pending.get(pendingIndex++), pendingActivate);
        ticksToNext = sequenceDelay;

        if (!hasPendingSequence()) {
            pending = java.util.List.of();
        }
    }

    // ── Guardado ──────────────────────────────────────────────────────────────

    private void setChangedAndSync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        long[] packed = linkedLights.stream().mapToLong(BlockPos::asLong).toArray();
        tag.put(KEY_LINKED, new LongArrayTag(packed));
        tag.putInt(KEY_RADIUS, radius);
        tag.putString(KEY_MODE, redstoneMode.id());
        tag.putInt(KEY_SEQUENCE, sequenceDelay);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        linkedLights.clear();
        for (long packed : tag.getLongArray(KEY_LINKED)) {
            linkedLights.add(BlockPos.of(packed));
        }
        radius = tag.contains(KEY_RADIUS, Tag.TAG_INT) ? tag.getInt(KEY_RADIUS) : -1;
        redstoneMode = RedstoneMode.byId(tag.getString(KEY_MODE));
        sequenceDelay = tag.getInt(KEY_SEQUENCE);
    }

    // ── Sincronizacion con el cliente ─────────────────────────────────────────
    // La pantalla de configuracion lee estos datos directamente del BlockEntity,
    // asi que tienen que llegar al cliente sin pedirlos.

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
