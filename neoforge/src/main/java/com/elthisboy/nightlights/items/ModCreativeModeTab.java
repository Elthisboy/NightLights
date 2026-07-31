package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.ModBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NightLights.MOD_ID);

    public static final Supplier<CreativeModeTab> NIGHT_LIGHTS_ITEMS_TAB = CREATIVE_MODE_TABS.register("titlegroup",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItem.CONTROL.get()))
                    .title(Component.translatable("itemGroup." + NightLights.MOD_ID + ".titleGroup"))
                    .displayItems((params, output) -> {
                        // Items
                        output.accept(ModItem.CONTROL.get());
                        output.accept(ModItem.LANTERN.get());

                        // Switch y sensores
                        output.accept(ModBlock.WALL_SWITCH.get());
                        output.accept(ModBlock.LIGHT_SENSOR.get());

                        // Bloques nuevos de 1.2.0
                        output.accept(ModBlock.DIMMABLE_LIGHT.get());
                        output.accept(ModBlock.EMERGENCY_LIGHT.get());

                        // Modern lights
                        output.accept(ModBlock.MODERN_LIGHT_0.get());
                        output.accept(ModBlock.MODERN_LIGHT_0_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_1.get());
                        output.accept(ModBlock.MODERN_LIGHT_1_DARK.get());
                        output.accept(ModBlock.MODERN_LIGHT_2.get());
                        output.accept(ModBlock.MODERN_LIGHT_2_DARK.get());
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

                        // Medieval lights
                        output.accept(ModBlock.MEDIEVAL_LIGHT_1.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_2.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_3.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_4.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_5.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_6.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_7.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_8.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_9.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_10.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_11.get());
                        output.accept(ModBlock.MEDIEVAL_LIGHT_12.get());

                        // Wooden lamps
                        output.accept(ModBlock.WOODEN_LAMP_BLUE.get());
                        output.accept(ModBlock.WOODEN_LAMP_GREEN.get());
                        output.accept(ModBlock.WOODEN_LAMP_RED.get());
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
