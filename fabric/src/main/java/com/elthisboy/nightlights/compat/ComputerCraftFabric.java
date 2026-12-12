package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.compat.cc.WallSwitchPeripheral;
import dan200.computercraft.api.peripheral.PeripheralLookup;

/** Registra el periferico de los interruptores. Solo se llama con CC:Tweaked instalado. */
public final class ComputerCraftFabric {
    private ComputerCraftFabric() {}

    public static void register() {
        PeripheralLookup.get().registerForBlockEntity((be, side) -> new WallSwitchPeripheral(be), WallSwitchBlockEntity.TYPE);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> new WallSwitchPeripheral(be), SmartWallSwitchBlockEntity.TYPE);
    }
}
