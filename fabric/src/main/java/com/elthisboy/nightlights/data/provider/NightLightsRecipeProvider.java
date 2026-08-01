package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.recipe.ControlCopyRecipe;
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

    @Override
    public void buildRecipes(RecipeOutput recipeExporter) {
        //MODERN_LIGHT_0
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .unlockedBy(getHasName(Items.GLOWSTONE_DUST), has(Items.GLOWSTONE_DUST))
                .save(recipeExporter);

        //MODERN_LIGHT_0_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(Items.BLACK_DYE), has(Items.BLACK_DYE))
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
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(Items.BLACK_DYE), has(Items.BLACK_DYE))
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_1.block()), has(LightCatalog.MODERN_LIGHT_1.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_2
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_2_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_2.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_2.block()), has(LightCatalog.MODERN_LIGHT_2.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_3
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern("QG")
                .pattern("QG")
                .pattern("QG")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_3_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_3.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_3.block()), has(LightCatalog.MODERN_LIGHT_3.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_4
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern("QGG")
                .pattern("QGG")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_4_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_4.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_4.block()), has(LightCatalog.MODERN_LIGHT_4.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_5
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern("GGG")
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_5_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_5.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_5.block()), has(LightCatalog.MODERN_LIGHT_5.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_6
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern(" G ")
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_6_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_6.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_6.block()), has(LightCatalog.MODERN_LIGHT_6.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_7
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_7.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .pattern("GG")
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_8
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8.block(), 2)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .pattern("GG")
                .pattern("QQ")
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_8_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .define('Q', Items.BLACK_DYE)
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
                .unlockedBy(getHasName(Items.QUARTZ), has(Items.QUARTZ))
                .save(recipeExporter);

        //MODERN_LIGHT_9_DARK
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_9.block())
                .define('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(getHasName(LightCatalog.MODERN_LIGHT_9.block()), has(LightCatalog.MODERN_LIGHT_9.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_10
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_10, 2)
                .define('G', Items.GLOWSTONE_DUST)
                .pattern("G  ")
                .pattern(" G ")
                .pattern("  G")
                .unlockedBy(getHasName(Items.GLOWSTONE_DUST), has(Items.GLOWSTONE_DUST))
                .save(recipeExporter);

        //WOODEN_LAMP_RED
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_RED)
                .define('P', ItemTags.PLANKS)
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Items.RED_DYE)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(getHasName(Items.GLOWSTONE_DUST), has(Items.GLOWSTONE_DUST))
                .save(recipeExporter);

        //WOODEN_LAMP_GREEN
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_GREEN)
                .define('P', ItemTags.PLANKS)
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Items.GREEN_DYE)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(getHasName(Items.GLOWSTONE_DUST), has(Items.GLOWSTONE_DUST))
                .save(recipeExporter);

        //WOODEN_LAMP_BLUE
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_BLUE)
                .define('P', ItemTags.PLANKS)
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Items.BLUE_DYE)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(getHasName(Items.GLOWSTONE_DUST), has(Items.GLOWSTONE_DUST))
                .save(recipeExporter);

        //CONTROL
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ItemInit.CONTROL)
                .define('L', Items.LEVER)
                .define('S', Items.STONE)
                .define('R', Blocks.REDSTONE_BLOCK)
                .pattern(" SL")
                .pattern("SRS")
                .pattern("SSS")
                .unlockedBy(getHasName(Items.LEVER), has(Items.LEVER))
                .unlockedBy(getHasName(Items.STONE), has(Items.STONE))
                .unlockedBy(getHasName(Blocks.REDSTONE_BLOCK), has(Blocks.REDSTONE_BLOCK))
                .save(recipeExporter);

        // Copiar un control a otro. Es una receta especial: la logica esta en
        // ControlCopyRecipe, el JSON solo la habilita.
        SpecialRecipeBuilder.special(ControlCopyRecipe::new)
                .save(recipeExporter, NightLights.id("control_copy").toString());

        //CABLE  (uno solo: guarda a que switch esta conectando, asi que no apila)
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ItemInit.CABLE)
                .define('R', Items.REDSTONE)
                .define('C', Items.COPPER_INGOT)
                .pattern("RCR")
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(recipeExporter);

        //WALL_SWITCH
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, BlockInit.WALL_SWITCH)
                .define('L', Items.LEVER)
                .define('Q', Items.QUARTZ)
                .define('R', Items.REDSTONE)
                .pattern(" R ")
                .pattern(" L ")
                .pattern("QQQ")
                .unlockedBy(getHasName(Items.LEVER), has(Items.LEVER))
                .unlockedBy(getHasName(Items.STONE), has(Items.STONE))
                .unlockedBy(getHasName(Blocks.REDSTONE_BLOCK), has(Blocks.REDSTONE_BLOCK))
                .save(recipeExporter);

        //medieval_1
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_1.block())
                .define('I', Items.IRON_INGOT)
                .define('T', Items.TORCH)
                .define('N', Items.IRON_NUGGET)
                .pattern(" N ")
                .pattern("ITI")
                .pattern(" I ")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .unlockedBy(getHasName(Items.IRON_NUGGET), has(Items.IRON_NUGGET))
                .save(recipeExporter);

        //medieval_2
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_2.block())
                .define('I', Items.IRON_INGOT)
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("ITI")
                .pattern("PPP")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .save(recipeExporter);

        //medieval_3
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_3.block())
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("PTP")
                .pattern("PPP")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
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
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .save(recipeExporter);

        //medieval_5
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_5.block())
                .define('C', Items.CANDLE)
                .define('N', Items.GOLD_NUGGET)
                .define('G', Items.GOLD_INGOT)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(getHasName(Items.GOLD_INGOT), has(Items.GOLD_INGOT))
                .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_6
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_6.block())
                .define('C', Items.CANDLE)
                .define('N', Items.IRON_NUGGET)
                .define('G', Items.IRON_INGOT)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.IRON_NUGGET), has(Items.IRON_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_7
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_7.block())
                .define('C', Items.CANDLE)
                .define('N', Items.GOLD_NUGGET)
                .define('G', Items.GOLD_INGOT)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(getHasName(Items.GOLD_INGOT), has(Items.GOLD_INGOT))
                .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_8
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_8.block())
                .define('C', Items.CANDLE)
                .define('N', Items.IRON_NUGGET)
                .define('G', Items.IRON_INGOT)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.IRON_NUGGET), has(Items.IRON_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_9
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_9.block())
                .define('C', Items.CANDLE)
                .define('N', Items.IRON_NUGGET)
                .define('G', Items.IRON_INGOT)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.IRON_NUGGET), has(Items.IRON_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_10
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_10.block())
                .define('C', Items.CANDLE)
                .define('N', Items.GOLD_NUGGET)
                .define('G', Items.GOLD_INGOT)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(getHasName(Items.GOLD_INGOT), has(Items.GOLD_INGOT))
                .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_11
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_11.block())
                .define('C', Items.CANDLE)
                .define('N', Items.GOLD_NUGGET)
                .define('G', Items.GOLD_INGOT)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(getHasName(Items.GOLD_INGOT), has(Items.GOLD_INGOT))
                .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        //medieval_12
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_12.block())
                .define('C', Items.CANDLE)
                .define('N', Items.IRON_NUGGET)
                .define('G', Items.IRON_INGOT)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .unlockedBy(getHasName(Items.IRON_NUGGET), has(Items.IRON_NUGGET))
                .unlockedBy(getHasName(Items.CANDLE), has(Items.CANDLE))
                .save(recipeExporter);

        // DIMMABLE LIGHT
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.DIMMABLE_LIGHT, 2)
                .define('Q', Items.QUARTZ_BLOCK)
                .define('G', Items.GLOWSTONE_DUST)
                .define('R', Items.REDSTONE)
                .pattern("QQQ")
                .pattern("GRG")
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .unlockedBy(getHasName(Items.QUARTZ_BLOCK), has(Items.QUARTZ_BLOCK))
                .save(recipeExporter);

        // EMERGENCY LIGHT
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.EMERGENCY_LIGHT)
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLOWSTONE)
                .define('R', Items.REDSTONE)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .pattern("IRI")
                .pattern("IGI")
                .pattern("IDI")
                .unlockedBy(getHasName(Items.GLOWSTONE), has(Items.GLOWSTONE))
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .save(recipeExporter);

        // LIGHT_SENSOR — crafted with daylight sensor + quartz + redstone
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockInit.LIGHT_SENSOR)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .define('Q', Items.QUARTZ)
                .define('R', Items.REDSTONE)
                .pattern("QQQ")
                .pattern("RDR")
                .unlockedBy(getHasName(Blocks.DAYLIGHT_DETECTOR), has(Blocks.DAYLIGHT_DETECTOR))
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .save(recipeExporter);
    }
}
