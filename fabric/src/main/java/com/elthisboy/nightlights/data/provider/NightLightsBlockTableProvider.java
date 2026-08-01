package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class NightLightsBlockTableProvider extends FabricBlockLootTableProvider {
    public NightLightsBlockTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    /**
     * Las luces teñibles sueltan un item que recuerda su color.
     *
     * copy_state guarda la property en el componente BLOCK_STATE, que es de
     * vanilla, y BlockItem la vuelve a aplicar al colocarlo. Asi romper y poner
     * conserva el color sin escribir nada extra.
     */
    private void dropKeepingColor(net.minecraft.world.level.block.Block block) {
        add(block, LootTable.lootTable().withPool(
                applyExplosionCondition(block, LootPool.lootPool()
                        .setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(block).apply(
                                CopyBlockState.copyState(block)
                                        .copy(DyeableNightLightBlock.COLOR))))));
    }


    /** Suelta el bloque, y si es teñible tambien su color. */
    private void drop(net.minecraft.world.level.block.Block block) {
        if (DyeableNightLightBlock.isDyeable(block)) {
            dropKeepingColor(block);
        } else {
            dropSelf(block);
        }
    }

    @Override
    public void generate() {
        for (LightCatalog light : LightCatalog.values()) {
            drop(light.block());
        }

        // Bloques con clase propia
        dropSelf(BlockInit.WALL_SWITCH);
        dropSelf(BlockInit.SMART_WALL_SWITCH);
        drop(BlockInit.MODERN_LIGHT_10);
        dropSelf(BlockInit.WOODEN_LAMP_RED);
        dropSelf(BlockInit.WOODEN_LAMP_BLUE);
        dropSelf(BlockInit.WOODEN_LAMP_GREEN);
        dropSelf(BlockInit.LIGHT_SENSOR);
        dropSelf(BlockInit.DIMMABLE_LIGHT);
        dropSelf(BlockInit.EMERGENCY_LIGHT);
        // light_source no dropea: se coloca y se saca solo
    }
}
