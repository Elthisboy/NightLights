package com.elthisboy.nightlights.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Que color de tinte es un item.
 *
 * Ademas de los tintes de vanilla acepta cualquier item de otro mod que este en
 * el tag comun {@code c:dyes/<color>} (Fabric y NeoForge usan el mismo), asi los
 * tintes de los modpacks tambien pintan las luces.
 */
public final class Dyes {

    private static final TagKey<Item>[] TAGS = tags();

    private Dyes() {}

    @SuppressWarnings("unchecked")
    private static TagKey<Item>[] tags() {
        DyeColor[] colors = DyeColor.values();
        TagKey<Item>[] out = new TagKey[colors.length];
        for (DyeColor c : colors) {
            out[c.ordinal()] = TagKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath("c", "dyes/" + c.getName()));
        }
        return out;
    }

    /** El color del tinte, o null si el item no es un tinte. */
    @Nullable
    public static DyeColor colorOf(ItemStack stack) {
        if (stack.isEmpty()) return null;
        // 26.x: el color del tinte es un componente del item
        DyeColor own = stack.get(net.minecraft.core.component.DataComponents.DYE);
        if (stack.getItem() instanceof DyeItem && own != null) return own;
        for (DyeColor c : DyeColor.values()) {
            if (stack.is(TAGS[c.ordinal()])) return c;
        }
        return null;
    }
}
