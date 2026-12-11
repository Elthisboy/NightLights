package com.elthisboy.nightlights.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Screen con los ganchos de dibujo de la version 26.4; las subclases dibujan en background/draw. */
public abstract class CompatScreen extends Screen {
    protected CompatScreen(Component title) {
        super(title);
    }

    /** Despues del fondo de vanilla. */
    protected abstract void background(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick);

    /** Despues de los widgets. */
    protected abstract void draw(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick);

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx) {
        super.extractBackground(gfx);
        background(gfx, gfx.mouseX(), gfx.mouseY(), gfx.partialTicks());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        super.extractRenderState(gfx);
        draw(gfx, gfx.mouseX(), gfx.mouseY(), gfx.partialTicks());
    }
}
