package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public class NightLightsBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public NightLightsBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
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

    private static net.minecraft.resources.ResourceKey<Block> key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        var modern     = builder(MODERN_LIGHT);
        var modernDark = builder(MODERN_LIGHT_DARK);
        var medieval   = builder(MEDIEVAL_LIGHT);

        // Cada luz cae en su tag segun la familia declarada en el catalogo
        for (LightCatalog light : LightCatalog.values()) {
            switch (light.family()) {
                case MODERN        -> modern.add(key(light.block()));
                case MODERN_DARK   -> modernDark.add(key(light.block()));
                case MEDIEVAL,
                     MEDIEVAL_FIRE -> medieval.add(key(light.block()));
            }
        }

        // modern_light_10 tiene clase propia, no sale del catalogo
        modern.add(key(BlockInit.MODERN_LIGHT_10));

        builder(WOODEN_LAMP)
                .add(key(BlockInit.WOODEN_LAMP_GREEN))
                .add(key(BlockInit.WOODEN_LAMP_RED))
                .add(key(BlockInit.WOODEN_LAMP_BLUE));

        var dyeable = builder(DYEABLE_LIGHTS);
        for (LightCatalog light : LightCatalog.values()) {
            if (light.isDyeable()) dyeable.add(key(light.block()));
        }
        dyeable.add(key(BlockInit.MODERN_LIGHT_10));

        builder(LIGHTS)
                .addTag(MODERN_LIGHT).addTag(MODERN_LIGHT_DARK).addTag(MEDIEVAL_LIGHT).addTag(WOODEN_LAMP)
                .add(key(BlockInit.DIMMABLE_LIGHT)).add(key(BlockInit.EMERGENCY_LIGHT));
    }
}
