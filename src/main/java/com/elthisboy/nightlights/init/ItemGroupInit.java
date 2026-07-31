package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.data.provider.NightLightsBlockTagProvider;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;

import java.util.Optional;

public class ItemGroupInit {

    public static final Component NIGHT_LIGHTS_TEXT = Component.translatable("itemGroup." + NightLights.MOD_ID + ".titleGroup");

    public static final CreativeModeTab NIGHT_LIGHTS_GROUP = register("night_lights_group", FabricItemGroup.builder()
            .title(NIGHT_LIGHTS_TEXT)
            .icon(Items.LIGHT::getDefaultInstance)
            .displayItems((displayContext, entries) -> BuiltInRegistries.ITEM.keySet()
                    .stream()
                    .filter(key -> key.getNamespace().equals(NightLights.MOD_ID))
                    .filter(key -> !key.getPath().equals("lantern") && !key.getPath().equals("light_source"))
                    .map(BuiltInRegistries.ITEM::getOptional)
                    .map(Optional::orElseThrow)
                    .sorted((item1, item2) -> {
                        boolean item1IsModernLight = isIn(item1, NightLightsBlockTagProvider.MODERN_LIGHT);
                        boolean item2IsModernLight = isIn(item2, NightLightsBlockTagProvider.MODERN_LIGHT);
                        boolean item1IsModernLightDark = isIn(item1, NightLightsBlockTagProvider.MODERN_LIGHT_DARK);
                        boolean item2IsModernLightDark = isIn(item2, NightLightsBlockTagProvider.MODERN_LIGHT_DARK);
                        boolean item1IsModernLightMedieval = isIn(item1, NightLightsBlockTagProvider.MEDIEVAL_LIGHT);
                        boolean item2IsModernLightMedieval = isIn(item2, NightLightsBlockTagProvider.MEDIEVAL_LIGHT);

                        // Priorizar por tags
                        if (item1IsModernLight && !item2IsModernLight) return -1;
                        if (!item1IsModernLight && item2IsModernLight) return 1;
                        if (item1IsModernLightDark && !item2IsModernLightDark) return -1;
                        if (!item1IsModernLightDark && item2IsModernLightDark) return 1;
                        if (item1IsModernLightMedieval && !item2IsModernLightMedieval) return -1;
                        if (!item1IsModernLightMedieval && item2IsModernLightMedieval) return 1;
                        // Ordenar alfabéticamente como fallback
                        return BuiltInRegistries.ITEM.getKey(item1).getPath()
                                .compareTo(BuiltInRegistries.ITEM.getKey(item2).getPath());
                    })
                    .forEach(entries::accept))
            .build());

    private static boolean isIn(net.minecraft.world.item.Item item, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag) {
        return item instanceof BlockItem blockItem && blockItem.getBlock().builtInRegistryHolder().is(tag);
    }

    public static <T extends CreativeModeTab> T register(String name, T itemGroup){
        return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, NightLights.id(name), itemGroup);
    }

    public static void load() {}
}
