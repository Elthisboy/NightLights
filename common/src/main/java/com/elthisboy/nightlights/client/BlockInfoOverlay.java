package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.blocks.BlockInfo;
import com.elthisboy.nightlights.config.NightLightsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * El recuadro que aparece al apuntar un bloque del mod.
 *
 * Existe para que la informacion este disponible sin depender de que el jugador
 * tenga Jade o The One Probe instalados. Si los tiene, se apaga solo y deja que
 * los muestren ellos, que ya son la forma en que ese jugador espera verlo.
 *
 * Las lineas salen de {@link BlockInfo}, la misma fuente que usan esos plugins.
 */
public final class BlockInfoOverlay {

    private BlockInfoOverlay() {}

    private static final int PADDING    = 5;
    private static final int LINE_H     = 10;
    private static final int TOP_MARGIN = 8;
    private static final int BG         = 0xD0100010;
    private static final int BORDER     = 0xFF3A3A5A;

    /** Lo pone en true el inicializador de cliente si detecta Jade o TOP. */
    public static boolean suppressed = false;

    public static void render(GuiGraphics gfx) {
        if (suppressed || !NightLightsConfig.get().showBlockInfo) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (mc.options.hideGui || mc.screen != null) return;
        if (mc.getDebugOverlay().showDebugScreen()) return; // el F3 ya ocupa la pantalla

        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockState state = mc.level.getBlockState(hit.getBlockPos());
        List<Component> info = BlockInfo.lines(mc.level, hit.getBlockPos(), state);
        if (info.isEmpty()) return;

        // El nombre del bloque encabeza el recuadro
        List<Component> all = new ArrayList<>();
        all.add(state.getBlock().getName());
        all.addAll(info);

        var font = mc.font;
        int w = 0;
        for (Component line : all) {
            w = Math.max(w, font.width(line));
        }
        int boxW = w + PADDING * 2;
        int boxH = all.size() * LINE_H + PADDING * 2 - 2;
        int x = (gfx.guiWidth() - boxW) / 2;
        int y = TOP_MARGIN;

        gfx.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, BORDER);
        gfx.fill(x, y, x + boxW, y + boxH, BG);

        for (int i = 0; i < all.size(); i++) {
            gfx.drawString(font, all.get(i), x + PADDING, y + PADDING + i * LINE_H,
                    i == 0 ? 0xFFFFFFFF : 0xFFBFBFBF, false);
        }
    }
}
