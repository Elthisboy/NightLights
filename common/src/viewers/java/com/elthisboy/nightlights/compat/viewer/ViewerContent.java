package com.elthisboy.nightlights.compat.viewer;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Lo que Night Lights muestra en JEI, EMI y REI, sin depender de ninguno.
 *
 * Las recetas especiales (teñir una luz, copiar el mando) no tienen ingredientes
 * fijos, asi que los visores no las pueden dibujar solos: aca se arma un ejemplo
 * por luz y color. Las paginas de informacion explican los items con mecanica
 * (interruptores, cable, mando, sensor) con el mismo texto de su tooltip.
 */
public final class ViewerContent {
    private ViewerContent() {}

    /** Visor que registro el contenido y cuantas recetas, para la prueba en el juego. */
    public static volatile String registeredBy = "";
    public static volatile int registeredRecipes = 0;

    public record Info(ResourceLocation id, ItemStack stack, List<Component> lines) {}

    public static void markRegistered(String viewer, int recipes) {
        registeredBy = viewer;
        registeredRecipes = recipes;
        NightLights.LOGGER.info("[nightlights] {} shows {} example recipes", viewer, recipes);
    }

    /** Ejemplos de recetas especiales: cada luz teñible con cada tinte, y la copia del mando. */
    public static List<RecipeHolder<CraftingRecipe>> craftingExamples() {
        List<RecipeHolder<CraftingRecipe>> out = new ArrayList<>();
        LightDyeRecipe dyeRecipe = new LightDyeRecipe(CraftingBookCategory.MISC);
        for (Block block : DyeableNightLightBlock.allDyeable()) {
            ItemStack light = new ItemStack(block);
            if (light.isEmpty()) continue;
            String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
            for (DyeColor color : DyeColor.values()) {
                if (color == DyeableNightLightBlock.DEFAULT) continue; // ya es de ese color
                ItemStack dye = new ItemStack(DyeItem.byColor(color));
                ItemStack result = dyeRecipe.assemble(CraftingInput.of(2, 1, List.of(light, dye)), RegistryAccess.EMPTY);
                if (result.isEmpty()) continue;
                out.add(shapeless("viewer/dye/" + path + "/" + color.getSerializedName(), result,
                        Ingredient.of(light), Ingredient.of(dye)));
            }
        }
        Item control = item("control");
        if (control != null) {
            out.add(shapeless("viewer/control_copy", new ItemStack(control),
                    Ingredient.of(control), Ingredient.of(control)));
        }
        return out;
    }

    /** Paginas de informacion para los items que hacen algo mas que iluminar. */
    public static List<Info> infoPages() {
        List<Info> out = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        Item.TooltipContext ctx = mc.level != null ? Item.TooltipContext.of(mc.level) : Item.TooltipContext.EMPTY;
        for (String name : List.of("wall_switch", "smart_wall_switch", "cable", "control",
                "light_sensor", "dimmable_light", "emergency_light")) {
            Item item = item(name);
            if (item == null) continue;
            ItemStack stack = new ItemStack(item);
            List<Component> lines = new ArrayList<>(stack.getTooltipLines(ctx, null, TooltipFlag.Default.NORMAL));
            if (!lines.isEmpty()) lines.remove(0); // el nombre ya lo muestra el visor
            if (!lines.isEmpty()) out.add(new Info(NightLights.id("viewer/info/" + name), stack, lines));
        }
        return out;
    }

    private static Item item(String name) {
        ResourceLocation id = NightLights.id(name);
        return BuiltInRegistries.ITEM.containsKey(id) ? BuiltInRegistries.ITEM.get(id) : null;
    }

    private static RecipeHolder<CraftingRecipe> shapeless(String id, ItemStack result, Ingredient... inputs) {
        NonNullList<Ingredient> list = NonNullList.of(Ingredient.EMPTY, inputs);
        return new RecipeHolder<>(NightLights.id(id),
                new ShapelessRecipe("nightlights", CraftingBookCategory.MISC, result, list));
    }
}
