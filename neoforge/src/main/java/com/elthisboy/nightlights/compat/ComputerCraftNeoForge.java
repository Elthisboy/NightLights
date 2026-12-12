package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.blocks.ModBlock;
import com.elthisboy.nightlights.compat.cc.WallSwitchPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registra el periferico de los interruptores. Solo se llama con CC:Tweaked instalado. */
public final class ComputerCraftNeoForge {
    private ComputerCraftNeoForge() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(PeripheralCapability.get(), ModBlock.WALL_SWITCH_ENTITY.get(),
                    (be, side) -> new WallSwitchPeripheral(be));
            event.registerBlockEntity(PeripheralCapability.get(), ModBlock.SMART_WALL_SWITCH_ENTITY.get(),
                    (be, side) -> new WallSwitchPeripheral(be));
        });
    }
}
