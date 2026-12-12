package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public class NightLightsBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public NightLightsBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    public static final TagKey<Block> MODERN_LIGHT_DARK = TagKey.create(Registries.BLOCK, NightLights.id("modern_light_dark"));
    public static final TagKey<Block> MODERN_LIGHT      = TagKey.create(Registries.BLOCK, NightLights.id("modern_light"));
    public static final TagKey<Block> WOODEN_LAMP       = TagKey.create(Registries.BLOCK, NightLights.id("wooden_lamp"));
    public static final TagKey<Block> MEDIEVAL_LIGHT    = TagKey.create(Registries.BLOCK, NightLights.id("medieval_light"));
    /** Todas las luces del mod, para datapacks, KubeJS y otros mods. */
    public static final TagKey<Block> LIGHTS            = TagKey.create(Registries.BLOCK, NightLights.id("lights"));
    /** Las que se tiñen con un tinte (tienen la propiedad color). */
    public static final TagKey<Block> DYEABLE_LIGHTS    = TagKey.create(Registries.BLOCK, NightLights.id("dyeable_lights"));

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        var modern     = getOrCreateTagBuilder(MODERN_LIGHT);
        var modernDark = getOrCreateTagBuilder(MODERN_LIGHT_DARK);
        var medieval   = getOrCreateTagBuilder(MEDIEVAL_LIGHT);

        // Cada luz cae en su tag segun la familia declarada en el catalogo
        for (LightCatalog light : LightCatalog.values()) {
            switch (light.family()) {
                case MODERN        -> modern.add(light.block());
                case MODERN_DARK   -> modernDark.add(light.block());
                case MEDIEVAL,
                     MEDIEVAL_FIRE -> medieval.add(light.block());
            }
        }

        // modern_light_10 tiene clase propia, no sale del catalogo
        modern.add(BlockInit.MODERN_LIGHT_10);

        getOrCreateTagBuilder(WOODEN_LAMP)
                .add(BlockInit.WOODEN_LAMP_GREEN)
                .add(BlockInit.WOODEN_LAMP_RED)
                .add(BlockInit.WOODEN_LAMP_BLUE);

        var dyeable = getOrCreateTagBuilder(DYEABLE_LIGHTS);
        for (LightCatalog light : LightCatalog.values()) {
            if (light.isDyeable()) dyeable.add(light.block());
        }
        dyeable.add(BlockInit.MODERN_LIGHT_10);

        getOrCreateTagBuilder(LIGHTS)
                .addTag(MODERN_LIGHT).addTag(MODERN_LIGHT_DARK).addTag(MEDIEVAL_LIGHT).addTag(WOODEN_LAMP)
                .add(BlockInit.DIMMABLE_LIGHT).add(BlockInit.EMERGENCY_LIGHT);
    }
}
