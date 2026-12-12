package com.elthisboy.nightlights.compat.cc;

import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Periferico de CC:Tweaked (opcional) para el interruptor y el interruptor
 * inteligente. Solo se carga cuando CC:Tweaked esta instalado.
 *
 * <pre>
 * local s = peripheral.find("nightlights_switch")
 * s.setOn(true)           -- prende sus luces
 * s.toggle()              -- devuelve el estado nuevo
 * s.setChannel(3)         -- 0 = sin canal, 1-8
 * s.setRange(12)          -- 1-32 bloques
 * </pre>
 */
public final class WallSwitchPeripheral implements IPeripheral {

    private final WallSwitchBlockEntity be;

    public WallSwitchPeripheral(WallSwitchBlockEntity be) {
        this.be = be;
    }

    @Override
    public String getType() {
        return "nightlights_switch";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof WallSwitchPeripheral p && p.be == be;
    }

    @Override
    public Object getTarget() {
        return be;
    }

    private BlockState state() throws LuaException {
        if (be.isRemoved() || !(be.getLevel() instanceof ServerLevel)) throw new LuaException("Switch is gone");
        return be.getBlockState();
    }

    @LuaFunction(mainThread = true)
    public boolean isOn() throws LuaException {
        return state().getValue(WallSwitch.ACTIVATED);
    }

    @LuaFunction(mainThread = true)
    public void setOn(boolean on) throws LuaException {
        BlockState state = state();
        if (on && !WallSwitch.hasPower(be.getLevel(), be.getBlockPos())) throw new LuaException("No energy");
        if (state.getValue(WallSwitch.ACTIVATED) != on && state.getBlock() instanceof WallSwitch sw) {
            sw.switchTo((ServerLevel) be.getLevel(), be.getBlockPos(), state, on);
        }
    }

    @LuaFunction(mainThread = true)
    public boolean toggle() throws LuaException {
        boolean on = !isOn();
        setOn(on);
        return on;
    }

    @LuaFunction(mainThread = true)
    public int getChannel() throws LuaException {
        return state().getValue(WallSwitch.CHANNEL);
    }

    @LuaFunction(mainThread = true)
    public void setChannel(int channel) throws LuaException {
        if (channel < 0 || channel > 8) throw new LuaException("Channel must be 0-8");
        be.getLevel().setBlock(be.getBlockPos(), state().setValue(WallSwitch.CHANNEL, channel), 3);
    }

    @LuaFunction(mainThread = true)
    public int getRange() throws LuaException {
        state();
        return be.radius();
    }

    @LuaFunction(mainThread = true)
    public void setRange(int range) throws LuaException {
        state();
        if (range < 1 || range > 32) throw new LuaException("Range must be 1-32");
        be.setRadius(range);
    }

    @LuaFunction(mainThread = true)
    public int getEnergy() throws LuaException {
        state();
        return be.energy();
    }

    @LuaFunction(mainThread = true)
    public int getWiredCount() throws LuaException {
        state();
        return be.linkedLights().size();
    }
}
