package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.blocks.custom.*;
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
            Block registered = registerWithItem(light.id(), light.create());
            light.bind(() -> registered);
        }
    }

    // ── Bloques con logica propia ─────────────────────────────────────────────

    public static final Block WALL_SWITCH = registerWithItem("wall_switch",
            new WallSwitch(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_10 = registerWithItem("modern_light_10",
            new ModernLight10(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block WOODEN_LAMP_GREEN = registerWithItem("wooden_lamp_green",
            new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block WOODEN_LAMP_RED = registerWithItem("wooden_lamp_red",
            new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block WOODEN_LAMP_BLUE = registerWithItem("wooden_lamp_blue",
            new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block DIMMABLE_LIGHT = registerWithItem("dimmable_light",
            new DimmableLight(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    /** randomTicks activo: la deteccion de mobs corre en randomTick. */
    public static final Block EMERGENCY_LIGHT = registerWithItem("emergency_light",
            new EmergencyLight(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion().randomTicks()));

    /** Sin randomTicks: el sensor se reprograma solo con scheduleTick cada 40 ticks. */
    public static final Block LIGHT_SENSOR = registerWithItem("light_sensor",
            new LightSensor(BlockBehaviour.Properties.of().strength(0.5F).noOcclusion()));

    /** Bloque de luz invisible del Portable Lantern. Sin item: nunca va al inventario. */
    public static final Block LIGHT_SOURCE = register("light_source",
            new LightSource(BlockBehaviour.Properties.of()
                    .replaceable()
                    .noCollission()
                    .strength(0)
                    .noLootTable()));

    // ── Block entities ────────────────────────────────────────────────────────

    static {
        WallSwitchBlockEntity.TYPE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                NightLights.id("wall_switch"),
                BlockEntityType.Builder.of(WallSwitchBlockEntity::new, WALL_SWITCH).build(null));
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
        return registerWithItem(name, block, new Item.Properties());
    }

    public static void load() {}
}
