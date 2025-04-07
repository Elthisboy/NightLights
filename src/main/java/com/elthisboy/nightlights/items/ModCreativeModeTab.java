package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.ModBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NightLights.MODID);

    public static final RegistryObject<CreativeModeTab> NIGHTLIGHTS_ITEMS_TAB = CREATIVE_MODE_TABS.register("titlegroup",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItem.CONTROL.get()))
                    .title(Component.translatable("creativetab.elthisboy.titlegroup"))
                    .displayItems((itemDisplayParameters, output) -> {


                        output.accept(ModItem.CONTROL.get()); // Ensure .get() is used

                        output.accept(ModBlock.WALL_SWITCH.get());
                        output.accept(ModBlock.MODERN_LIGHT_0.get());
                        output.accept(ModBlock.MODERN_LIGHT_0_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_1.get());
                        output.accept(ModBlock.MODERN_LIGHT_1_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_2.get());
                        output.accept(ModBlock.MODERN_LIGHT_2_DARK.get());                        output.accept(ModBlock.MODERN_LIGHT_1.get());
                        output.accept(ModBlock.MODERN_LIGHT_3.get());
                        output.accept(ModBlock.MODERN_LIGHT_3_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_4.get());
                        output.accept(ModBlock.MODERN_LIGHT_4_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_5.get());
                        output.accept(ModBlock.MODERN_LIGHT_5_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_6.get());
                        output.accept(ModBlock.MODERN_LIGHT_6_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_7.get());
                        output.accept(ModBlock.MODERN_LIGHT_8.get());
                        output.accept(ModBlock.MODERN_LIGHT_8_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_9.get());
                        output.accept(ModBlock.MODERN_LIGHT_9_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_10.get());

                        output.accept(ModBlock.WOODEN_LAMP_BLUE.get());
                        output.accept(ModBlock.WOODEN_LAMP_GREEN.get());
                        output.accept(ModBlock.WOODEN_LAMP_RED.get());



                      //  //output.accept(ModBlock.BALLOON_PINK.get());
                      //  //output.accept(ModBlock.HEART_DECORATION.get());
                      //  //output.accept(ModBlock.HEARTS_DECORATION.get());

                      //  output.accept(ModItem.BOUQUET.get());
                      //  output.accept(ModItem.CANDIED_APPLE.get());
                      //  output.accept(ModItem.CHOCOLATE.get());
                      //  output.accept(ModItem.CHOCOLATE_BAR.get());
                      //  output.accept(ModItem.CHOCOLATE_HEART.get());
                      //  output.accept(ModItem.CHOCOLATE_TRUFFLE.get());
                      //  output.accept(ModItem.COCOA_POWDER.get());
                      //  output.accept(ModItem.COOKIE_BERRY.get());
                      //  output.accept(ModItem.CUPCAKE.get());
                      //  output.accept(ModItem.DRINK_LOVE.get());
                      //  output.accept(ModItem.LOLLIPOP.get());
                      //  output.accept(ModItem.LOLLIPOP_HEART.get());
                      //  output.accept(ModItem.LOVE_POTION.get());
                      //  output.accept(ModItem.PIECE_OF_ROSE_CAKE.get());
                      //  output.accept(ModItem.QUARTZ_ROSE.get());

                    }).build());


    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }



}
