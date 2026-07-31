package com.elthisboy.nightlights.blocks;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.*;
import com.elthisboy.nightlights.items.ModItem;
import net.minecraft.world.item.BlockItem;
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

    private static BlockBehaviour.Properties light() {
        return BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion();
    }

    // ── Modern Lights ─────────────────────────────────────────────────────────

    public static final DeferredBlock<Block> MODERN_LIGHT_0      = registerBlock("modern_light_0",      () -> new ModernLight0(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_0_DARK = registerBlock("modern_light_0_dark", () -> new ModernLight0(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_1      = registerBlock("modern_light_1",      () -> new ModernLight1(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_1_DARK = registerBlock("modern_light_1_dark", () -> new ModernLight1(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_2      = registerBlock("modern_light_2",      () -> new ModernLight2(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_2_DARK = registerBlock("modern_light_2_dark", () -> new ModernLight2(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_3      = registerBlock("modern_light_3",      () -> new ModernLight3(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_3_DARK = registerBlock("modern_light_3_dark", () -> new ModernLight3(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_4      = registerBlock("modern_light_4",      () -> new ModernLight4(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_4_DARK = registerBlock("modern_light_4_dark", () -> new ModernLight4(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_5      = registerBlock("modern_light_5",      () -> new ModernLight5(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_5_DARK = registerBlock("modern_light_5_dark", () -> new ModernLight5(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_6      = registerBlock("modern_light_6",      () -> new ModernLight6(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_6_DARK = registerBlock("modern_light_6_dark", () -> new ModernLight6(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_7      = registerBlock("modern_light_7",      () -> new ModernLight7(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_8      = registerBlock("modern_light_8",      () -> new ModernLight8(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_8_DARK = registerBlock("modern_light_8_dark", () -> new ModernLight8(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_9      = registerBlock("modern_light_9",      () -> new ModernLight9(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_9_DARK = registerBlock("modern_light_9_dark", () -> new ModernLight9(light()));
    public static final DeferredBlock<Block> MODERN_LIGHT_10     = registerBlock("modern_light_10",     () -> new ModernLight10(light()));

    // ── Wooden Lamps ──────────────────────────────────────────────────────────

    public static final DeferredBlock<Block> WOODEN_LAMP_GREEN = registerBlock("wooden_lamp_green", () -> new WoodenLamp(light()));
    public static final DeferredBlock<Block> WOODEN_LAMP_RED   = registerBlock("wooden_lamp_red",   () -> new WoodenLamp(light()));
    public static final DeferredBlock<Block> WOODEN_LAMP_BLUE  = registerBlock("wooden_lamp_blue",  () -> new WoodenLamp(light()));

    // ── Wall Switch ───────────────────────────────────────────────────────────

    public static final DeferredBlock<Block> WALL_SWITCH = registerBlock("wall_switch", () -> new WallSwitch(light()));

    // ── 1.2.0 ─────────────────────────────────────────────────────────────────

    public static final DeferredBlock<Block> DIMMABLE_LIGHT = registerBlock("dimmable_light", () -> new DimmableLight(light()));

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

    // ── Medieval Lights ───────────────────────────────────────────────────────
    // 6/8/10/12 comparten clase con 5/7/9/11: mismo hitbox y mismas particulas,
    // solo cambia el modelo/textura, que viene del blockstate JSON.

    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_1  = registerBlock("medieval_light_1",  () -> new MedievalLight1(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_2  = registerBlock("medieval_light_2",  () -> new MedievalLight2(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_3  = registerBlock("medieval_light_3",  () -> new MedievalLight3(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_4  = registerBlock("medieval_light_4",  () -> new MedievalLight4(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_5  = registerBlock("medieval_light_5",  () -> new MedievalLight5(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_6  = registerBlock("medieval_light_6",  () -> new MedievalLight5(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_7  = registerBlock("medieval_light_7",  () -> new MedievalLight7(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_8  = registerBlock("medieval_light_8",  () -> new MedievalLight7(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_9  = registerBlock("medieval_light_9",  () -> new MedievalLight9(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_10 = registerBlock("medieval_light_10", () -> new MedievalLight9(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_11 = registerBlock("medieval_light_11", () -> new MedievalLight11(light()));
    public static final DeferredBlock<Block> MEDIEVAL_LIGHT_12 = registerBlock("medieval_light_12", () -> new MedievalLight11(light()));

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        ModItem.ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
