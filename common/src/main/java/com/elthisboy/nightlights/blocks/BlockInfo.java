package com.elthisboy.nightlights.blocks;

import com.elthisboy.nightlights.blocks.custom.AbstractCandleLight;
import com.elthisboy.nightlights.blocks.custom.AbstractNightLight;
import com.elthisboy.nightlights.blocks.custom.DimmableLight;
import com.elthisboy.nightlights.blocks.custom.LightSensor;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.SwitchNetwork;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Que decir de un bloque del mod cuando lo apuntas.
 *
 * Es la unica fuente: la usa el recuadro que dibuja el propio mod y la reusan
 * los plugins de Jade y The One Probe, asi que los tres muestran lo mismo sin
 * repetir la logica tres veces.
 */
public final class BlockInfo {

    private BlockInfo() {}

    /** Vacio si el bloque no es del mod o no tiene nada interesante que decir. */
    public static List<Component> lines(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof WallSwitch) {
            return wallSwitch(level, pos, state);
        }
        if (state.getBlock() instanceof ToggleableBlock) {
            return light(level, pos, state);
        }
        return List.of();
    }

    // ── Wall switch ───────────────────────────────────────────────────────────

    private static List<Component> wallSwitch(Level level, BlockPos pos, BlockState state) {
        List<Component> lines = new ArrayList<>();

        boolean on = state.hasProperty(WallSwitch.ACTIVATED) && state.getValue(WallSwitch.ACTIVATED);
        lines.add(onOff(on));

        int channel = state.hasProperty(WallSwitch.CHANNEL) ? state.getValue(WallSwitch.CHANNEL) : 0;
        lines.add(channel == 0
                ? key("no_circuit").withStyle(ChatFormatting.GRAY)
                : key("circuit", channel).withStyle(ChatFormatting.AQUA));

        if (level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be) {
            int wired = be.linkedLights().size();
            lines.add(wired > 0
                    ? key("wired_count", wired).withStyle(ChatFormatting.AQUA)
                    : key("range", be.radius()).withStyle(ChatFormatting.GRAY));
            if (be instanceof com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity smart) {
                if (smart.sequenceDelay() > 0) {
                    lines.add(key("sequence", String.format("%.2f", smart.sequenceDelay() / 20.0f))
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                }
                if (smart.onAt().isSet()) {
                    lines.add(key("on_at", Component.translatable(smart.onAt().translationKey()))
                            .withStyle(ChatFormatting.GOLD));
                }
                if (smart.offAt().isSet()) {
                    lines.add(key("off_at", Component.translatable(smart.offAt().translationKey()))
                            .withStyle(ChatFormatting.GOLD));
                }
            }
            lines.add(Component.translatable(be.redstoneMode().translationKey())
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        return lines;
    }

    // ── Luces ─────────────────────────────────────────────────────────────────

    private static List<Component> light(Level level, BlockPos pos, BlockState state) {
        List<Component> lines = new ArrayList<>();

        // El dimmable no tiene ACTIVATED: su estado es el nivel de brillo
        if (state.hasProperty(DimmableLight.LIGHT_LEVEL)) {
            int step = state.getValue(DimmableLight.LIGHT_LEVEL);
            lines.add(key("brightness", step, 3).withStyle(step > 0 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
        } else if (state.hasProperty(AbstractNightLight.ACTIVATED)) {
            lines.add(onOff(state.getValue(AbstractNightLight.ACTIVATED)));
        }

        // Las velas no responden a controles, asi que el resto no aplica
        if (state.getBlock() instanceof AbstractCandleLight) {
            lines.add(key("hand_lit").withStyle(ChatFormatting.GRAY));
            return lines;
        }

        if (state.hasProperty(AbstractNightLight.CHANNEL)) {
            int channel = state.getValue(AbstractNightLight.CHANNEL);
            lines.add(channel == 0
                    ? key("no_circuit").withStyle(ChatFormatting.GRAY)
                    : key("circuit", channel).withStyle(ChatFormatting.AQUA));
        }

        int wired = SwitchNetwork.wiredToCount(level, pos);
        if (wired > 0) {
            lines.add(key("wired_to", wired).withStyle(ChatFormatting.AQUA));
        }

        if (state.getBlock() instanceof LightSensor && state.hasProperty(LightSensor.DARK_MODE)) {
            lines.add(Component.translatable(state.getValue(LightSensor.DARK_MODE)
                    ? "block.nightlights.light_sensor.mode_dark"
                    : "block.nightlights.light_sensor.mode_night").withStyle(ChatFormatting.DARK_GRAY));
        }

        return lines;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static Component onOff(boolean on) {
        return key(on ? "on" : "off").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private static net.minecraft.network.chat.MutableComponent key(String name, Object... args) {
        return Component.translatable("info.nightlights." + name, args);
    }
}
