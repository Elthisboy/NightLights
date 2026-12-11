package com.elthisboy.nightlights.compat.viewer;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/** EMI: recetas de ejemplo y paginas de informacion (ver ViewerContent). */
@EmiEntrypoint
public class NightLightsEmi implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        List<RecipeHolder<CraftingRecipe>> recipes = ViewerContent.craftingExamples();
        for (RecipeHolder<CraftingRecipe> holder : recipes) {
            CraftingRecipe recipe = holder.value();
            List<EmiIngredient> inputs = recipe.getIngredients().stream().map(EmiIngredient::of).toList();
            registry.addRecipe(new EmiCraftingRecipe(inputs,
                    EmiStack.of(recipe.getResultItem(RegistryAccess.EMPTY)), holder.id(), true));
        }
        for (ViewerContent.Info info : ViewerContent.infoPages()) {
            registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(info.stack())), info.lines(), info.id()));
        }
        ViewerContent.markRegistered("emi", recipes.size());
    }
}
