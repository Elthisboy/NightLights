package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.items.custom.Control;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ItemInit {

    public static final Item CONTROL = register("control", new Control(new Item.Settings().maxCount(1)));

    // One lantern — main hand = level 15, off hand = level 8
    public static final Item LANTERN = register("lantern",
            new com.elthisboy.nightlights.items.custom.PortableLantern(new Item.Settings().maxCount(1)));



    public static <T extends Item> T register(String name, T item){
        return Registry.register(Registries.ITEM, NightLights.id(name),item);
}

    public static void load(){}

}
