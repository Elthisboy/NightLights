package com.elthisboy.nightlights.blocks;

import com.elthisboy.nightlights.registry.Keys;
import com.elthisboy.nightlights.items.Lore;
import com.elthisboy.nightlights.items.LoreBlockItem;
import net.minecraft.network.chat.Component;
import java.util.List;
import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.*;
import com.elthisboy.nightlights.blocks.entity.SmartWallSwitchBlockEntity;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.items.ModItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlock {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(NightLights.MOD_ID);

    // ── Luces del catalogo ────────────────────────────────────────────────────
    // Las ~30 luces salen de LightCatalog. Para agregar una nueva no se toca
    // este archivo: se agrega una linea al catalogo.

    static {
        for (LightCatalog light : LightCatalog.values()) {
            DeferredBlock<Block> registered = BLOCKS.register(light.id(), light::create);
            ModItem.ITEMS.register(light.id(),
                    () -> new LoreBlockItem(registered.get(), Keys.blockItem(light.id()), light.lore()));
            // DeferredBlock ya es un Supplier<Block>: resuelve despues del registro
            light.bind(registered);
        }
    }

    // ── Bloques con logica propia ─────────────────────────────────────────────

    private static BlockBehaviour.Properties light(String name) {
        return Keys.block(name).strength(0.75F, 0.75F).noOcclusion();
    }

    public static final DeferredBlock<Block> WALL_SWITCH = registerWithLore("wall_switch",
            () -> new WallSwitch(light("wall_switch")), () -> Lore.of("switch_toggle", "switch_menu", "switch_link", "switch_sequence"));

    /** El mismo switch mas secuencia y horario. Ver SmartWallSwitch. */
    public static final DeferredBlock<Block> SMART_WALL_SWITCH = registerWithLore("smart_wall_switch",
            () -> new SmartWallSwitch(light("smart_wall_switch")),
            () -> Lore.of("switch_toggle", "switch_menu", "switch_link", "switch_sequence", "switch_schedule", "dyeable", "dyeable_craft"));

    public static final DeferredBlock<Block> MODERN_LIGHT_10 = registerWithLore("modern_light_10",
            () -> new ModernLight10(light("modern_light_10")), () -> Lore.electricLight(15, true));

    public static final DeferredBlock<Block> WOODEN_LAMP_GREEN = registerWithLore("wooden_lamp_green", () -> new WoodenLamp(light("wooden_lamp_green")), () -> Lore.of("toggle"));
    public static final DeferredBlock<Block> WOODEN_LAMP_RED   = registerWithLore("wooden_lamp_red",   () -> new WoodenLamp(light("wooden_lamp_red")), () -> Lore.of("toggle"));
    public static final DeferredBlock<Block> WOODEN_LAMP_BLUE  = registerWithLore("wooden_lamp_blue",  () -> new WoodenLamp(light("wooden_lamp_blue")), () -> Lore.of("toggle"));

    public static final DeferredBlock<Block> DIMMABLE_LIGHT = registerWithLore("dimmable_light",
            () -> new DimmableLight(light("dimmable_light")), () -> Lore.of("dimmable_cycle", "dimmable_off"));

    /** randomTicks activo: la deteccion de mobs corre en randomTick. */
    public static final DeferredBlock<Block> EMERGENCY_LIGHT = registerWithLore("emergency_light",
            () -> new EmergencyLight(Keys.block("emergency_light").strength(0.75F, 0.75F).noOcclusion().randomTicks()), () -> Lore.of("emergency_auto", "emergency_mode"));

    /** Sin randomTicks: el sensor se reprograma solo con scheduleTick cada 40 ticks. */
    public static final DeferredBlock<Block> LIGHT_SENSOR = registerWithLore("light_sensor",
            () -> new LightSensor(Keys.block("light_sensor").strength(0.5F).noOcclusion()), () -> Lore.of("sensor_auto", "sensor_mode"));

    /** Bloque de luz invisible del Portable Lantern. Sin item: nunca va al inventario. */
    public static final DeferredBlock<Block> LIGHT_SOURCE = BLOCKS.register("light_source",
            () -> new LightSource(Keys.block("light_source")
                    .replaceable()
                    .noCollision()
                    .strength(0)
                    .noLootTable()));

    // ── Block entities ────────────────────────────────────────────────────────

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, NightLights.MOD_ID);

    public static final Supplier<BlockEntityType<WallSwitchBlockEntity>> WALL_SWITCH_ENTITY =
            BLOCK_ENTITIES.register("wall_switch", () ->
                    new BlockEntityType<>(WallSwitchBlockEntity::new, java.util.Set.of(WALL_SWITCH.get())));

    public static final Supplier<BlockEntityType<SmartWallSwitchBlockEntity>> SMART_WALL_SWITCH_ENTITY =
            BLOCK_ENTITIES.register("smart_wall_switch", () ->
                    new BlockEntityType<>(SmartWallSwitchBlockEntity::new, java.util.Set.of(SMART_WALL_SWITCH.get())));

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        ModItem.ITEMS.register(name, () -> new BlockItem(toReturn.get(), Keys.blockItem(name)));
        return toReturn;
    }

    /** Registra el bloque con un item que muestra las lineas de descripcion dadas. */
    private static <T extends Block> DeferredBlock<T> registerWithLore(String name, Supplier<T> block,
                                                                      java.util.function.Supplier<List<Component>> lore) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        ModItem.ITEMS.register(name, () -> new LoreBlockItem(toReturn.get(), Keys.blockItem(name), lore.get()));
        return toReturn;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
        // common no conoce DeferredRegister, asi que se le pasa el tipo ya resuelto
        eventBus.addListener(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.class, event -> {
            WallSwitchBlockEntity.TYPE = WALL_SWITCH_ENTITY.get();
            SmartWallSwitchBlockEntity.TYPE = SMART_WALL_SWITCH_ENTITY.get();
        });
    }
}
