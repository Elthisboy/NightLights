package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.config.NightLightsConfig;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import team.reborn.energy.api.EnergyStorage;

/**
 * Los interruptores reciben energia de Team Reborn Energy (la de Tech Reborn y
 * casi todos los mods tecnicos de Fabric). Solo se llama con esa API instalada,
 * y solo cuenta con requireEnergy en la config.
 */
public final class EnergyFabric {
    private EnergyFabric() {}

    public static void register() {
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> new Storage(be), WallSwitchBlockEntity.TYPE);
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> new Storage(be), SmartWallSwitchBlockEntity.TYPE);
    }

    private static final class Storage extends SnapshotParticipant<Integer> implements EnergyStorage {
        private final WallSwitchBlockEntity be;

        Storage(WallSwitchBlockEntity be) {
            this.be = be;
        }

        @Override
        public long insert(long max, TransactionContext tx) {
            int amount = be.receiveEnergy((int) Math.min(max, Integer.MAX_VALUE), true);
            if (amount <= 0) return 0;
            updateSnapshots(tx);
            be.receiveEnergy(amount, false);
            return amount;
        }

        @Override public long extract(long max, TransactionContext tx) { return 0; }
        @Override public long getAmount() { return be.energy(); }
        @Override public long getCapacity() { return be.energyCapacity(); }
        @Override public boolean supportsExtraction() { return false; }
        @Override public boolean supportsInsertion() { return NightLightsConfig.get().requireEnergy; }

        @Override protected Integer createSnapshot() { return be.energy(); }
        @Override protected void readSnapshot(Integer snapshot) { be.setEnergy(snapshot); }
    }
}
