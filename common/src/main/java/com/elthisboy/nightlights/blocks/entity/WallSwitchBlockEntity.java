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

    /** LinkedHashSet para que la lista no se reordene sola entre guardados. */
    private final Set<BlockPos> linkedLights = new LinkedHashSet<>();

    private int radius = -1; // -1 = usar el valor de la config
    private static final String KEY_ENERGY = "Energy";
    private static final String KEY_POWERED_LIGHTS = "PoweredLights";
    private int energy;
    private int poweredLights; // luces que prendio la ultima vez, para el gasto
    private RedstoneMode redstoneMode = RedstoneMode.FOLLOW;


    public WallSwitchBlockEntity(BlockPos pos, BlockState state) {
        this(TYPE, pos, state);
    }

    /** Para el Smart Switch, que hereda todo esto pero se registra aparte. */
    protected WallSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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


    // ── Guardado ──────────────────────────────────────────────────────────────

    protected void setChangedAndSync() {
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
        tag.putInt(KEY_ENERGY, energy);
        tag.putInt(KEY_POWERED_LIGHTS, poweredLights);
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
        energy = tag.getInt(KEY_ENERGY);
        poweredLights = tag.getInt(KEY_POWERED_LIGHTS);
    }

    // ── Energia (opcional, NightLightsConfig.requireEnergy) ───────────────────
    // El BlockEntity guarda la energia; cada loader la expone con su API
    // (IEnergyStorage en NeoForge, Team Reborn Energy en Fabric).

    public int energy() {
        return energy;
    }

    public int energyCapacity() {
        return NightLightsConfig.get().switchEnergyCapacity;
    }

    /** Recibe hasta {@code max}; devuelve cuanto entro. No guarda nada si {@code simulate}. */
    public int receiveEnergy(int max, boolean simulate) {
        if (!NightLightsConfig.get().requireEnergy || max <= 0) return 0;
        int accepted = Math.min(max, energyCapacity() - energy);
        if (accepted <= 0) return 0;
        if (!simulate) {
            energy += accepted;
            setChanged();
        }
        return accepted;
    }

    /** Para Team Reborn Energy, que deshace la transaccion fijando el valor anterior. */
    public void setEnergy(int value) {
        energy = Math.clamp(value, 0, energyCapacity());
        setChanged();
    }

    public void setPoweredLights(int count) {
        poweredLights = Math.max(0, count);
        setChanged();
    }

    /**
     * Cobra un segundo de luz. Devuelve false si no alcanza: el interruptor
     * tiene que apagarse.
     */
    public boolean payOneSecond() {
        int cost = Math.max(1, poweredLights) * NightLightsConfig.get().energyPerLight * 20;
        if (energy < cost) {
            energy = 0;
            setChanged();
            return false;
        }
        energy -= cost;
        setChanged();
        return true;
    }

    /** Sin energia no se puede prender (solo cuenta con requireEnergy). */
    public boolean canTurnOn() {
        return !NightLightsConfig.get().requireEnergy || energy > 0;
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
