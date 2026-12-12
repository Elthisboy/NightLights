package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Los interruptores reciben FE con la API de transferencia de NeoForge 21.9+
 * (solo cuenta con requireEnergy en la config).
 */
public final class EnergyNeoForge {
    private EnergyNeoForge() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlock.WALL_SWITCH_ENTITY.get(),
                    (be, side) -> new Storage(be));
            event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlock.SMART_WALL_SWITCH_ENTITY.get(),
                    (be, side) -> new Storage(be));
        });
    }

    private static final class Storage extends SnapshotJournal<Integer> implements EnergyHandler {
        private final WallSwitchBlockEntity be;

        Storage(WallSwitchBlockEntity be) {
            this.be = be;
        }

        @Override
        public int insert(int max, TransactionContext tx) {
            int amount = be.receiveEnergy(max, true);
            if (amount <= 0) return 0;
            updateSnapshots(tx);
            be.receiveEnergy(amount, false);
            return amount;
        }

        @Override public int extract(int max, TransactionContext tx) { return 0; }
        @Override public long getAmountAsLong() { return be.energy(); }
        @Override public long getCapacityAsLong() { return be.energyCapacity(); }

        @Override protected Integer createSnapshot() { return be.energy(); }
        @Override protected void revertToSnapshot(Integer snapshot) { be.setEnergy(snapshot); }
    }
}
