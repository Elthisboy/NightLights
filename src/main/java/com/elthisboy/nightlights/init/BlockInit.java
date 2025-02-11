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



    public static final Block MODERN_LIGHT_0 = registerWithItem("modern_light_0",
            new ModernLight0(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_1 = registerWithItem("modern_light_1",
            new ModernLight1(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_2 = registerWithItem("modern_light_2",
            new ModernLight2(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));









    public static final Block MODERN_LIGHT_0_DARK = registerWithItem("modern_light_0_dark",
            new ModernLight0(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_1_DARK = registerWithItem("modern_light_1_dark",
            new ModernLight1(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));

    public static final Block MODERN_LIGHT_2_DARK = registerWithItem("modern_light_2_dark",
            new ModernLight2(AbstractBlock.Settings.create().strength(0.75F, 0.75F).nonOpaque()));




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
    public static void load() {}

}
