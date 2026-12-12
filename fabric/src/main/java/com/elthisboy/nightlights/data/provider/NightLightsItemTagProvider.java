package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.data.CommonTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

public class NightLightsItemTagProvider extends FabricTagProvider<Item> {
    public NightLightsItemTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.ITEM, registriesFuture);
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
        getOrCreateTagBuilder(tag).add(vanilla.asItem());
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

        fallback(CommonTags.BLACK_DYES, Items.BLACK_DYE);
        fallback(CommonTags.RED_DYES,   Items.RED_DYE);
        fallback(CommonTags.GREEN_DYES, Items.GREEN_DYE);
        fallback(CommonTags.BLUE_DYES,  Items.BLUE_DYE);

        fallback(CommonTags.REDSTONE_BLOCKS, Items.REDSTONE_BLOCK);
        fallback(CommonTags.QUARTZ_BLOCKS,   Items.QUARTZ_BLOCK);

        // Los mismos grupos que los tags de bloque, para recetas y scripts de modpacks
        var lights = getOrCreateTagBuilder(TagKey.create(Registries.ITEM, com.elthisboy.nightlights.NightLights.id("lights")));
        var dyeable = getOrCreateTagBuilder(TagKey.create(Registries.ITEM, com.elthisboy.nightlights.NightLights.id("dyeable_lights")));
        for (com.elthisboy.nightlights.blocks.LightCatalog light : com.elthisboy.nightlights.blocks.LightCatalog.values()) {
            lights.add(light.block().asItem());
            if (light.isDyeable()) dyeable.add(light.block().asItem());
        }
        lights.add(com.elthisboy.nightlights.init.BlockInit.MODERN_LIGHT_10.asItem())
                .add(com.elthisboy.nightlights.init.BlockInit.WOODEN_LAMP_GREEN.asItem())
                .add(com.elthisboy.nightlights.init.BlockInit.WOODEN_LAMP_RED.asItem())
                .add(com.elthisboy.nightlights.init.BlockInit.WOODEN_LAMP_BLUE.asItem())
                .add(com.elthisboy.nightlights.init.BlockInit.DIMMABLE_LIGHT.asItem())
                .add(com.elthisboy.nightlights.init.BlockInit.EMERGENCY_LIGHT.asItem());
        dyeable.add(com.elthisboy.nightlights.init.BlockInit.MODERN_LIGHT_10.asItem());
    }
}
