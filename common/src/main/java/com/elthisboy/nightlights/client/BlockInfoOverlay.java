package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.compat.Mc;
import com.elthisboy.nightlights.blocks.BlockInfo;
import com.elthisboy.nightlights.config.NightLightsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * El recuadro que aparece al apuntar un bloque del mod.
 *
 * Solo aparece con el cable en la mano, que es cuando importa saber en que
 * circuito esta cada cosa y que hay ya cableado. El resto del tiempo no se
 * dibuja nada.
 *
 * Existe para que la informacion este disponible sin depender de que el jugador
 * tenga Jade o The One Probe instalados. Si los tiene, se apaga solo y deja que
 * los muestren ellos, que ya son la forma en que ese jugador espera verlo.
 *
 * Las lineas salen de {@link BlockInfo}, la misma fuente que usan esos plugins.
 */
public final class BlockInfoOverlay {

    private BlockInfoOverlay() {}

    private static final int PADDING = 5;
    private static final int LINE_H  = 10;
    // Translucido a proposito: se lee sin tapar lo que hay detras. El fondo usa
    // la misma opacidad que el chat de vanilla, que es la referencia que el
    // jugador ya tiene de "algo encima del mundo pero que no molesta".
    private static final int BG     = 0x80100010;
    private static final int BORDER = 0x50606090;

    private static boolean holdingCable(Minecraft mc) {
        return mc.player.getMainHandItem().getItem() instanceof com.elthisboy.nightlights.items.custom.Cable
                || mc.player.getOffhandItem().getItem() instanceof com.elthisboy.nightlights.items.custom.Cable;
    }

    /** Cuanto queda el borde inferior del recuadro por encima de la mira. */
    private static final int ABOVE_CROSSHAIR = 14;

    /** Lo pone en true el inicializador de cliente si detecta Jade o TOP. */
    public static boolean suppressed = false;

    public static void render(GuiGraphicsExtractor gfx) {
        if (suppressed || !NightLightsConfig.get().showBlockInfo) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (Mc.hudHidden(mc) || Mc.screen(mc) != null) return;
        if (mc.getDebugOverlay().showDebugScreen()) return; // el F3 ya ocupa la pantalla

        // Solo con el cable en la mano: es cuando esta informacion sirve, y asi
        // no se mete en el medio el resto del tiempo.
        if (!holdingCable(mc)) return;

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
        // Justo encima de la mira: cerca de donde ya estas mirando, sin taparla
        int x = (gfx.guiWidth() - boxW) / 2;
        int y = gfx.guiHeight() / 2 - ABOVE_CROSSHAIR - boxH;

        gfx.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, BORDER);
        gfx.fill(x, y, x + boxW, y + boxH, BG);

        // Con sombra: el fondo es translucido, asi que el texto tiene que
        // aguantar cualquier cosa que quede detras
        for (int i = 0; i < all.size(); i++) {
            gfx.text(font, all.get(i), x + PADDING, y + PADDING + i * LINE_H,
                    i == 0 ? 0xFFFFFFFF : 0xFFCFCFCF, true);
        }
    }
}
