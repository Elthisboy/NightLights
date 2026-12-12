package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.config.NightLightsConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.elthisboy.nightlights.compat.CompatScreen;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.IntSupplier;

/**
 * Pantalla de ajustes del mod, sin dependencias.
 *
 * La abren Mod Menu en Fabric y la lista de mods en NeoForge. Edita la misma
 * config que nightlights.json y la guarda al salir con "Listo". En un servidor
 * vale la config del servidor: esta pantalla cambia la del cliente o la del
 * mundo en un jugador.
 */
public class ConfigScreen extends CompatScreen {

    private static final int ROW_H = 24;
    private static final int W = 310;

    @Nullable
    private final Screen parent;
    private final NightLightsConfig cfg = NightLightsConfig.get();

    public ConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("config.nightlights.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int half = (W - 10) / 2;
        int y = 40;

        slider(x, y, half, "wall_switch_radius", 1, 32, () -> cfg.wallSwitchRadius, v -> cfg.wallSwitchRadius = v);
        slider(x + half + 10, y, half, "control_radius", 1, 32, () -> cfg.controlRadius, v -> cfg.controlRadius = v);
        y += ROW_H;
        slider(x, y, half, "light_sensor_radius", 1, 32, () -> cfg.lightSensorRadius, v -> cfg.lightSensorRadius = v);
        slider(x + half + 10, y, half, "light_sensor_threshold", 0, 15,
                () -> cfg.lightSensorDarkThreshold, v -> cfg.lightSensorDarkThreshold = v);
        y += ROW_H;
        slider(x, y, half, "light_sensor_interval", 5, 200,
                () -> cfg.lightSensorIntervalTicks, v -> cfg.lightSensorIntervalTicks = v);
        slider(x + half + 10, y, half, "emergency_radius", 1, 64,
                () -> cfg.emergencyLightRadius, v -> cfg.emergencyLightRadius = v);
        y += ROW_H + 6;

        toggle(x, y, half, "lantern_fallback", cfg.lanternBlockFallback, v -> cfg.lanternBlockFallback = v);
        toggle(x + half + 10, y, half, "block_info", cfg.showBlockInfo, v -> cfg.showBlockInfo = v);
        y += ROW_H;
        toggle(x, y, half, "join_message", cfg.showJoinMessage, v -> cfg.showJoinMessage = v);
        toggle(x + half + 10, y, half, "require_energy", cfg.requireEnergy, v -> cfg.requireEnergy = v);
        y += ROW_H;
        slider(x, y, half, "energy_per_light", 1, 100, () -> cfg.energyPerLight, v -> cfg.energyPerLight = v);

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds((width - 200) / 2, height - 28, 200, 20).build());
    }

    private void toggle(int x, int y, int w, String key, boolean value, Consumer<Boolean> set) {
        addRenderableWidget(CycleButton.onOffBuilder(value)
                .withTooltip(v -> net.minecraft.client.gui.components.Tooltip.create(
                        Component.translatable("config.nightlights." + key + ".tooltip")))
                .create(x, y, w, 20, Component.translatable("config.nightlights." + key), (b, v) -> set.accept(v)));
    }

    private void slider(int x, int y, int w, String key, int min, int max, IntSupplier get, Consumer<Integer> set) {
        AbstractSliderButton s = new AbstractSliderButton(x, y, w, 20, Component.empty(),
                (get.getAsInt() - min) / (double) (max - min)) {
            {
                updateMessage();
            }

            private int current() {
                return min + (int) Math.round(value * (max - min));
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("config.nightlights." + key, current()));
            }

            @Override
            protected void applyValue() {
                set.accept(current());
            }
        };
        s.setTooltip(net.minecraft.client.gui.components.Tooltip.create(
                Component.translatable("config.nightlights." + key + ".tooltip")));
        addRenderableWidget(s);
    }

    @Override
    protected void background(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    protected void draw(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        gfx.centeredText(font, title, width / 2, 15, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        NightLightsConfig.save();
        com.elthisboy.nightlights.compat.Mc.setScreen(minecraft, parent);
    }
}
