package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.blocks.LightCatalog;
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

        dropSelf(LightCatalog.MODERN_LIGHT_1.block());
        dropSelf(LightCatalog.MODERN_LIGHT_2.block());
        dropSelf(LightCatalog.MODERN_LIGHT_3.block());
        dropSelf(LightCatalog.MODERN_LIGHT_4.block());
        dropSelf(LightCatalog.MODERN_LIGHT_5.block());
        dropSelf(LightCatalog.MODERN_LIGHT_6.block());
        dropSelf(LightCatalog.MODERN_LIGHT_7.block());
        dropSelf(LightCatalog.MODERN_LIGHT_8.block());
        dropSelf(LightCatalog.MODERN_LIGHT_9.block());
        dropSelf(BlockInit.MODERN_LIGHT_10);

        // FIXME: el original repetia MODERN_LIGHT_5_DARK seis veces y nunca
        // generaba loot para 0/1/2/3/4_DARK. Se conserva tal cual para no
        // cambiar la salida en esta fase; corregir en la fase de datagen.
        dropSelf(LightCatalog.MODERN_LIGHT_5_DARK.block());
        dropSelf(LightCatalog.MODERN_LIGHT_6_DARK.block());
        dropSelf(LightCatalog.MODERN_LIGHT_8_DARK.block());
        dropSelf(LightCatalog.MODERN_LIGHT_9_DARK.block());

        dropSelf(BlockInit.WOODEN_LAMP_RED);
        dropSelf(BlockInit.WOODEN_LAMP_BLUE);
        dropSelf(BlockInit.WOODEN_LAMP_GREEN);

        dropSelf(LightCatalog.MEDIEVAL_LIGHT_1.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_2.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_3.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_4.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_5.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_6.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_7.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_8.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_9.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_10.block());
        dropSelf(LightCatalog.MEDIEVAL_LIGHT_11.block());
        dropSelf(BlockInit.LIGHT_SENSOR);
        dropSelf(BlockInit.DIMMABLE_LIGHT);
        dropSelf(BlockInit.EMERGENCY_LIGHT);
    }
}
