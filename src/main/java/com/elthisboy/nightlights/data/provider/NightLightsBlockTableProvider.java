package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class NightLightsBlockTableProvider extends FabricBlockLootTableProvider {
    public NightLightsBlockTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {

        dropSelf(BlockInit.MODERN_LIGHT_1);
        dropSelf(BlockInit.MODERN_LIGHT_2);
        dropSelf(BlockInit.MODERN_LIGHT_3);
        dropSelf(BlockInit.MODERN_LIGHT_4);
        dropSelf(BlockInit.MODERN_LIGHT_5);
        dropSelf(BlockInit.MODERN_LIGHT_6);
        dropSelf(BlockInit.MODERN_LIGHT_7);
        dropSelf(BlockInit.MODERN_LIGHT_8);
        dropSelf(BlockInit.MODERN_LIGHT_9);
        dropSelf(BlockInit.MODERN_LIGHT_10);

        // FIXME: el original repetia MODERN_LIGHT_5_DARK seis veces y nunca
        // generaba loot para 0/1/2/3/4_DARK. Se conserva tal cual para no
        // cambiar la salida en esta fase; corregir en la fase de datagen.
        dropSelf(BlockInit.MODERN_LIGHT_5_DARK);
        dropSelf(BlockInit.MODERN_LIGHT_6_DARK);
        dropSelf(BlockInit.MODERN_LIGHT_8_DARK);
        dropSelf(BlockInit.MODERN_LIGHT_9_DARK);

        dropSelf(BlockInit.WOODEN_LAMP_RED);
        dropSelf(BlockInit.WOODEN_LAMP_BLUE);
        dropSelf(BlockInit.WOODEN_LAMP_GREEN);

        dropSelf(BlockInit.MEDIEVAL_LIGHT_1);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_2);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_3);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_4);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_5);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_6);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_7);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_8);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_9);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_10);
        dropSelf(BlockInit.MEDIEVAL_LIGHT_11);
        dropSelf(BlockInit.LIGHT_SENSOR);
        dropSelf(BlockInit.DIMMABLE_LIGHT);
        dropSelf(BlockInit.EMERGENCY_LIGHT);
    }
}
