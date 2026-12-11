package com.elthisboy.nightlights.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/** Lo que cambia entre versiones de Minecraft. Esta copia: 1.21.11. */
public final class Mc {
    private Mc() {}

    public static Screen screen(Minecraft mc) { return mc.screen; }

    /** Mensaje sobre la barra de items. */
    public static void overlay(net.minecraft.world.entity.player.Player player, net.minecraft.network.chat.Component msg) {
        player.displayClientMessage(msg, true);
    }

    public static void setScreen(Minecraft mc, Screen screen) { mc.setScreen(screen); }

    public static boolean hudHidden(Minecraft mc) { return mc.options.hideGui; }

    /** Codec de bloque (26.1 y 26.2 lo piden en codec(); 26.3 ya no). */
    public static <B extends Block> MapCodec<B> blockCodec(Function<BlockBehaviour.Properties, B> factory) {
        return BlockBehaviour.simpleCodec(factory);
    }

    /** Color de textura de un tinte (ARGB). */
    public static int dyeColor(DyeColor color) { return color.getTextureDiffuseColor(); }

    /** Agua quieta para bloques inundados. */
    public static FluidState waterSource() { return Fluids.WATER.getSource(false); }

    /** Imagen final del juego (capturas de los tests). */
    public static com.mojang.blaze3d.pipeline.RenderTarget mainRenderTarget(Minecraft mc) { return mc.getMainRenderTarget(); }
}
