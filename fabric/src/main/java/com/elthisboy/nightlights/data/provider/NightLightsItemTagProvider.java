package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.data.CommonTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

public class NightLightsItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public NightLightsItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    /**
     * Mete el item de vanilla en su tag de "c".
     *
     * Los dos loaders ya lo hacen, y los tags se suman en vez de pisarse, asi
     * que repetirlo no molesta. Lo que gana es que ninguna receta del mod puede
     * quedarse sin ingrediente porque un loader o una version no haya definido
     * ese tag.
     */
    private void fallback(TagKey<Item> tag, ItemLike vanilla) {
        builder(tag).add(BuiltInRegistries.ITEM.getResourceKey(vanilla.asItem()).orElseThrow());
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        fallback(CommonTags.QUARTZ_GEMS,     Items.QUARTZ);
        fallback(CommonTags.GLOWSTONE_DUSTS, Items.GLOWSTONE_DUST);
        fallback(CommonTags.REDSTONE_DUSTS,  Items.REDSTONE);

        fallback(CommonTags.IRON_INGOTS,   Items.IRON_INGOT);
        fallback(CommonTags.GOLD_INGOTS,   Items.GOLD_INGOT);
        fallback(CommonTags.COPPER_INGOTS, Items.COPPER_INGOT);

        fallback(CommonTags.IRON_NUGGETS, Items.IRON_NUGGET);
        fallback(CommonTags.GOLD_NUGGETS, Items.GOLD_NUGGET);

        fallback(CommonTags.BLACK_DYES, NightLightsRecipeProvider.vanilla("black_dye"));
        fallback(CommonTags.RED_DYES,   NightLightsRecipeProvider.vanilla("red_dye"));
        fallback(CommonTags.GREEN_DYES, NightLightsRecipeProvider.vanilla("green_dye"));
        fallback(CommonTags.BLUE_DYES,  NightLightsRecipeProvider.vanilla("blue_dye"));

        fallback(CommonTags.REDSTONE_BLOCKS, Items.REDSTONE_BLOCK);
        fallback(CommonTags.QUARTZ_BLOCKS,   Items.QUARTZ_BLOCK);

        // Los mismos grupos que los tags de bloque, para recetas y scripts de modpacks
        java.util.function.Function<net.minecraft.world.level.ItemLike, net.minecraft.resources.ResourceKey<Item>> k =
                i -> BuiltInRegistries.ITEM.getResourceKey(i.asItem()).orElseThrow();
        var lights = builder(TagKey.create(Registries.ITEM, com.elthisboy.nightlights.NightLights.id("lights")));
        var dyeable = builder(TagKey.create(Registries.ITEM, com.elthisboy.nightlights.NightLights.id("dyeable_lights")));
        for (com.elthisboy.nightlights.blocks.LightCatalog light : com.elthisboy.nightlights.blocks.LightCatalog.values()) {
            lights.add(k.apply(light.block()));
            if (light.isDyeable()) dyeable.add(k.apply(light.block()));
        }
        var bi = new net.minecraft.world.level.ItemLike[] {
                com.elthisboy.nightlights.init.BlockInit.MODERN_LIGHT_10, com.elthisboy.nightlights.init.BlockInit.WOODEN_LAMP_GREEN,
                com.elthisboy.nightlights.init.BlockInit.WOODEN_LAMP_RED, com.elthisboy.nightlights.init.BlockInit.WOODEN_LAMP_BLUE,
                com.elthisboy.nightlights.init.BlockInit.DIMMABLE_LIGHT, com.elthisboy.nightlights.init.BlockInit.EMERGENCY_LIGHT};
        for (var i : bi) lights.add(k.apply(i));
        dyeable.add(k.apply(com.elthisboy.nightlights.init.BlockInit.MODERN_LIGHT_10));
    }
}
