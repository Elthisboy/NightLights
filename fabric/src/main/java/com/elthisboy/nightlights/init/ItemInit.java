package com.elthisboy.nightlights.init;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.items.custom.Cable;
import com.elthisboy.nightlights.items.custom.Control;
import com.elthisboy.nightlights.recipe.ControlCopyRecipe;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import com.elthisboy.nightlights.sound.ModSounds;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import com.elthisboy.nightlights.items.custom.PortableLantern;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class ItemInit {

    public static final Item CONTROL = register("control", new Control(new Item.Properties().stacksTo(1)));

    /** La herramienta para conectar luces a un Wall Switch. */
    public static final Item CABLE = register("cable", new Cable(new Item.Properties().stacksTo(1)));

    // One lantern — main hand = level 15, off hand = level 10
    public static final Item LANTERN = register("lantern",
            new PortableLantern(new Item.Properties().stacksTo(1)));

    static {
        ModSounds.lightOn   = registerSound(ModSounds.LIGHT_ON);
        ModSounds.switchOn  = registerSound(ModSounds.SWITCH_ON);
        ModSounds.switchOff = registerSound(ModSounds.SWITCH_OFF);

        ControlCopyRecipe.SERIALIZER = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                NightLights.id("control_copy"),
                new SimpleCraftingRecipeSerializer<>(ControlCopyRecipe::new));

        LightDyeRecipe.SERIALIZER = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                NightLights.id("light_dye"),
                new SimpleCraftingRecipeSerializer<>(LightDyeRecipe::new));
    }

    public static <T extends Item> T register(String name, T item){
        return Registry.register(BuiltInRegistries.ITEM, NightLights.id(name), item);
    }

    private static net.minecraft.sounds.SoundEvent registerSound(String name) {
        var id = NightLights.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id,
                net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id));
    }

    public static void load(){}
}
