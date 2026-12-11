package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.data.CommonTags;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.recipe.ControlCopyRecipe;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class NightLightsRecipeProvider extends FabricRecipeProvider {
    public NightLightsRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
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
    public void buildRecipes(RecipeOutput recipeExporter) {
        //MODERN_LIGHT_0
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_0_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(hasTag(CommonTags.BLACK_DYES), has(CommonTags.BLACK_DYES))
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_0.block()), has(LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_1
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_1.block(), 2)
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .pattern("GG")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_0.block()), has(LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_1_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_1_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_1.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(hasTag(CommonTags.BLACK_DYES), has(CommonTags.BLACK_DYES))
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_1.block()), has(LightCatalog.MODERN_LIGHT_1.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_2
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_2_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_2.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_2.block()), has(LightCatalog.MODERN_LIGHT_2.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_3
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("QG")
                .pattern("QG")
                .pattern("QG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_3_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_3.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_3.block()), has(LightCatalog.MODERN_LIGHT_3.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_4
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("QGG")
                .pattern("QGG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_4_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_4.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_4.block()), has(LightCatalog.MODERN_LIGHT_4.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_5
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_5_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_5.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_5.block()), has(LightCatalog.MODERN_LIGHT_5.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_6
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern(" G ")
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_6_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_6.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_6.block()), has(LightCatalog.MODERN_LIGHT_6.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_7
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_7.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .pattern("GG")
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_8
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GG")
                .pattern("QQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_8_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_8.block()), has(LightCatalog.MODERN_LIGHT_8.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_9
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9.block(), 4)
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), has(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_9_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_9.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_9.block()), has(LightCatalog.MODERN_LIGHT_9.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_11: tira LED
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_11.block(), 6)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_12: foco
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_12.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('N', Items.IRON_NUGGET)
                .pattern("NGN")
                .pattern("NNN")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_13: aro
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_13.block(), 2)
                .define('L', LightCatalog.MODERN_LIGHT_0.block())
                .pattern(" L ")
                .pattern("L L")
                .pattern(" L ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_0.block()), has(LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_11_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_11_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_11.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_11.block()), has(LightCatalog.MODERN_LIGHT_11.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_12_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_12_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_12.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_12.block()), has(LightCatalog.MODERN_LIGHT_12.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_13_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_13_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_13.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_13.block()), has(LightCatalog.MODERN_LIGHT_13.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_10
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_10, 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .pattern("G  ")
                .pattern(" G ")
                .pattern("  G")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_RED
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_RED)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.RED_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_GREEN
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_GREEN)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.GREEN_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_BLUE
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_BLUE)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.BLUE_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), has(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //CONTROL
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ItemInit.CONTROL)
                .define('L', Items.LEVER)
                .define('S', Items.STONE)
                .define('R', CommonTags.REDSTONE_BLOCKS)
                .pattern(" SL")
                .pattern("SRS")
                .pattern("SSS")
                .unlockedBy(getHasName(Items.LEVER), has(Items.LEVER))
                .unlockedBy(getHasName(Items.STONE), has(Items.STONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_BLOCKS), has(CommonTags.REDSTONE_BLOCKS))
                .save(recipeExporter);

        // Copiar un control a otro. Es una receta especial: la logica esta en
        // ControlCopyRecipe, el JSON solo la habilita.
        SpecialRecipeBuilder.special(ControlCopyRecipe::new)
                .save(recipeExporter, NightLights.id("control_copy").toString());

        // Teñir una luz sin colocarla: luz teñible + tinte en la mesa.
        SpecialRecipeBuilder.special(LightDyeRecipe::new)
                .save(recipeExporter, NightLights.id("light_dye").toString());

        //CABLE  (uno solo: guarda a que switch esta conectando, asi que no apila)
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ItemInit.CABLE)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .define('C', CommonTags.COPPER_INGOTS)
                .pattern("RCR")
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), has(CommonTags.REDSTONE_DUSTS))
                .unlockedBy(hasTag(CommonTags.COPPER_INGOTS), has(CommonTags.COPPER_INGOTS))
                .save(recipeExporter);

        //WALL_SWITCH
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, BlockInit.WALL_SWITCH)
                .define('L', Items.LEVER)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern(" R ")
                .pattern(" L ")
                .pattern("QQQ")
                .unlockedBy(getHasName(Items.LEVER), has(Items.LEVER))
                .unlockedBy(getHasName(Items.STONE), has(Items.STONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_BLOCKS), has(CommonTags.REDSTONE_BLOCKS))
                .save(recipeExporter);

        //SMART_WALL_SWITCH — un switch normal con un reloj encima
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, BlockInit.SMART_WALL_SWITCH)
                .define('C', Items.CLOCK)
                .define('W', BlockInit.WALL_SWITCH)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern(" C ")
                .pattern("RWR")
                .unlockedBy(getHasName(Items.CLOCK), has(Items.CLOCK))
                .unlockedBy(getHasName(BlockInit.WALL_SWITCH), has(BlockInit.WALL_SWITCH))
                .save(recipeExporter);

        //medieval_1
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_1.block())
                .define('I', CommonTags.IRON_INGOTS)
                .define('T', Items.TORCH)
                .define('N', CommonTags.IRON_NUGGETS)
                .pattern(" N ")
                .pattern("ITI")
                .pattern(" I ")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), has(CommonTags.IRON_NUGGETS))
                .save(recipeExporter);

        //medieval_2
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_2.block())
                .define('I', CommonTags.IRON_INGOTS)
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("ITI")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .save(recipeExporter);

        //medieval_3
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_3.block())
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("PTP")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .save(recipeExporter);

        //medieval_4
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_4.block())
                .define('T', Items.TORCH)
                .define('W', Items.WHITE_WOOL)
                .define('P', ItemTags.PLANKS)
                .pattern("W")
                .pattern("T")
                .pattern("P")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .save(recipeExporter);

        //medieval_5
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_5.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), has(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), has(CommonTags.GOLD_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_6
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_6.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), has(CommonTags.IRON_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_7
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_7.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), has(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), has(CommonTags.GOLD_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_8
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_8.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), has(CommonTags.IRON_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_9
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_9.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), has(CommonTags.IRON_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_10
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_10.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), has(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), has(CommonTags.GOLD_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_11
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_11.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), has(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), has(CommonTags.GOLD_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_12
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_12.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), has(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), has(CommonTags.IRON_NUGGETS))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        // DIMMABLE LIGHT
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.DIMMABLE_LIGHT, 2)
                .define('Q', CommonTags.QUARTZ_BLOCKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern("QQQ")
                .pattern("GRG")
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), has(CommonTags.REDSTONE_DUSTS))
                .unlockedBy(hasTag(CommonTags.QUARTZ_BLOCKS), has(CommonTags.QUARTZ_BLOCKS))
                .save(recipeExporter);

        // EMERGENCY LIGHT
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.EMERGENCY_LIGHT)
                .define('I', CommonTags.IRON_INGOTS)
                .define('G', Items.GLOWSTONE)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .pattern("IRI")
                .pattern("IGI")
                .pattern("IDI")
                .unlockedBy(getHasName(Items.GLOWSTONE), has(Items.GLOWSTONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), has(CommonTags.REDSTONE_DUSTS))
                .save(recipeExporter);

        // LIGHT_SENSOR — crafted with daylight sensor + quartz + redstone
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.LIGHT_SENSOR)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern("QQQ")
                .pattern("RDR")
                .unlockedBy(getHasName(Blocks.DAYLIGHT_DETECTOR), has(Blocks.DAYLIGHT_DETECTOR))
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), has(CommonTags.REDSTONE_DUSTS))
                .save(recipeExporter);
    }
}
