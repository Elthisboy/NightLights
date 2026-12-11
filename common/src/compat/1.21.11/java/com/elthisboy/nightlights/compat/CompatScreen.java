package com.elthisboy.nightlights.compat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Screen con los ganchos de dibujo de la version 1.21.11; las subclases dibujan en background/draw. */
public abstract class CompatScreen extends Screen {
    protected CompatScreen(Component title) {
        super(title);
    }

    /** Despues del fondo de vanilla. */
    protected abstract void background(GuiGraphics gfx, int mouseX, int mouseY, float partialTick);

    /** Despues de los widgets. */
    protected abstract void draw(GuiGraphics gfx, int mouseX, int mouseY, float partialTick);

    @Override
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(gfx, mouseX, mouseY, partialTick);
        background(gfx, mouseX, mouseY, partialTick);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.render(gfx, mouseX, mouseY, partialTick);
        draw(gfx, mouseX, mouseY, partialTick);
    }
}
