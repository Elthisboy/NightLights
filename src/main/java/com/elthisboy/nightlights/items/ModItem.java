package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.NightLights;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItem {
    public static final net.neoforged.neoforge.registries.DeferredRegister.Items ITEMS =
            net.neoforged.neoforge.registries.DeferredRegister.createItems(NightLights.MODID);

    public static final DeferredItem<Item> CONTROL = ITEMS.register("control",
            () -> new Control(new Item.Properties().stacksTo(1)));

    /**
     * Registered as "lantern" to match the Fabric version's item ID.
     * (Fabric: item.nightlights.lantern = "Portable Lantern")
     */
    public static final DeferredItem<Item> LANTERN = ITEMS.register("lantern",
            () -> new PortableLantern(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
