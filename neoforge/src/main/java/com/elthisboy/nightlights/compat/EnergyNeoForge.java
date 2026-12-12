package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.config.NightLightsConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Los interruptores reciben FE (solo cuenta con requireEnergy en la config). */
public final class EnergyNeoForge {
    private EnergyNeoForge() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlock.WALL_SWITCH_ENTITY.get(),
                    (be, side) -> new Storage(be));
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlock.SMART_WALL_SWITCH_ENTITY.get(),
                    (be, side) -> new Storage(be));
        });
    }

    private record Storage(WallSwitchBlockEntity be) implements IEnergyStorage {
        @Override public int receiveEnergy(int max, boolean simulate) { return be.receiveEnergy(max, simulate); }
        @Override public int extractEnergy(int max, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return be.energy(); }
        @Override public int getMaxEnergyStored() { return be.energyCapacity(); }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return NightLightsConfig.get().requireEnergy; }
    }
}
