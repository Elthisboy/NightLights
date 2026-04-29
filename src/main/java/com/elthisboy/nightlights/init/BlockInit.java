package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.*;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class BlockInit {

    public static final Block WALL_SWITCH = registerWithItem("wall_switch",
            new WallSwitch(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));


    public static final Block MODERN_LIGHT_0 = registerWithItem("modern_light_0",
            new ModernLight0(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_1 = registerWithItem("modern_light_1",
            new ModernLight1(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_2 = registerWithItem("modern_light_2",
            new ModernLight2(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_3 = registerWithItem("modern_light_3",
            new ModernLight3(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_4 = registerWithItem("modern_light_4",
            new ModernLight4(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_5 = registerWithItem("modern_light_5",
            new ModernLight5(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_6 = registerWithItem("modern_light_6",
            new ModernLight6(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_7 = registerWithItem("modern_light_7",
            new ModernLight7(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_8 = registerWithItem("modern_light_8",
            new ModernLight8(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_9 = registerWithItem("modern_light_9",
            new ModernLight9(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_10 = registerWithItem("modern_light_10",
            new ModernLight10(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));





    public static final Block MODERN_LIGHT_0_DARK = registerWithItem("modern_light_0_dark",
            new ModernLight0(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_1_DARK = registerWithItem("modern_light_1_dark",
            new ModernLight1(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_2_DARK = registerWithItem("modern_light_2_dark",
            new ModernLight2(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_3_DARK = registerWithItem("modern_light_3_dark",
            new ModernLight3(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_4_DARK = registerWithItem("modern_light_4_dark",
            new ModernLight4(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_5_DARK = registerWithItem("modern_light_5_dark",
            new ModernLight5(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_6_DARK = registerWithItem("modern_light_6_dark",
            new ModernLight6(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_8_DARK = registerWithItem("modern_light_8_dark",
            new ModernLight8(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_9_DARK = registerWithItem("modern_light_9_dark",
            new ModernLight9(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));




    public static final Block WOODEN_LAMP_GREEN = registerWithItem("wooden_lamp_green",
            new WoodenLamp(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));


    public static final Block WOODEN_LAMP_RED = registerWithItem("wooden_lamp_red",
            new WoodenLamp(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block WOODEN_LAMP_BLUE = registerWithItem("wooden_lamp_blue",
            new WoodenLamp(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_1 = registerWithItem("medieval_light_1",
            new MedievalLight1(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_2 = registerWithItem("medieval_light_2",
            new MedievalLight2(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_3 = registerWithItem("medieval_light_3",
            new MedievalLight3(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_4 = registerWithItem("medieval_light_4",
            new MedievalLight4(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_5 = registerWithItem("medieval_light_5",
            new MedievalLight5(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_6 = registerWithItem("medieval_light_6",
            new MedievalLight5(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));


    public static final Block MEDIEVAL_LIGHT_7 = registerWithItem("medieval_light_7",
            new MedievalLight7(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_8 = registerWithItem("medieval_light_8",
            new MedievalLight7(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_9 = registerWithItem("medieval_light_9",
            new MedievalLight9(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_10 = registerWithItem("medieval_light_10",
            new MedievalLight9(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_11 = registerWithItem("medieval_light_11",
            new MedievalLight11(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MEDIEVAL_LIGHT_12 = registerWithItem("medieval_light_12",
            new MedievalLight11(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));





    public static <T extends Block> T register(String name, T block){
        return Registry.register(Registries.BLOCK, NightLights.id(name), block);
    }
    public static <T extends Block> T registerWithItem(String name, T block, Item.Settings settings){
        T registered = register(name, block);
        ItemInit.register(name, new BlockItem(registered, settings));
        return registered;
    }

    public static <T extends Block> T registerWithItem(String name, T block){
        return registerWithItem(name, block, new Item.Settings());
    }
    // ── Nuevos bloques ──────────────────────────────────────────────────────────

    public static final Block LIGHT_SENSOR = registerWithItem("light_sensor",
            new com.elthisboy.nightlights.blocks.custom.LightSensor(
                AbstractBlock.Settings.create().strength(0.5F).nonOpaque().ticksRandomly()));

    // LightSource: invisible, no item, only placed by PortableLantern
    public static final Block LIGHT_SOURCE = register("light_source",
            new com.elthisboy.nightlights.blocks.custom.LightSource(
                AbstractBlock.Settings.create().replaceable().noCollision().strength(0).luminance(s -> s.get(com.elthisboy.nightlights.blocks.custom.LightSource.LEVEL))));

    public static final Block DIMMABLE_LIGHT = registerWithItem("dimmable_light",
            new DimmableLight(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block EMERGENCY_LIGHT = registerWithItem("emergency_light",
            new EmergencyLight(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque().ticksRandomly()));

    public static void load() {}

}
