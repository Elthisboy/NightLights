package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockInit {

    public static final Block WALL_SWITCH = registerWithItem("wall_switch",
            new WallSwitch(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));


    public static final Block MODERN_LIGHT_0 = registerWithItem("modern_light_0",
            new ModernLight0(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_1 = registerWithItem("modern_light_1",
            new ModernLight1(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_2 = registerWithItem("modern_light_2",
            new ModernLight2(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_3 = registerWithItem("modern_light_3",
            new ModernLight3(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_4 = registerWithItem("modern_light_4",
            new ModernLight4(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_5 = registerWithItem("modern_light_5",
            new ModernLight5(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_6 = registerWithItem("modern_light_6",
            new ModernLight6(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_7 = registerWithItem("modern_light_7",
            new ModernLight7(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_8 = registerWithItem("modern_light_8",
            new ModernLight8(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_9 = registerWithItem("modern_light_9",
            new ModernLight9(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_10 = registerWithItem("modern_light_10",
            new ModernLight10(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));




    public static final Block MODERN_LIGHT_0_DARK = registerWithItem("modern_light_0_dark",
            new ModernLight0(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_1_DARK = registerWithItem("modern_light_1_dark",
            new ModernLight1(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_2_DARK = registerWithItem("modern_light_2_dark",
            new ModernLight2(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_3_DARK = registerWithItem("modern_light_3_dark",
            new ModernLight3(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_4_DARK = registerWithItem("modern_light_4_dark",
            new ModernLight4(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_5_DARK = registerWithItem("modern_light_5_dark",
            new ModernLight5(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_6_DARK = registerWithItem("modern_light_6_dark",
            new ModernLight6(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_8_DARK = registerWithItem("modern_light_8_dark",
            new ModernLight8(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MODERN_LIGHT_9_DARK = registerWithItem("modern_light_9_dark",
            new ModernLight9(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));




    public static final Block WOODEN_LAMP_GREEN = registerWithItem("wooden_lamp_green",
            new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));


    public static final Block WOODEN_LAMP_RED = registerWithItem("wooden_lamp_red",
            new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block WOODEN_LAMP_BLUE = registerWithItem("wooden_lamp_blue",
            new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_1 = registerWithItem("medieval_light_1",
            new MedievalLight1(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_2 = registerWithItem("medieval_light_2",
            new MedievalLight2(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_3 = registerWithItem("medieval_light_3",
            new MedievalLight3(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_4 = registerWithItem("medieval_light_4",
            new MedievalLight4(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_5 = registerWithItem("medieval_light_5",
            new MedievalLight5(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    // FIXME(divergencia): en NeoForge esto usa MedievalLight6, que en Fabric no existe.
    public static final Block MEDIEVAL_LIGHT_6 = registerWithItem("medieval_light_6",
            new MedievalLight5(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));


    public static final Block MEDIEVAL_LIGHT_7 = registerWithItem("medieval_light_7",
            new MedievalLight7(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    // FIXME(divergencia): en NeoForge esto usa MedievalLight8, que en Fabric no existe.
    public static final Block MEDIEVAL_LIGHT_8 = registerWithItem("medieval_light_8",
            new MedievalLight7(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_9 = registerWithItem("medieval_light_9",
            new MedievalLight9(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    // FIXME(divergencia): en NeoForge esto usa MedievalLight10, que en Fabric no existe.
    public static final Block MEDIEVAL_LIGHT_10 = registerWithItem("medieval_light_10",
            new MedievalLight9(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block MEDIEVAL_LIGHT_11 = registerWithItem("medieval_light_11",
            new MedievalLight11(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    // FIXME(divergencia): en NeoForge esto usa MedievalLight12, que en Fabric no existe.
    public static final Block MEDIEVAL_LIGHT_12 = registerWithItem("medieval_light_12",
            new MedievalLight11(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));




    public static <T extends Block> T register(String name, T block){
        return Registry.register(BuiltInRegistries.BLOCK, NightLights.id(name), block);
    }

    public static <T extends Block> T registerWithItem(String name, T block, Item.Properties settings){
        T registered = register(name, block);
        ItemInit.register(name, new BlockItem(registered, settings));
        return registered;
    }

    public static <T extends Block> T registerWithItem(String name, T block){
        return registerWithItem(name, block, new Item.Properties());
    }

    // ── Nuevos bloques ──────────────────────────────────────────────────────────

    public static final Block LIGHT_SENSOR = registerWithItem("light_sensor",
            new LightSensor(BlockBehaviour.Properties.of().strength(0.5F).noOcclusion().randomTicks()));

    // LightSource: invisible, no item, only placed by PortableLantern
    public static final Block LIGHT_SOURCE = register("light_source",
            new LightSource(BlockBehaviour.Properties.of()
                    .replaceable()
                    .noCollission()
                    .strength(0)
                    .lightLevel(s -> s.getValue(LightSource.LEVEL))));

    public static final Block DIMMABLE_LIGHT = registerWithItem("dimmable_light",
            new DimmableLight(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final Block EMERGENCY_LIGHT = registerWithItem("emergency_light",
            new EmergencyLight(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion().randomTicks()));

    public static void load() {}
}
