package com.elthisboy.nightlights.compat;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

/** Lo que cambia en Fabric API entre versiones. Esta copia: 1.21.11. */
public final class FabricCompat {
    private FabricCompat() {}

    /** Capa del HUD al final de la lista. */
    public static void addHud(Identifier id, Consumer<GuiGraphics> draw) {
        HudElementRegistry.addLast(id, (gfx, delta) -> draw.accept(gfx));
    }
}
