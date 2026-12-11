package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ItemGroupInit {

    public static final Component NIGHT_LIGHTS_TEXT =
            Component.translatable("itemGroup." + NightLights.MOD_ID + ".titleGroup");

    public static final CreativeModeTab NIGHT_LIGHTS_GROUP = register("night_lights_group",
            FabricCreativeModeTab.builder()
                    .title(NIGHT_LIGHTS_TEXT)
                    .icon(() -> new ItemStack(ItemInit.CONTROL))
                    .displayItems((displayContext, entries) -> {
                        // Items
                        entries.accept(ItemInit.CONTROL);
                        entries.accept(ItemInit.CABLE);
                        // El Portable Lantern queda fuera del creativo: no tiene
                        // textura propia ni receta, y su iluminacion depende de un
                        // truco que escribe bloques en el mundo del cliente. Sigue
                        // registrado para no romper mundos donde ya exista uno.

                        // Switch y sensores
                        entries.accept(BlockInit.WALL_SWITCH);
                        entries.accept(BlockInit.LIGHT_SENSOR);

                        // Bloques nuevos de 1.2.0
                        entries.accept(BlockInit.DIMMABLE_LIGHT);
                        entries.accept(BlockInit.EMERGENCY_LIGHT);

                        // Las luces del catalogo, en el orden en que estan declaradas
                        for (LightCatalog light : LightCatalog.values()) {
                            entries.accept(light.block());
                        }

                        // Luces con logica propia
                        entries.accept(BlockInit.SMART_WALL_SWITCH);
                        entries.accept(BlockInit.MODERN_LIGHT_10);
                        entries.accept(BlockInit.WOODEN_LAMP_BLUE);
                        entries.accept(BlockInit.WOODEN_LAMP_GREEN);
                        entries.accept(BlockInit.WOODEN_LAMP_RED);
                    })
                    .build());

    public static <T extends CreativeModeTab> T register(String name, T itemGroup) {
        return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, NightLights.id(name), itemGroup);
    }

    public static void load() {}
}
