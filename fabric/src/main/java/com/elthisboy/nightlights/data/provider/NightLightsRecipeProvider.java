package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.data.CommonTags;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.recipe.ControlCopyRecipe;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class NightLightsRecipeProvider extends FabricRecipeProvider {
    public NightLightsRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    /**
     * Nombre del criterio que desbloquea la receta, a partir del tag.
     *
     * El equivalente de {@code getHasName} pero para tags: "c:ingots/iron"
     * termina siendo "has_ingots_iron".
     */
    private static String hasTag(net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag) {
        return "has_" + tag.location().getPath().replace('/', '_');
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput recipeExporter) {
        return new Recipes(registries, recipeExporter);
    }

    /** Abre a buildAll los helpers protegidos del RecipeProvider de 26.x. */
    static final class Recipes extends RecipeProvider {
        Recipes(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        public void buildRecipes() {
            buildAll(this, output);
        }

        static net.minecraft.data.recipes.ShapedRecipeBuilder shaped(Recipes p, RecipeCategory category,
                net.minecraft.world.level.ItemLike item) {
            return p.shaped(category, item);
        }

        static net.minecraft.data.recipes.ShapedRecipeBuilder shaped(Recipes p, RecipeCategory category,
                net.minecraft.world.level.ItemLike item, int count) {
            return p.shaped(category, item, count);
        }

        static net.minecraft.advancements.triggers.Criterion<?> has(Recipes p, net.minecraft.world.level.ItemLike item) {
            return p.has(item);
        }

        static net.minecraft.advancements.triggers.Criterion<?> has(Recipes p,
                net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag) {
            return p.has(tag);
        }

        static String hasName(net.minecraft.world.level.ItemLike item) {
            return getHasName(item);
        }
    }

    @Override
    public String getName() {
        return "Night Lights recipes";
    }

    /** Las recetas, igual que antes; {@code p} da shaped/has del RecipeProvider de 26.x. */
    private static void buildAll(Recipes p, RecipeOutput recipeExporter) {
        //MODERN_LIGHT_0
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), Recipes.has(p, CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_0_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(hasTag(CommonTags.BLACK_DYES), Recipes.has(p, CommonTags.BLACK_DYES))
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_0.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_1
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_1.block(), 2)
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .pattern("GG")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_0.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_1_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_1_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_1.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(hasTag(CommonTags.BLACK_DYES), Recipes.has(p, CommonTags.BLACK_DYES))
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_1.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_1.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_2
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_2_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_2.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_2.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_2.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_3
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("QG")
                .pattern("QG")
                .pattern("QG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_3_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_3.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_3.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_3.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_4
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("QGG")
                .pattern("QGG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_4_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_4.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_4.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_4.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_5
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_5_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_5.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_5.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_5.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_6
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern(" G ")
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_6_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_6.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_6.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_6.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_7
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_7.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .pattern("GG")
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_8
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GG")
                .pattern("QQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_8_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_8.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_8.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_9
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9.block(), 4)
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), Recipes.has(p, CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_9_DARK
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_9.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_9.block()), Recipes.has(p, LightCatalog.MODERN_LIGHT_9.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_10
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_10, 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .pattern("G  ")
                .pattern(" G ")
                .pattern("  G")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), Recipes.has(p, CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_RED
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_RED)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.RED_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), Recipes.has(p, CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_GREEN
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_GREEN)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.GREEN_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), Recipes.has(p, CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_BLUE
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_BLUE)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.BLUE_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), Recipes.has(p, CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //CONTROL
        Recipes.shaped(p, RecipeCategory.REDSTONE, ItemInit.CONTROL)
                .define('L', Items.LEVER)
                .define('S', Items.STONE)
                .define('R', CommonTags.REDSTONE_BLOCKS)
                .pattern(" SL")
                .pattern("SRS")
                .pattern("SSS")
                .unlockedBy(Recipes.hasName(Items.LEVER), Recipes.has(p, Items.LEVER))
                .unlockedBy(Recipes.hasName(Items.STONE), Recipes.has(p, Items.STONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_BLOCKS), Recipes.has(p, CommonTags.REDSTONE_BLOCKS))
                .save(recipeExporter);

        // Copiar un control a otro. Es una receta especial: la logica esta en
        // ControlCopyRecipe, el JSON solo la habilita.
        SpecialRecipeBuilder.special(() -> ControlCopyRecipe.INSTANCE)
                .save(recipeExporter, NightLights.id("control_copy").toString().toString());

        // Teñir una luz sin colocarla: luz teñible + tinte en la mesa.
        SpecialRecipeBuilder.special(() -> LightDyeRecipe.INSTANCE)
                .save(recipeExporter, NightLights.id("light_dye").toString().toString());

        //CABLE  (uno solo: guarda a que switch esta conectando, asi que no apila)
        Recipes.shaped(p, RecipeCategory.REDSTONE, ItemInit.CABLE)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .define('C', CommonTags.COPPER_INGOTS)
                .pattern("RCR")
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), Recipes.has(p, CommonTags.REDSTONE_DUSTS))
                .unlockedBy(hasTag(CommonTags.COPPER_INGOTS), Recipes.has(p, CommonTags.COPPER_INGOTS))
                .save(recipeExporter);

        //WALL_SWITCH
        Recipes.shaped(p, RecipeCategory.REDSTONE, BlockInit.WALL_SWITCH)
                .define('L', Items.LEVER)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern(" R ")
                .pattern(" L ")
                .pattern("QQQ")
                .unlockedBy(Recipes.hasName(Items.LEVER), Recipes.has(p, Items.LEVER))
                .unlockedBy(Recipes.hasName(Items.STONE), Recipes.has(p, Items.STONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_BLOCKS), Recipes.has(p, CommonTags.REDSTONE_BLOCKS))
                .save(recipeExporter);

        //SMART_WALL_SWITCH — un switch normal con un reloj encima
        Recipes.shaped(p, RecipeCategory.REDSTONE, BlockInit.SMART_WALL_SWITCH)
                .define('C', Items.CLOCK)
                .define('W', BlockInit.WALL_SWITCH)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern(" C ")
                .pattern("RWR")
                .unlockedBy(Recipes.hasName(Items.CLOCK), Recipes.has(p, Items.CLOCK))
                .unlockedBy(Recipes.hasName(BlockInit.WALL_SWITCH), Recipes.has(p, BlockInit.WALL_SWITCH))
                .save(recipeExporter);

        //medieval_1
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_1.block())
                .define('I', CommonTags.IRON_INGOTS)
                .define('T', Items.TORCH)
                .define('N', CommonTags.IRON_NUGGETS)
                .pattern(" N ")
                .pattern("ITI")
                .pattern(" I ")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), Recipes.has(p, Items.TORCH))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), Recipes.has(p, CommonTags.IRON_NUGGETS))
                .save(recipeExporter);

        //medieval_2
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_2.block())
                .define('I', CommonTags.IRON_INGOTS)
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("ITI")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), Recipes.has(p, Items.TORCH))
                .save(recipeExporter);

        //medieval_3
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_3.block())
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("PTP")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), Recipes.has(p, Items.TORCH))
                .save(recipeExporter);

        //medieval_4
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_4.block())
                .define('T', Items.TORCH)
                .define('W', Items.WOOL.white())
                .define('P', ItemTags.PLANKS)
                .pattern("W")
                .pattern("T")
                .pattern("P")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), Recipes.has(p, Items.TORCH))
                .save(recipeExporter);

        //medieval_5
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_5.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), Recipes.has(p, CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), Recipes.has(p, CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_6
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_6.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), Recipes.has(p, CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_7
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_7.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), Recipes.has(p, CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), Recipes.has(p, CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_8
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_8.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), Recipes.has(p, CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_9
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_9.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), Recipes.has(p, CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_10
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_10.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), Recipes.has(p, CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), Recipes.has(p, CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_11
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_11.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), Recipes.has(p, CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), Recipes.has(p, CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        //medieval_12
        Recipes.shaped(p, RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_12.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), Recipes.has(p, CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), Recipes.has(p, CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), Recipes.has(p, Items.CANDLE))
                .save(recipeExporter);

        // DIMMABLE LIGHT
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.DIMMABLE_LIGHT, 2)
                .define('Q', CommonTags.QUARTZ_BLOCKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern("QQQ")
                .pattern("GRG")
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), Recipes.has(p, CommonTags.REDSTONE_DUSTS))
                .unlockedBy(hasTag(CommonTags.QUARTZ_BLOCKS), Recipes.has(p, CommonTags.QUARTZ_BLOCKS))
                .save(recipeExporter);

        // EMERGENCY LIGHT
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.EMERGENCY_LIGHT)
                .define('I', CommonTags.IRON_INGOTS)
                .define('G', Items.GLOWSTONE)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .pattern("IRI")
                .pattern("IGI")
                .pattern("IDI")
                .unlockedBy(Recipes.hasName(Items.GLOWSTONE), Recipes.has(p, Items.GLOWSTONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), Recipes.has(p, CommonTags.REDSTONE_DUSTS))
                .save(recipeExporter);

        // LIGHT_SENSOR — crafted with daylight sensor + quartz + redstone
        Recipes.shaped(p, RecipeCategory.DECORATIONS, BlockInit.LIGHT_SENSOR)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern("QQQ")
                .pattern("RDR")
                .unlockedBy(Recipes.hasName(Blocks.DAYLIGHT_DETECTOR), Recipes.has(p, Blocks.DAYLIGHT_DETECTOR))
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), Recipes.has(p, CommonTags.REDSTONE_DUSTS))
                .save(recipeExporter);
    }
}
