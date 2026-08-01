package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.RedstoneMode;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.network.ClientHooks;
import com.elthisboy.nightlights.network.WallSwitchConfigPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Pantalla de configuracion del Wall Switch.
 *
 * Lee el estado del BlockEntity, que ya llega sincronizado al cliente, y manda
 * un solo paquete con todo cuando se cierra o cuando se toca algo.
 */
public class WallSwitchScreen extends Screen {

    private static final int PANEL_W = 200;
    private static final int PANEL_H = 168;
    private static final int CHANNELS = 9;

    private final BlockPos pos;

    private int channel;
    private int radius;
    private RedstoneMode redstoneMode;
    private int linkedCount;
    private boolean pendingClear;

    private final Button[] channelButtons = new Button[CHANNELS];
    private Button redstoneButton;
    private Button clearButton;

    public WallSwitchScreen(BlockPos pos) {
        super(Component.translatable("gui.nightlights.wall_switch.title"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        WallSwitchBlockEntity be = blockEntity();
        if (be == null) {
            onClose();
            return;
        }

        var level = Minecraft.getInstance().level;
        var state = level != null ? level.getBlockState(pos) : null;
        channel      = state != null && state.hasProperty(WallSwitch.CHANNEL) ? state.getValue(WallSwitch.CHANNEL) : 0;
        radius       = be.radius();
        redstoneMode = be.redstoneMode();
        linkedCount  = be.linkedLights().size();

        int left = (width - PANEL_W) / 2;
        int top  = (height - PANEL_H) / 2;

        // Canales 0-8 en una fila
        int cellW = (PANEL_W - 16) / CHANNELS;
        for (int i = 0; i < CHANNELS; i++) {
            int value = i;
            channelButtons[i] = Button.builder(Component.literal(String.valueOf(i)), b -> selectChannel(value))
                    .bounds(left + 8 + i * cellW, top + 34, cellW - 2, 20)
                    .build();
            addRenderableWidget(channelButtons[i]);
        }

        // Alcance
        addRenderableWidget(new RadiusSlider(left + 8, top + 76, PANEL_W - 16, 20));

        // Modo de redstone
        redstoneButton = Button.builder(redstoneLabel(), b -> cycleRedstone())
                .bounds(left + 8, top + 104, PANEL_W - 16, 20)
                .build();
        addRenderableWidget(redstoneButton);

        // Desvincular todo
        clearButton = Button.builder(clearLabel(), b -> clearLinks())
                .bounds(left + 8, top + 128, PANEL_W - 16, 20)
                .build();
        clearButton.active = linkedCount > 0;
        addRenderableWidget(clearButton);

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(left + PANEL_W / 2 - 40, top + PANEL_H - 14, 80, 20)
                .build());

        refreshChannelButtons();
    }

    // ── Acciones ──────────────────────────────────────────────────────────────

    private void selectChannel(int value) {
        channel = value;
        refreshChannelButtons();
        send();
    }

    private void cycleRedstone() {
        redstoneMode = redstoneMode.next();
        redstoneButton.setMessage(redstoneLabel());
        send();
    }

    private void clearLinks() {
        pendingClear = true;
        linkedCount = 0;
        clearButton.active = false;
        clearButton.setMessage(clearLabel());
        send();
        pendingClear = false;
    }

    private void send() {
        ClientHooks.sendToServer.accept(
                new WallSwitchConfigPayload(pos, channel, radius, redstoneMode.ordinal(), pendingClear));
    }

    private void refreshChannelButtons() {
        for (int i = 0; i < CHANNELS; i++) {
            channelButtons[i].active = i != channel;
        }
    }

    private Component redstoneLabel() {
        return Component.translatable("gui.nightlights.wall_switch.redstone")
                .append(": ")
                .append(Component.translatable(redstoneMode.translationKey()));
    }

    private Component clearLabel() {
        return Component.translatable("gui.nightlights.wall_switch.clear_links", linkedCount);
    }

    private WallSwitchBlockEntity blockEntity() {
        var level = Minecraft.getInstance().level;
        return level != null && level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be ? be : null;
    }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.render(gfx, mouseX, mouseY, partialTick);

        int left = (width - PANEL_W) / 2;
        int top  = (height - PANEL_H) / 2;

        gfx.drawCenteredString(font, title, width / 2, top + 8, 0xFFFFFF);

        gfx.drawString(font, Component.translatable("gui.nightlights.wall_switch.channel"),
                left + 8, top + 22, 0xA0A0A0, false);

        // Que hace el canal elegido
        Component hint = channel == 0
                ? Component.translatable("gui.nightlights.wall_switch.channel_all")
                : Component.translatable("gui.nightlights.wall_switch.channel_only", channel);
        gfx.drawString(font, hint.copy().withStyle(ChatFormatting.DARK_GRAY),
                left + 8, top + 58, 0x808080, false);

        // Estado de las luces vinculadas
        Component links = linkedCount > 0
                ? Component.translatable("gui.nightlights.wall_switch.linked", linkedCount)
                : Component.translatable("gui.nightlights.wall_switch.no_links", radius);
        gfx.drawString(font, links, left + 8, top + PANEL_H - 32, 0xA0A0A0, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Slider del alcance. Solo importa cuando el switch no tiene luces vinculadas. */
    private class RadiusSlider extends AbstractSliderButton {

        private static final int MIN = 1;
        private static final int MAX = 32;

        RadiusSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (radius - MIN) / (double) (MAX - MIN));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("gui.nightlights.wall_switch.radius", radius));
        }

        @Override
        protected void applyValue() {
            radius = MIN + (int) Math.round(value * (MAX - MIN));
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            super.onRelease(mouseX, mouseY);
            send();
        }
    }
}
