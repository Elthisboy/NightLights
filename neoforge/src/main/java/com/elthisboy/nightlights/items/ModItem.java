package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.items.custom.Cable;
import com.elthisboy.nightlights.items.custom.Control;
import com.elthisboy.nightlights.items.custom.PortableLantern;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItem {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(NightLights.MOD_ID);

    public static final DeferredItem<Item> CONTROL = ITEMS.register("control",
            () -> new Control(new Item.Properties().stacksTo(1)));

    /** La herramienta para conectar luces a un Wall Switch. */
    public static final DeferredItem<Item> CABLE = ITEMS.register("cable",
            () -> new Cable(new Item.Properties().stacksTo(1)));

    /** Se registra como "lantern" para que coincida con el id de Fabric. */
    public static final DeferredItem<Item> LANTERN = ITEMS.register("lantern",
            () -> new PortableLantern(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
