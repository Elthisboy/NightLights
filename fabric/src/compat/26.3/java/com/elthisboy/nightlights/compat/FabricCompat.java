package com.elthisboy.nightlights.compat;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

/** Lo que cambia en Fabric API entre versiones de 26.x. Esta copia: 26.3. */
public final class FabricCompat {
    private FabricCompat() {}

    /** Capa del HUD al final de la lista. */
    public static void addHud(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
        HudElementRegistry.addLast(id, (gfx, delta) -> draw.accept(gfx));
    }
}
