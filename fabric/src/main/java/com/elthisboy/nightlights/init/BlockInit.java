package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.registry.Keys;
import com.elthisboy.nightlights.items.Lore;
import com.elthisboy.nightlights.items.LoreBlockItem;
import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.blocks.custom.*;
import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockInit {

    // ── Luces del catalogo ────────────────────────────────────────────────────
    // Las ~30 luces salen de LightCatalog. Para agregar una nueva no se toca
    // este archivo: se agrega una linea al catalogo.

    static {
        for (LightCatalog light : LightCatalog.values()) {
            Block block = register(light.id(), light.create());
            ItemInit.register(light.id(), new LoreBlockItem(block, Keys.blockItem(light.id()), light.lore()));
            light.bind(() -> block);
        }
    }

    // ── Bloques con logica propia ─────────────────────────────────────────────

    public static final Block WALL_SWITCH = registerWithLore("wall_switch",
            new WallSwitch(Keys.block("wall_switch").strength(0.75F, 0.75F).noOcclusion()),
            Lore.of("switch_toggle", "switch_menu", "switch_link", "switch_sequence"));

    /** El mismo switch mas secuencia y horario. Ver SmartWallSwitch. */
    public static final Block SMART_WALL_SWITCH = registerWithLore("smart_wall_switch",
            new SmartWallSwitch(Keys.block("smart_wall_switch").strength(0.75F, 0.75F).noOcclusion()),
            Lore.of("switch_toggle", "switch_menu", "switch_link", "switch_sequence", "switch_schedule", "dyeable", "dyeable_craft"));

    public static final Block MODERN_LIGHT_10 = registerWithLore("modern_light_10",
            new ModernLight10(Keys.block("modern_light_10").strength(0.75F, 0.75F).noOcclusion()),
            Lore.electricLight(15, true));

    public static final Block WOODEN_LAMP_GREEN = registerWithLore("wooden_lamp_green",
            new WoodenLamp(Keys.block("wooden_lamp_green").strength(0.75F, 0.75F).noOcclusion()),
            Lore.of("toggle"));

    public static final Block WOODEN_LAMP_RED = registerWithLore("wooden_lamp_red",
            new WoodenLamp(Keys.block("wooden_lamp_red").strength(0.75F, 0.75F).noOcclusion()),
            Lore.of("toggle"));

    public static final Block WOODEN_LAMP_BLUE = registerWithLore("wooden_lamp_blue",
            new WoodenLamp(Keys.block("wooden_lamp_blue").strength(0.75F, 0.75F).noOcclusion()),
            Lore.of("toggle"));

    public static final Block DIMMABLE_LIGHT = registerWithLore("dimmable_light",
            new DimmableLight(Keys.block("dimmable_light").strength(0.75F, 0.75F).noOcclusion()),
            Lore.of("dimmable_cycle", "dimmable_off"));

    /** randomTicks activo: la deteccion de mobs corre en randomTick. */
    public static final Block EMERGENCY_LIGHT = registerWithLore("emergency_light",
            new EmergencyLight(Keys.block("emergency_light").strength(0.75F, 0.75F).noOcclusion().randomTicks()),
            Lore.of("emergency_auto", "emergency_mode"));

    /** Sin randomTicks: el sensor se reprograma solo con scheduleTick cada 40 ticks. */
    public static final Block LIGHT_SENSOR = registerWithLore("light_sensor",
            new LightSensor(Keys.block("light_sensor").strength(0.5F).noOcclusion()),
            Lore.of("sensor_auto", "sensor_mode"));

    /** Bloque de luz invisible del Portable Lantern. Sin item: nunca va al inventario. */
    public static final Block LIGHT_SOURCE = register("light_source",
            new LightSource(Keys.block("light_source")
                    .replaceable()
                    .noCollision()
                    .strength(0)
                    .noLootTable()));

    // ── Block entities ────────────────────────────────────────────────────────

    static {
        WallSwitchBlockEntity.TYPE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                NightLights.id("wall_switch"),
                net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(WallSwitchBlockEntity::new, WALL_SWITCH).build());

        SmartWallSwitchBlockEntity.TYPE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                NightLights.id("smart_wall_switch"),
                net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(SmartWallSwitchBlockEntity::new, SMART_WALL_SWITCH).build());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, NightLights.id(name), block);
    }

    public static <T extends Block> T registerWithItem(String name, T block, Item.Properties settings) {
        T registered = register(name, block);
        ItemInit.register(name, new BlockItem(registered, settings));
        return registered;
    }

    public static <T extends Block> T registerWithItem(String name, T block) {
        return registerWithItem(name, block, Keys.blockItem(name));
    }

    /** Registra el bloque con un item que muestra las lineas de descripcion dadas. */
    public static <T extends Block> T registerWithLore(String name, T block, java.util.List<net.minecraft.network.chat.Component> lore) {
        T registered = register(name, block);
        ItemInit.register(name, new LoreBlockItem(registered, Keys.blockItem(name), lore));
        return registered;
    }

    public static void load() {}
}
