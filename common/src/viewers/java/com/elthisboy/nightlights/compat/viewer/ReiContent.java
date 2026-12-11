package com.elthisboy.nightlights.compat.viewer;

import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomShapelessDisplay;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/** REI: recetas de ejemplo y paginas de informacion. Cada loader tiene su clase de plugin. */
public final class ReiContent {
    private ReiContent() {}

    public static void registerDisplays(DisplayRegistry registry) {
        List<RecipeHolder<CraftingRecipe>> recipes = ViewerContent.craftingExamples();
        for (RecipeHolder<CraftingRecipe> holder : recipes) {
            CraftingRecipe recipe = holder.value();
            registry.add(new DefaultCustomShapelessDisplay(holder,
                    EntryIngredients.ofIngredients(recipe.getIngredients()),
                    List.of(EntryIngredients.of(recipe.getResultItem(RegistryAccess.EMPTY)))));
        }
        for (ViewerContent.Info info : ViewerContent.infoPages()) {
            registry.add(DefaultInformationDisplay.createFromEntry(EntryStacks.of(info.stack()), info.stack().getHoverName())
                    .lines(info.lines()));
        }
        ViewerContent.markRegistered("rei", recipes.size());
    }
}
