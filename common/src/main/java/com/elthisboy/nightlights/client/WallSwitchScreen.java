package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.RedstoneMode;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.network.ClientHooks;
import com.elthisboy.nightlights.network.WallSwitchConfigPayload;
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

    private static final int PANEL_W = 208;
    private static final int PANEL_H = 200;
    private static final int CHANNELS = 9;

    // Filas del panel, medidas desde su borde superior
    private static final int ROW_CHANNEL_LABEL = 26;
    private static final int ROW_CHANNEL       = 38;
    private static final int ROW_CHANNEL_HINT  = 62;
    private static final int ROW_RADIUS        = 78;
    private static final int ROW_REDSTONE      = 104;
    private static final int ROW_LINK_STATUS   = 132;
    private static final int ROW_UNLINK        = 146;
    private static final int ROW_DONE          = 172;

    private static final int COLOR_BORDER = 0xFF000000;
    private static final int COLOR_PANEL  = 0xFF2B2B2B;
    private static final int COLOR_EDGE   = 0xFF5A5A5A;
    private static final int COLOR_LABEL  = 0xFFA0A0A0;
    private static final int COLOR_HINT   = 0xFF7A7A7A;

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

        int inner = PANEL_W - 16;

        // Canales 0-8 en una fila
        int cellW = inner / CHANNELS;
        int rowW = cellW * CHANNELS;
        int rowX = left + (PANEL_W - rowW) / 2;
        for (int i = 0; i < CHANNELS; i++) {
            int value = i;
            channelButtons[i] = Button.builder(Component.literal(String.valueOf(i)), b -> selectChannel(value))
                    .bounds(rowX + i * cellW, top + ROW_CHANNEL, cellW - 2, 20)
                    .build();
            addRenderableWidget(channelButtons[i]);
        }

        addRenderableWidget(new RadiusSlider(left + 8, top + ROW_RADIUS, inner, 20));

        redstoneButton = Button.builder(redstoneLabel(), b -> cycleRedstone())
                .bounds(left + 8, top + ROW_REDSTONE, inner, 20)
                .build();
        addRenderableWidget(redstoneButton);

        clearButton = Button.builder(clearLabel(), b -> clearLinks())
                .bounds(left + 8, top + ROW_UNLINK, inner, 20)
                .build();
        clearButton.active = linkedCount > 0;
        addRenderableWidget(clearButton);

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(left + PANEL_W / 2 - 40, top + ROW_DONE, 80, 20)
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
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(gfx, mouseX, mouseY, partialTick);

        int left = (width - PANEL_W) / 2;
        int top  = (height - PANEL_H) / 2;

        // Panel opaco: sin esto el mundo se ve detras y no se lee nada
        gfx.fill(left - 2, top - 2, left + PANEL_W + 2, top + PANEL_H + 2, COLOR_BORDER);
        gfx.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, COLOR_EDGE);
        gfx.fill(left, top, left + PANEL_W, top + PANEL_H, COLOR_PANEL);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.render(gfx, mouseX, mouseY, partialTick);

        int left = (width - PANEL_W) / 2;
        int top  = (height - PANEL_H) / 2;

        gfx.drawCenteredString(font, title, width / 2, top + 8, 0xFFFFFFFF);

        gfx.drawString(font, Component.translatable("gui.nightlights.wall_switch.channel"),
                left + 8, top + ROW_CHANNEL_LABEL, COLOR_LABEL, false);

        // Que hace el canal elegido
        Component hint = channel == 0
                ? Component.translatable("gui.nightlights.wall_switch.channel_all")
                : Component.translatable("gui.nightlights.wall_switch.channel_only", channel);
        gfx.drawString(font, hint, left + 8, top + ROW_CHANNEL_HINT, COLOR_HINT, false);

        // Estado de las luces vinculadas, en su propia fila
        Component links = linkedCount > 0
                ? Component.translatable("gui.nightlights.wall_switch.linked", linkedCount)
                : Component.translatable("gui.nightlights.wall_switch.no_links", radius);
        gfx.drawString(font, links, left + 8, top + ROW_LINK_STATUS, COLOR_LABEL, false);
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
