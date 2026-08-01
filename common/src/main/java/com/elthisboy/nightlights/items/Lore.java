package com.elthisboy.nightlights.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Las lineas de descripcion que aparecen bajo el nombre de cada item.
 *
 * Se arman desde el catalogo en vez de escribirse una por una, asi una luz
 * nueva trae su descripcion sola.
 */
public final class Lore {

    private Lore() {}

    public static Component line(String key, Object... args) {
        return Component.translatable("lore.nightlights." + key, args).withStyle(ChatFormatting.GRAY);
    }

    public static Component accent(String key, Object... args) {
        return Component.translatable("lore.nightlights." + key, args).withStyle(ChatFormatting.AQUA);
    }

    /** Descripcion de una luz electrica: se prende, la manejan los switches y tiene canal. */
    public static List<Component> electricLight(int lightLevel) {
        return electricLight(lightLevel, false);
    }

    public static List<Component> electricLight(int lightLevel, boolean dyeable) {
        List<Component> lines = new ArrayList<>();
        lines.add(accent("light_level", lightLevel));
        lines.add(line("toggle"));
        lines.add(line("switchable"));
        lines.add(line("channel"));
        if (dyeable) {
            lines.add(line("dyeable"));
            lines.add(line("dyeable_craft"));
        }
        return lines;
    }

    /** Descripcion de una luz de fuego: se prende a mano y no la manejan los switches. */
    public static List<Component> candleLight(int lightLevel) {
        List<Component> lines = new ArrayList<>();
        lines.add(accent("light_level", lightLevel));
        lines.add(line("candle_light"));
        lines.add(line("candle_ignores"));
        return lines;
    }

    public static List<Component> of(String... keys) {
        List<Component> lines = new ArrayList<>();
        for (String key : keys) {
            lines.add(line(key));
        }
        return lines;
    }
}
