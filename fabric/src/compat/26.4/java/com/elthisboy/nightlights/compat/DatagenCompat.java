package com.elthisboy.nightlights.compat;

import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.Optional;

/** Logros del datagen con la API de la version 26.4. */
public final class DatagenCompat {
    private DatagenCompat() {}

    /** Muestra el logro (anuncio y toast si, oculto no). background: textura sin "textures/" ni ".png", o null. */
    public static Advancement.Builder display(Advancement.Builder builder, ItemLike icon, Component title,
                                              Component description, String background, AdvancementType type) {
        return builder.display(new DisplayInfo(new ItemStackTemplate(icon.asItem()), title, description,
                Optional.ofNullable(background).map(bg -> new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace(bg))),
                type, true, true, false));
    }

    /** Criterio: tener alguno de estos items. */
    public static Advancement.Builder hasAny(Advancement.Builder builder, String name, ItemLike... items) {
        return builder.addCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(items));
    }
}
