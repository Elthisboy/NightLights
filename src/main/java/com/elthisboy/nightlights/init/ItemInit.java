package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ItemInit {





    public static <T extends Item> T register(String name, T item){
        return Registry.register(Registries.ITEM, NightLights.id(name),item);
}

    public static void load(){}

}
