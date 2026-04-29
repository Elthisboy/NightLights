package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagKey;

import java.util.concurrent.CompletableFuture;

public class NightLightsBlockTableProvider extends FabricBlockLootTableProvider {
    public NightLightsBlockTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {

        addDrop(BlockInit.MODERN_LIGHT_1);
        addDrop(BlockInit.MODERN_LIGHT_2);
        addDrop(BlockInit.MODERN_LIGHT_3);
        addDrop(BlockInit.MODERN_LIGHT_4);
        addDrop(BlockInit.MODERN_LIGHT_5);
        addDrop(BlockInit.MODERN_LIGHT_6);
        addDrop(BlockInit.MODERN_LIGHT_7);
        addDrop(BlockInit.MODERN_LIGHT_8);
        addDrop(BlockInit.MODERN_LIGHT_9);
        addDrop(BlockInit.MODERN_LIGHT_10);
;
        addDrop(BlockInit.MODERN_LIGHT_5_DARK);
        addDrop(BlockInit.MODERN_LIGHT_5_DARK);
        addDrop(BlockInit.MODERN_LIGHT_5_DARK);
        addDrop(BlockInit.MODERN_LIGHT_5_DARK);
        addDrop(BlockInit.MODERN_LIGHT_5_DARK);
        addDrop(BlockInit.MODERN_LIGHT_5_DARK);
        addDrop(BlockInit.MODERN_LIGHT_6_DARK);
        addDrop(BlockInit.MODERN_LIGHT_8_DARK);
        addDrop(BlockInit.MODERN_LIGHT_9_DARK);

        addDrop(BlockInit.WOODEN_LAMP_RED);
        addDrop(BlockInit.WOODEN_LAMP_BLUE);
        addDrop(BlockInit.WOODEN_LAMP_GREEN);

        addDrop(BlockInit.MEDIEVAL_LIGHT_1);
        addDrop(BlockInit.MEDIEVAL_LIGHT_2);
        addDrop(BlockInit.MEDIEVAL_LIGHT_3);
        addDrop(BlockInit.MEDIEVAL_LIGHT_4);
        addDrop(BlockInit.MEDIEVAL_LIGHT_5);
        addDrop(BlockInit.MEDIEVAL_LIGHT_6);
        addDrop(BlockInit.MEDIEVAL_LIGHT_7);
        addDrop(BlockInit.MEDIEVAL_LIGHT_8);
        addDrop(BlockInit.MEDIEVAL_LIGHT_9);
        addDrop(BlockInit.MEDIEVAL_LIGHT_10);
        addDrop(BlockInit.MEDIEVAL_LIGHT_11);
        addDrop(BlockInit.LIGHT_SENSOR);
        addDrop(BlockInit.DIMMABLE_LIGHT);
        addDrop(BlockInit.EMERGENCY_LIGHT);


    }
}
