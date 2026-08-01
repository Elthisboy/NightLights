package com.elthisboy.nightlights.items;

import com.elthisboy.nightlights.recipe.ControlCopyRecipe;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import com.elthisboy.nightlights.sound.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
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

    // ── Recetas especiales ────────────────────────────────────────────────────

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, NightLights.MOD_ID);

    public static final Supplier<RecipeSerializer<ControlCopyRecipe>> CONTROL_COPY =
            RECIPE_SERIALIZERS.register("control_copy",
                    () -> new SimpleCraftingRecipeSerializer<>(ControlCopyRecipe::new));

    public static final Supplier<RecipeSerializer<LightDyeRecipe>> LIGHT_DYE =
            RECIPE_SERIALIZERS.register("light_dye",
                    () -> new SimpleCraftingRecipeSerializer<>(LightDyeRecipe::new));

    // ── Sonidos ───────────────────────────────────────────────────────────────

    public static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, NightLights.MOD_ID);

    private static Supplier<net.minecraft.sounds.SoundEvent> sound(String name) {
        return SOUNDS.register(name,
                () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(NightLights.id(name)));
    }

    public static final Supplier<net.minecraft.sounds.SoundEvent> LIGHT_ON   = sound(ModSounds.LIGHT_ON);
    public static final Supplier<net.minecraft.sounds.SoundEvent> SWITCH_ON  = sound(ModSounds.SWITCH_ON);
    public static final Supplier<net.minecraft.sounds.SoundEvent> SWITCH_OFF = sound(ModSounds.SWITCH_OFF);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
        SOUNDS.register(eventBus);
        // common no conoce DeferredRegister, se le pasa todo ya resuelto
        eventBus.addListener(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.class, event -> {
            ControlCopyRecipe.SERIALIZER = CONTROL_COPY.get();
            LightDyeRecipe.SERIALIZER = LIGHT_DYE.get();

            ModSounds.lightOn   = LIGHT_ON.get();
            ModSounds.switchOn  = SWITCH_ON.get();
            ModSounds.switchOff = SWITCH_OFF.get();
        });
    }
}
