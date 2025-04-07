package com.elthisboy.nightlights.blocks;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.customs.*;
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
            DeferredRegister.createBlocks(NightLights.MODID);


    public static final DeferredBlock<Block> MODERN_LIGHT_0 = registerBlock("modern_light_0",
            () -> new ModernLight0(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_0_DARK = registerBlock("modern_light_0_dark",
            () -> new ModernLight0(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));



    public static final DeferredBlock<Block> MODERN_LIGHT_1 = registerBlock("modern_light_1",
            () -> new ModernLight1(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_1_DARK = registerBlock("modern_light_1_dark",
            () -> new ModernLight1(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_2 = registerBlock("modern_light_2",
            () -> new ModernLight2(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_2_DARK = registerBlock("modern_light_2_dark",
            () -> new ModernLight2(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_3 = registerBlock("modern_light_3",
            () -> new ModernLight3(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_3_DARK = registerBlock("modern_light_3_dark",
            () -> new ModernLight3(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_4 = registerBlock("modern_light_4",
            () -> new ModernLight4(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_4_DARK = registerBlock("modern_light_4_dark",
            () -> new ModernLight4(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_5 = registerBlock("modern_light_5",
            () -> new ModernLight5(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_5_DARK = registerBlock("modern_light_5_dark",
            () -> new ModernLight5(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_6 = registerBlock("modern_light_6",
            () -> new ModernLight6(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_6_DARK = registerBlock("modern_light_6_dark",
            () -> new ModernLight6(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_7 = registerBlock("modern_light_7",
            () -> new ModernLight7(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_8 = registerBlock("modern_light_8",
            () -> new ModernLight8(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_8_DARK = registerBlock("modern_light_8_dark",
            () -> new ModernLight8(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_9 = registerBlock("modern_light_9",
            () -> new ModernLight4(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_9_DARK = registerBlock("modern_light_9_dark",
            () -> new ModernLight4(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> MODERN_LIGHT_10 = registerBlock("modern_light_10",
            () -> new ModernLight10(BlockBehaviour.Properties.of()
                    .strength(0.75F, 0.75F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> WOODEN_LAMP_GREEN = registerBlock("wooden_lamp_green",
            () -> new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final DeferredBlock<Block> WOODEN_LAMP_RED = registerBlock("wooden_lamp_red",
            () -> new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));

    public static final DeferredBlock<Block> WOODEN_LAMP_BLUE = registerBlock("wooden_lamp_blue",
            () -> new WoodenLamp(BlockBehaviour.Properties.of().strength(0.75F, 0.75F).noOcclusion()));





    public static final DeferredBlock<Block> WALL_SWITCH = registerBlock("wall_switch",
            () -> new WallSwitch(BlockBehaviour.Properties.of()
                    .strength(1.5F)
                    .noOcclusion()
            ));

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItem.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus iEventBus) {
        BLOCKS.register(iEventBus);
    }
}
