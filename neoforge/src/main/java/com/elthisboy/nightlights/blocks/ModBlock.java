package com.elthisboy.nightlights.blocks;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.*;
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
            DeferredBlock<Block> registered = registerBlock(light.id(), light::create);
            // DeferredBlock ya es un Supplier<Block>: resuelve despues del registro
            light.bind(registered);
        }
    }

    // ── Bloques con logica propia ─────────────────────────────────────────────

    private static BlockBehaviour.Properties light() {
        return BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion();
    }

    public static final DeferredBlock<Block> WALL_SWITCH = registerBlock("wall_switch",
            () -> new WallSwitch(light()));

    public static final DeferredBlock<Block> MODERN_LIGHT_10 = registerBlock("modern_light_10",
            () -> new ModernLight10(light()));

    public static final DeferredBlock<Block> WOODEN_LAMP_GREEN = registerBlock("wooden_lamp_green", () -> new WoodenLamp(light()));
    public static final DeferredBlock<Block> WOODEN_LAMP_RED   = registerBlock("wooden_lamp_red",   () -> new WoodenLamp(light()));
    public static final DeferredBlock<Block> WOODEN_LAMP_BLUE  = registerBlock("wooden_lamp_blue",  () -> new WoodenLamp(light()));

    public static final DeferredBlock<Block> DIMMABLE_LIGHT = registerBlock("dimmable_light",
            () -> new DimmableLight(light()));

    /** randomTicks activo: la deteccion de mobs corre en randomTick. */
    public static final DeferredBlock<Block> EMERGENCY_LIGHT = registerBlock("emergency_light",
            () -> new EmergencyLight(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion().randomTicks()));

    /** Sin randomTicks: el sensor se reprograma solo con scheduleTick cada 40 ticks. */
    public static final DeferredBlock<Block> LIGHT_SENSOR = registerBlock("light_sensor",
            () -> new LightSensor(BlockBehaviour.Properties.of().strength(0.5F).noOcclusion()));

    /** Bloque de luz invisible del Portable Lantern. Sin item: nunca va al inventario. */
    public static final DeferredBlock<Block> LIGHT_SOURCE = BLOCKS.register("light_source",
            () -> new LightSource(BlockBehaviour.Properties.of()
                    .replaceable()
                    .noCollission()
                    .strength(0)
                    .noLootTable()));

    // ── Block entities ────────────────────────────────────────────────────────

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, NightLights.MOD_ID);

    public static final Supplier<BlockEntityType<WallSwitchBlockEntity>> WALL_SWITCH_ENTITY =
            BLOCK_ENTITIES.register("wall_switch", () ->
                    BlockEntityType.Builder.of(WallSwitchBlockEntity::new, WALL_SWITCH.get()).build(null));

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        ModItem.ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
        // common no conoce DeferredRegister, asi que se le pasa el tipo ya resuelto
        eventBus.addListener(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.class,
                event -> WallSwitchBlockEntity.TYPE = WALL_SWITCH_ENTITY.get());
    }
}
