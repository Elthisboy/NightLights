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
import com.elthisboy.nightlights.compat.DatagenCompat;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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

        // El fondo va sin "textures/" ni ".png": el juego los agrega (antes quedaba textura faltante)
        Advancement.Builder rootBuilder = DatagenCompat.display(Advancement.Builder.advancement(),
                LightCatalog.MODERN_LIGHT_0.block(), title("root"), description("root"),
                "gui/advancements/backgrounds/stone", AdvancementType.TASK);
        AdvancementHolder root = DatagenCompat.hasAny(rootBuilder, "has_light",
                        LightCatalog.MODERN_LIGHT_0.block(),
                        LightCatalog.MEDIEVAL_LIGHT_1.block())
                .build(NightLights.id("root"));
        consumer.accept(root);

        AdvancementHolder wallSwitch = child(consumer, root, BlockInit.WALL_SWITCH, "wall_switch",
                AdvancementType.TASK, "has_switch", items(BlockInit.WALL_SWITCH));

        AdvancementHolder cable = child(consumer, wallSwitch, ItemInit.CABLE, "cable",
                AdvancementType.GOAL, "has_cable", items(ItemInit.CABLE));

        child(consumer, cable, ItemInit.CONTROL, "control",
                AdvancementType.CHALLENGE, "has_control", items(ItemInit.CONTROL));

        // Ramas laterales: las otras dos cosas que hacen algo por si solas
        child(consumer, wallSwitch, BlockInit.LIGHT_SENSOR, "light_sensor",
                AdvancementType.TASK, "has_sensor", items(BlockInit.LIGHT_SENSOR));

        child(consumer, wallSwitch, BlockInit.EMERGENCY_LIGHT, "emergency_light",
                AdvancementType.GOAL, "has_emergency", items(BlockInit.EMERGENCY_LIGHT));

        child(consumer, root, LightCatalog.MEDIEVAL_LIGHT_5.block(), "candles",
                AdvancementType.TASK, "has_candle", items(
                        LightCatalog.MEDIEVAL_LIGHT_5.block(),
                        LightCatalog.MEDIEVAL_LIGHT_7.block(),
                        LightCatalog.MEDIEVAL_LIGHT_9.block(),
                        LightCatalog.MEDIEVAL_LIGHT_11.block()));
    }

    private AdvancementHolder child(Consumer<AdvancementHolder> consumer, AdvancementHolder parent,
                                    ItemLike icon, String name, AdvancementType type,
                                    String criterionName, ItemLike[] criterionItems) {
        Advancement.Builder builder = DatagenCompat.display(Advancement.Builder.advancement().parent(parent),
                icon, title(name), description(name), null, type);
        // build + accept en vez de save: save cambia de firma en 26.3
        AdvancementHolder holder = DatagenCompat.hasAny(builder, criterionName, criterionItems).build(NightLights.id(name));
        consumer.accept(holder);
        return holder;
    }

    private static ItemLike[] items(ItemLike... items) {
        return items;
    }

    private static Component title(String name) {
        return Component.translatable("advancements.nightlights." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements.nightlights." + name + ".description");
    }

}
