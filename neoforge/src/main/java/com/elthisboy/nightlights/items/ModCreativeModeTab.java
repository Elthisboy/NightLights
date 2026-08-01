package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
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
                        output.accept(ModItem.CABLE.get());
                        // El Portable Lantern queda fuera del creativo: no tiene
                        // textura propia ni receta, y su iluminacion depende de un
                        // truco que escribe bloques en el mundo del cliente. Sigue
                        // registrado para no romper mundos donde ya exista uno.

                        // Switch y sensores
                        output.accept(ModBlock.WALL_SWITCH.get());
                        output.accept(ModBlock.LIGHT_SENSOR.get());

                        // Bloques nuevos de 1.2.0
                        output.accept(ModBlock.DIMMABLE_LIGHT.get());
                        output.accept(ModBlock.EMERGENCY_LIGHT.get());

                        // Las luces del catalogo, en el orden en que estan declaradas
                        for (LightCatalog light : LightCatalog.values()) {
                            output.accept(light.block());
                        }

                        // Luces con logica propia
                        output.accept(ModBlock.SMART_WALL_SWITCH.get());
                        output.accept(ModBlock.MODERN_LIGHT_10.get());
                        output.accept(ModBlock.WOODEN_LAMP_BLUE.get());
                        output.accept(ModBlock.WOODEN_LAMP_GREEN.get());
                        output.accept(ModBlock.WOODEN_LAMP_RED.get());
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
