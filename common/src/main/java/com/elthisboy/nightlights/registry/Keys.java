package com.elthisboy.nightlights.registry;

import com.elthisboy.nightlights.NightLights;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Desde 1.21.2 cada bloque e item lleva su id en las propiedades, antes de
 * construirse. Sin esto el juego se cae al registrar ("Block id not set").
 * Los dos loaders pasan por aca para no repetir la regla.
 */
public final class Keys {
    private Keys() {}

    public static BlockBehaviour.Properties block(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, NightLights.id(name)));
    }

    public static Item.Properties item(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, NightLights.id(name)));
    }

    /** Item de un bloque: usa el nombre traducido del bloque, como BlockItem en vanilla. */
    public static Item.Properties blockItem(String name) {
        return item(name).useBlockDescriptionPrefix();
    }
}
