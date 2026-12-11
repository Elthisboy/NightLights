package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.RedstoneMode;
import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.blocks.entity.TimeOfDay;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.network.ClientHooks;
import com.elthisboy.nightlights.network.WallSwitchConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Pantalla de configuracion del Wall Switch.
 *
 * Lee el estado del BlockEntity, que ya llega sincronizado al cliente, y manda
 * un solo paquete con todo cuando se toca algo.
 *
 * El alto del panel se calcula en init a partir de cuantas lineas ocupan los
 * textos ya traducidos: asi un idioma con frases mas largas no se sale del
 * recuadro.
 */
public class WallSwitchScreen extends Screen {

    private static final int PANEL_W  = 224;
    private static final int PADDING  = 10;
    private static final int LINE_H   = 10;
    private static final int BUTTON_H = 20;
    private static final int CHANNELS = 9;

    private static final int COLOR_BORDER = 0xFF000000;
    private static final int COLOR_PANEL  = 0xFF2B2B2B;
    private static final int COLOR_EDGE   = 0xFF5A5A5A;
    private static final int COLOR_LABEL  = 0xFFA0A0A0;
    private static final int COLOR_HINT   = 0xFF7A7A7A;

    private final BlockPos pos;

    private int channel;
    private int radius;
    private RedstoneMode redstoneMode;
    private int sequenceDelay;
    private TimeOfDay onAt  = TimeOfDay.NEVER;
    private TimeOfDay offAt = TimeOfDay.NEVER;
    private int linkedCount;
    private boolean pendingClear;

    /** El Smart Switch suma secuencia y horario; el comun no muestra nada de eso. */
    private boolean smart;

    private final Button[] channelButtons = new Button[CHANNELS];
    private Button redstoneButton;
    private Button clearButton;
    private Button onAtButton;
    private Button offAtButton;

    // Calculado en init
    private int panelH;
    private int left;
    private int top;
    private int yChannelLabel, yChannelRow, yHint, yStatus;
    private List<FormattedCharSequence> hintLines = List.of();
    private List<FormattedCharSequence> statusLines = List.of();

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
        radius        = be.radius();
        redstoneMode  = be.redstoneMode();
        linkedCount   = be.linkedLights().size();

        smart = be instanceof SmartWallSwitchBlockEntity;
        if (be instanceof SmartWallSwitchBlockEntity sw) {
            sequenceDelay = sw.sequenceDelay();
            onAt  = sw.onAt();
            offAt = sw.offAt();
        }

        int inner = PANEL_W - PADDING * 2;
        hintLines   = font.split(hintText(), inner);
        statusLines = font.split(statusText(), inner);

        // Alto total a partir del contenido real
        int y = PADDING;
        y += LINE_H + 4;                          // titulo
        yChannelLabel = y;      y += LINE_H + 2;
        yChannelRow   = y;      y += BUTTON_H + 4;
        yHint         = y;      y += hintLines.size() * LINE_H + 6;
        int yRadius   = y;      y += BUTTON_H + 4;
        int ySequence = y;      y += smart ? BUTTON_H + 4 : 0;
        int ySchedule = y;      y += smart ? BUTTON_H + 6 : 0;
        int yRedstone = y;      y += BUTTON_H + 6;
        yStatus       = y;      y += statusLines.size() * LINE_H + 4;
        int yUnlink   = y;      y += BUTTON_H + 8;
        int yDone     = y;      y += BUTTON_H + PADDING;
        panelH = y;

        left = (width - PANEL_W) / 2;
        top  = (height - panelH) / 2;

        // Los rows se calcularon relativos al panel: pasarlos a pantalla
        yChannelLabel += top; yChannelRow += top; yHint += top; yStatus += top;
        yRadius += top; ySequence += top; ySchedule += top;
        yRedstone += top; yUnlink += top; yDone += top;

        int cellW = inner / CHANNELS;
        int rowX  = left + (PANEL_W - cellW * CHANNELS) / 2;
        for (int i = 0; i < CHANNELS; i++) {
            int value = i;
            channelButtons[i] = Button.builder(Component.literal(String.valueOf(i)), b -> selectChannel(value))
                    .bounds(rowX + i * cellW, yChannelRow, cellW - 2, BUTTON_H)
                    .build();
            addRenderableWidget(channelButtons[i]);
        }

        addRenderableWidget(new RadiusSlider(left + PADDING, yRadius, inner, BUTTON_H));

        if (smart) {
            addRenderableWidget(new SequenceSlider(left + PADDING, ySequence, inner, BUTTON_H));

            // Los dos horarios, uno al lado del otro
            int half = (inner - 4) / 2;
            onAtButton = Button.builder(onAtLabel(), b -> cycleOnAt())
                    .bounds(left + PADDING, ySchedule, half, BUTTON_H).build();
            offAtButton = Button.builder(offAtLabel(), b -> cycleOffAt())
                    .bounds(left + PADDING + half + 4, ySchedule, half, BUTTON_H).build();
            addRenderableWidget(onAtButton);
            addRenderableWidget(offAtButton);
        }

        redstoneButton = Button.builder(redstoneLabel(), b -> cycleRedstone())
                .bounds(left + PADDING, yRedstone, inner, BUTTON_H)
                .build();
        addRenderableWidget(redstoneButton);

        clearButton = Button.builder(clearLabel(), b -> clearLinks())
                .bounds(left + PADDING, yUnlink, inner, BUTTON_H)
                .build();
        clearButton.active = linkedCount > 0;
        addRenderableWidget(clearButton);

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(left + PANEL_W / 2 - 40, yDone, 80, BUTTON_H)
                .build());

        refreshChannelButtons();
    }

    // ── Textos ────────────────────────────────────────────────────────────────

    private Component hintText() {
        return channel == 0
                ? Component.translatable("gui.nightlights.wall_switch.channel_all")
                : Component.translatable("gui.nightlights.wall_switch.channel_only", channel);
    }

    private Component statusText() {
        return linkedCount > 0
                ? Component.translatable("gui.nightlights.wall_switch.linked", linkedCount)
                : Component.translatable("gui.nightlights.wall_switch.no_links", radius);
    }

    /** Una sola clave con marcador, para que el traductor decida el formato. */
    private Component redstoneLabel() {
        return Component.translatable("gui.nightlights.wall_switch.redstone",
                Component.translatable(redstoneMode.translationKey()));
    }

    private Component clearLabel() {
        return Component.translatable("gui.nightlights.wall_switch.clear_links", linkedCount);
    }

    // ── Acciones ──────────────────────────────────────────────────────────────

    private void selectChannel(int value) {
        channel = value;
        hintLines = font.split(hintText(), PANEL_W - PADDING * 2);
        refreshChannelButtons();
        send();
    }

    private Component onAtLabel() {
        return Component.translatable("gui.nightlights.wall_switch.on_at",
                Component.translatable(onAt.translationKey()));
    }

    private Component offAtLabel() {
        return Component.translatable("gui.nightlights.wall_switch.off_at",
                Component.translatable(offAt.translationKey()));
    }

    private void cycleOnAt() {
        onAt = onAt.next();
        onAtButton.setMessage(onAtLabel());
        send();
    }

    private void cycleOffAt() {
        offAt = offAt.next();
        offAtButton.setMessage(offAtLabel());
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
        statusLines = font.split(statusText(), PANEL_W - PADDING * 2);
        send();
        pendingClear = false;
    }

    private void send() {
        ClientHooks.sendToServer.accept(new WallSwitchConfigPayload(
                pos, channel, radius, redstoneMode.ordinal(),
                sequenceDelay, onAt.ordinal(), offAt.ordinal(), pendingClear));
    }

    private void refreshChannelButtons() {
        for (int i = 0; i < CHANNELS; i++) {
            channelButtons[i].active = i != channel;
        }
    }

    private WallSwitchBlockEntity blockEntity() {
        var level = Minecraft.getInstance().level;
        return level != null && level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be ? be : null;
    }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(gfx, mouseX, mouseY, partialTick);

        // Panel opaco: sin esto el mundo se ve detras y no se lee nada
        gfx.fill(left - 2, top - 2, left + PANEL_W + 2, top + panelH + 2, COLOR_BORDER);
        gfx.fill(left - 1, top - 1, left + PANEL_W + 1, top + panelH + 1, COLOR_EDGE);
        gfx.fill(left, top, left + PANEL_W, top + panelH, COLOR_PANEL);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gfx, mouseX, mouseY, partialTick);

        gfx.centeredText(font, smart
                        ? Component.translatable("gui.nightlights.wall_switch.title_smart")
                        : title,
                left + PANEL_W / 2, top + PADDING, 0xFFFFFFFF);

        gfx.text(font, Component.translatable("gui.nightlights.wall_switch.channel"),
                left + PADDING, yChannelLabel, COLOR_LABEL, false);

        drawLines(gfx, hintLines, yHint, COLOR_HINT);
        drawLines(gfx, statusLines, yStatus, COLOR_LABEL);
    }

    private void drawLines(GuiGraphicsExtractor gfx, List<FormattedCharSequence> lines, int y, int color) {
        for (int i = 0; i < lines.size(); i++) {
            gfx.text(font, lines.get(i), left + PADDING, y + i * LINE_H, color, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Slider del alcance. Solo importa cuando el switch no tiene luces cableadas. */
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
            statusLines = font.split(statusText(), PANEL_W - PADDING * 2);
        }

        @Override
        public void onRelease(net.minecraft.client.input.MouseButtonEvent event) {
            super.onRelease(event);
            send();
        }
    }

    /**
     * Slider del encendido en secuencia: cuantos ticks pasan entre una luz y la
     * siguiente. En 0 se encienden todas juntas, que es como se comporto siempre.
     */
    private class SequenceSlider extends AbstractSliderButton {

        private static final int MAX = 40; // 2 segundos entre luces

        SequenceSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), sequenceDelay / (double) MAX);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(sequenceDelay == 0
                    ? Component.translatable("gui.nightlights.wall_switch.sequence_off")
                    : Component.translatable("gui.nightlights.wall_switch.sequence",
                            String.format("%.2f", sequenceDelay / 20.0f)));
        }

        @Override
        protected void applyValue() {
            sequenceDelay = (int) Math.round(value * MAX);
        }

        @Override
        public void onRelease(net.minecraft.client.input.MouseButtonEvent event) {
            super.onRelease(event);
            send();
        }
    }
}
