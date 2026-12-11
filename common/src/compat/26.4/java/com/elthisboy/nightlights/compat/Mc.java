package com.elthisboy.nightlights.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/** Lo que cambia entre versiones de Minecraft 26.x. Esta copia: 26.4. */
public final class Mc {
    private Mc() {}

    public static Screen screen(Minecraft mc) { return mc.gui.screen(); }

    public static void setScreen(Minecraft mc, Screen screen) { mc.gui.setScreen(screen); }

    public static boolean hudHidden(Minecraft mc) { return mc.gui.hud.isHidden(); }

    /** Desde 26.3 los bloques no tienen codec: el metodo codec() de cada bloque queda sin uso. */
    public static <B extends Block> MapCodec<B> blockCodec(Function<BlockBehaviour.Properties, B> factory) {
        return MapCodec.unit(() -> null);
    }

    /** Color de textura de un tinte (ARGB). */
    public static int dyeColor(DyeColor color) { return CommonColors.TEXTURE_TINT_COLORS.pick(color); }

    /** Agua quieta para bloques inundados. */
    public static FluidState waterSource() { return Fluids.WATER.getSource(); }

    /** Imagen final del juego (capturas de los tests). */
    public static com.mojang.blaze3d.pipeline.RenderTarget mainRenderTarget(Minecraft mc) { return mc.gameRenderer.mainRenderTarget(); }
}
