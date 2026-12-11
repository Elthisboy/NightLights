package com.elthisboy.nightlights.compat;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

/**
 * FabricRecipeProvider con la entrada de la version 26.4. Las recetas se escriben en
 * {@link #build(Recipes)} usando los helpers publicos de {@link Recipes}.
 */
public abstract class CompatRecipeProvider extends FabricRecipeProvider {
    protected CompatRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    protected abstract void build(Recipes p);

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
            BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new Recipes(this, recipes, advancements);
    }

    /** Abre los helpers protegidos de RecipeProvider. */
    public static final class Recipes extends RecipeProvider {
        private final CompatRecipeProvider owner;

        Recipes(CompatRecipeProvider owner, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
            super(recipes, advancements);
            this.owner = owner;
        }

        @Override
        public void buildRecipes() {
            owner.build(this);
        }

        public RecipeOutput out() { return output; }

        public ShapedRecipeBuilder shapedOf(RecipeCategory category, ItemLike item) { return shaped(category, item); }

        public ShapedRecipeBuilder shapedOf(RecipeCategory category, ItemLike item, int count) { return shaped(category, item, count); }

        /** Receta sin forma con un resultado que lleva componentes (por ejemplo el color). */
        public net.minecraft.data.recipes.ShapelessRecipeBuilder shapelessOf(RecipeCategory category,
                ItemLike item, net.minecraft.core.component.DataComponentPatch components) {
            return shapeless(category, new net.minecraft.world.item.ItemStackTemplate(item.asItem(), components));
        }

        public Criterion<InventoryChangeTrigger.TriggerInstance> hasAny(ItemLike item) { return has(item); }

        public Criterion<InventoryChangeTrigger.TriggerInstance> hasAny(TagKey<Item> tag) { return has(tag); }

        public static String hasName(ItemLike item) { return getHasName(item); }
    }
}
