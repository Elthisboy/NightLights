package com.elthisboy.nightlights.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Los tags de materiales del espacio "c", el que Fabric y NeoForge comparten
 * desde 1.21.
 *
 * Las recetas piden estos tags en vez del item de vanilla, asi que el cobre de
 * otro mod tambien sirve para hacer un cable. Los dos loaders ya traen estos
 * tags con lo de vanilla adentro, y ademas
 * {@link com.elthisboy.nightlights.data.provider.NightLightsItemTagProvider}
 * agrega lo de vanilla por su cuenta: asi ninguna receta se queda sin
 * ingrediente si un loader llega a no definir alguno.
 */
public final class CommonTags {

    private CommonTags() {}

    public static final TagKey<Item> QUARTZ_GEMS     = of("gems/quartz");
    public static final TagKey<Item> GLOWSTONE_DUSTS = of("dusts/glowstone");
    public static final TagKey<Item> REDSTONE_DUSTS  = of("dusts/redstone");

    public static final TagKey<Item> IRON_INGOTS   = of("ingots/iron");
    public static final TagKey<Item> GOLD_INGOTS   = of("ingots/gold");
    public static final TagKey<Item> COPPER_INGOTS = of("ingots/copper");

    public static final TagKey<Item> IRON_NUGGETS = of("nuggets/iron");
    public static final TagKey<Item> GOLD_NUGGETS = of("nuggets/gold");

    public static final TagKey<Item> BLACK_DYES = of("dyes/black");
    public static final TagKey<Item> RED_DYES   = of("dyes/red");
    public static final TagKey<Item> GREEN_DYES = of("dyes/green");
    public static final TagKey<Item> BLUE_DYES  = of("dyes/blue");

    public static final TagKey<Item> REDSTONE_BLOCKS = of("storage_blocks/redstone");
    public static final TagKey<Item> QUARTZ_BLOCKS   = of("storage_blocks/quartz");

    private static TagKey<Item> of(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }
}
