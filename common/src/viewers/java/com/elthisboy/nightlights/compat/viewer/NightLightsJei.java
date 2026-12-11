package com.elthisboy.nightlights.compat.viewer;

import com.elthisboy.nightlights.NightLights;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** JEI: recetas de ejemplo y paginas de informacion (ver ViewerContent). */
@JeiPlugin
public class NightLightsJei implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return NightLights.id("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var recipes = ViewerContent.craftingExamples();
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
        for (ViewerContent.Info info : ViewerContent.infoPages()) {
            registration.addItemStackInfo(info.stack(), info.lines().toArray(Component[]::new));
        }
        ViewerContent.markRegistered("jei", recipes.size());
    }
}
