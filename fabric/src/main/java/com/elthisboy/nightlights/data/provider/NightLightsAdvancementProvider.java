package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Los logros del mod.
 *
 * Van encadenados siguiendo como se aprende a usarlo: primero una luz, despues
 * el switch que la controla, despues el cable que arma el circuito.
 */
public class NightLightsAdvancementProvider extends FabricAdvancementProvider {

    public NightLightsAdvancementProvider(FabricDataOutput output,
                                          CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> consumer) {

        AdvancementHolder root = Advancement.Builder.advancement()
                .display(
                        LightCatalog.MODERN_LIGHT_0.block(),
                        title("root"), description("root"),
                        ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/stone.png"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("has_light", hasAny(
                        LightCatalog.MODERN_LIGHT_0.block(),
                        LightCatalog.MEDIEVAL_LIGHT_1.block()))
                .save(consumer, id("root"));

        AdvancementHolder wallSwitch = child(consumer, root, BlockInit.WALL_SWITCH, "wall_switch",
                AdvancementType.TASK, "has_switch", hasAny(BlockInit.WALL_SWITCH));

        AdvancementHolder cable = child(consumer, wallSwitch, ItemInit.CABLE, "cable",
                AdvancementType.GOAL, "has_cable", hasAny(ItemInit.CABLE));

        child(consumer, cable, ItemInit.CONTROL, "control",
                AdvancementType.CHALLENGE, "has_control", hasAny(ItemInit.CONTROL));

        // Ramas laterales: las otras dos cosas que hacen algo por si solas
        child(consumer, wallSwitch, BlockInit.LIGHT_SENSOR, "light_sensor",
                AdvancementType.TASK, "has_sensor", hasAny(BlockInit.LIGHT_SENSOR));

        child(consumer, wallSwitch, BlockInit.EMERGENCY_LIGHT, "emergency_light",
                AdvancementType.GOAL, "has_emergency", hasAny(BlockInit.EMERGENCY_LIGHT));

        child(consumer, root, LightCatalog.MEDIEVAL_LIGHT_5.block(), "candles",
                AdvancementType.TASK, "has_candle", hasAny(
                        LightCatalog.MEDIEVAL_LIGHT_5.block(),
                        LightCatalog.MEDIEVAL_LIGHT_7.block(),
                        LightCatalog.MEDIEVAL_LIGHT_9.block(),
                        LightCatalog.MEDIEVAL_LIGHT_11.block()));
    }

    private AdvancementHolder child(Consumer<AdvancementHolder> consumer, AdvancementHolder parent,
                                    ItemLike icon, String name, AdvancementType type,
                                    String criterionName, Criterion<InventoryChangeTrigger.TriggerInstance> criterion) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(name), description(name), null, type, true, true, false)
                .addCriterion(criterionName, criterion)
                .save(consumer, id(name));
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> hasAny(ItemLike... items) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(items);
    }

    private static Component title(String name) {
        return Component.translatable("advancements.nightlights." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements.nightlights." + name + ".description");
    }

    private static String id(String name) {
        return NightLights.id(name).toString();
    }
}
