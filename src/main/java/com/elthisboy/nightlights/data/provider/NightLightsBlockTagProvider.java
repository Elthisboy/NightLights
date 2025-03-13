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
    public static final TagKey<Block> WOODEN_LAMP = TagKey.of(RegistryKeys.BLOCK, NightLights.id("wooden_lamp"));
    public static final TagKey<Block> MEDIEVAL_LIGHT = TagKey.of(RegistryKeys.BLOCK, NightLights.id("medieval_light"));

    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        getOrCreateTagBuilder(NightLightsBlockTagProvider.MODERN_LIGHT)
                .add(BlockInit.MODERN_LIGHT_0)
                .add(BlockInit.MODERN_LIGHT_1)
                .add(BlockInit.MODERN_LIGHT_2)
                .add(BlockInit.MODERN_LIGHT_3)
                .add(BlockInit.MODERN_LIGHT_4)
                .add(BlockInit.MODERN_LIGHT_5)
                .add(BlockInit.MODERN_LIGHT_6)
                .add(BlockInit.MODERN_LIGHT_7)
                .add(BlockInit.MODERN_LIGHT_8)
                .add(BlockInit.MODERN_LIGHT_9)
                .add(BlockInit.MODERN_LIGHT_10);

        getOrCreateTagBuilder(NightLightsBlockTagProvider.MODERN_LIGHT_DARK)
                .add(BlockInit.MODERN_LIGHT_0_DARK)
                .add(BlockInit.MODERN_LIGHT_1_DARK)
                .add(BlockInit.MODERN_LIGHT_2_DARK)
                .add(BlockInit.MODERN_LIGHT_3_DARK)
                .add(BlockInit.MODERN_LIGHT_4_DARK)
                .add(BlockInit.MODERN_LIGHT_5_DARK)
                .add(BlockInit.MODERN_LIGHT_6_DARK)
                .add(BlockInit.MODERN_LIGHT_8_DARK)
                .add(BlockInit.MODERN_LIGHT_9_DARK);
        getOrCreateTagBuilder(NightLightsBlockTagProvider.WOODEN_LAMP)
                .add(BlockInit.WOODEN_LAMP_GREEN)
                .add(BlockInit.WOODEN_LAMP_RED)
                .add(BlockInit.WOODEN_LAMP_BLUE);

        getOrCreateTagBuilder(NightLightsBlockTagProvider.MEDIEVAL_LIGHT)
                .add(BlockInit.MEDIEVAL_LIGHT_1)
                .add(BlockInit.MEDIEVAL_LIGHT_2)
                .add(BlockInit.MEDIEVAL_LIGHT_3)
                .add(BlockInit.MEDIEVAL_LIGHT_4)
                .add(BlockInit.MEDIEVAL_LIGHT_5)
                .add(BlockInit.MEDIEVAL_LIGHT_6)
                .add(BlockInit.MEDIEVAL_LIGHT_7)
                .add(BlockInit.MEDIEVAL_LIGHT_8)
                .add(BlockInit.MEDIEVAL_LIGHT_9)
                .add(BlockInit.MEDIEVAL_LIGHT_10)
                .add(BlockInit.MEDIEVAL_LIGHT_11)
                .add(BlockInit.MEDIEVAL_LIGHT_12);


    }
}
