package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagKey;

import java.util.concurrent.CompletableFuture;

public class NightLightsBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public NightLightsBlockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }
    public static final TagKey<Block> MODERN_LIGHT_DARK = TagKey.of(RegistryKeys.BLOCK, NightLights.id("modern_light_dark"));
    public static final TagKey<Block> MODERN_LIGHT = TagKey.of(RegistryKeys.BLOCK, NightLights.id("modern_light"));

    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        getOrCreateTagBuilder(NightLightsBlockTagProvider.MODERN_LIGHT_DARK)
                .add(BlockInit.MODERN_LIGHT_0)
                .add(BlockInit.MODERN_LIGHT_1)
                .add(BlockInit.MODERN_LIGHT_2)
                .add(BlockInit.MODERN_LIGHT_3)
                .add(BlockInit.MODERN_LIGHT_4)
                .add(BlockInit.MODERN_LIGHT_5)
                .add(BlockInit.MODERN_LIGHT_6)
                .add(BlockInit.MODERN_LIGHT_7)
                .add(BlockInit.MODERN_LIGHT_8);

        getOrCreateTagBuilder(NightLightsBlockTagProvider.MODERN_LIGHT)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_6_DARK)
                .add(BlockInit.MODERN_LIGHT_8_DARK)
        ;
    }
}
