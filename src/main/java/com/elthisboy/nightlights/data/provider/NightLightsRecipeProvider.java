package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.block.Blocks;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;

import java.util.concurrent.CompletableFuture;

public class NightLightsRecipeProvider extends FabricRecipeProvider {
    public NightLightsRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void generate(RecipeExporter recipeExporter) {
        System.out.println("🎨 Generando recipes...");
        //MODERN_LIGHT_0
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_0,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern(" G ")
                .pattern("QQQ")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .criterion(FabricRecipeProvider.hasItem(Items.GLOWSTONE_DUST), conditionsFromItem(Items.GLOWSTONE_DUST))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_0_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_0_DARK)
                .input('G', BlockInit.MODERN_LIGHT_0)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(Items.BLACK_DYE), conditionsFromItem(Items.BLACK_DYE))
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_0), conditionsFromItem(BlockInit.MODERN_LIGHT_0))
                .offerTo(recipeExporter);


        //MODERN_LIGHT_1
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_1,2)
                .input('G', BlockInit.MODERN_LIGHT_0)
                .pattern("GG")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_0), conditionsFromItem(BlockInit.MODERN_LIGHT_0))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_1_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_1_DARK)
                .input('G', BlockInit.MODERN_LIGHT_1)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(Items.BLACK_DYE), conditionsFromItem(Items.BLACK_DYE))
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_1), conditionsFromItem(BlockInit.MODERN_LIGHT_1))
                .offerTo(recipeExporter);


        //MODERN_LIGHT_2
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_2,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern("GGG")
                .pattern("QQQ")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_2_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_2_DARK)
                .input('G', BlockInit.MODERN_LIGHT_2)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_2), conditionsFromItem(BlockInit.MODERN_LIGHT_2))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_3
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_3,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern("QG")
                .pattern("QG")
                .pattern("QG")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_3_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_3_DARK)
                .input('G', BlockInit.MODERN_LIGHT_3)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_3), conditionsFromItem(BlockInit.MODERN_LIGHT_3))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_4
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_4,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern("QGG")
                .pattern("QGG")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_4_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_4_DARK)
                .input('G', BlockInit.MODERN_LIGHT_4)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_4), conditionsFromItem(BlockInit.MODERN_LIGHT_4))
                .offerTo(recipeExporter);


        //MODERN_LIGHT_5
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_5,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern("GGG")
                .pattern("GGG")
                .pattern("QQQ")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_5_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_5_DARK)
                .input('G', BlockInit.MODERN_LIGHT_5)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_5), conditionsFromItem(BlockInit.MODERN_LIGHT_5))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_6
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_6,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern(" G ")
                .pattern(" G ")
                .pattern("QQQ")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_6_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_6_DARK)
                .input('G', BlockInit.MODERN_LIGHT_6)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_6), conditionsFromItem(BlockInit.MODERN_LIGHT_6))
                .offerTo(recipeExporter);


        //MODERN_LIGHT_7
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_7,2)
                .input('G', Items.GLOWSTONE_DUST)
                .pattern("GG")
                .pattern("GG")
                .pattern("GG")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);




        //MODERN_LIGHT_8
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_8,2)
                .input('G', Items.GLOWSTONE_DUST)
                .input('Q', Items.QUARTZ)
                .pattern("GG")
                .pattern("QQ")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_8_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_8_DARK)
                .input('G', BlockInit.MODERN_LIGHT_8)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_8), conditionsFromItem(BlockInit.MODERN_LIGHT_8))
                .offerTo(recipeExporter);


        //MODERN_LIGHT_9
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_9,4)
                .input('G', BlockInit.MODERN_LIGHT_8)
                .pattern("GG")
                .pattern("GG")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        //MODERN_LIGHT_9_DARK
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_9_DARK)
                .input('G', BlockInit.MODERN_LIGHT_9)
                .input('Q', Items.BLACK_DYE)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .criterion(FabricRecipeProvider.hasItem(BlockInit.MODERN_LIGHT_9), conditionsFromItem(BlockInit.MODERN_LIGHT_9))
                .offerTo(recipeExporter);


        //MODERN_LIGHT_10
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_10,2)
                .input('G', Items.GLOWSTONE_DUST)
                .pattern("G  ")
                .pattern(" G ")
                .pattern("  G")
                .criterion(FabricRecipeProvider.hasItem(Items.GLOWSTONE_DUST), conditionsFromItem(Items.GLOWSTONE_DUST))
                .offerTo(recipeExporter);




        //WOODEN_LAMP_RED
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_RED)
                .input('P', ItemTags.PLANKS)
                .input('G', Items.GLOWSTONE_DUST)
                .input('R', Items.RED_DYE)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.GLOWSTONE_DUST), conditionsFromItem(Items.GLOWSTONE_DUST))
                .offerTo(recipeExporter);


        //WOODEN_LAMP_GREEN
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_GREEN)
                .input('P', ItemTags.PLANKS)
                .input('G', Items.GLOWSTONE_DUST)
                .input('R', Items.GREEN_DYE)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.GLOWSTONE_DUST), conditionsFromItem(Items.GLOWSTONE_DUST))
                .offerTo(recipeExporter);


        //WOODEN_LAMP_BLUE
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_BLUE)
                .input('P', ItemTags.PLANKS)
                .input('G', Items.GLOWSTONE_DUST)
                .input('R', Items.BLUE_DYE)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.GLOWSTONE_DUST), conditionsFromItem(Items.GLOWSTONE_DUST))
                .offerTo(recipeExporter);

        //CONTROL
        ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, ItemInit.CONTROL)
                .input('L', Items.LEVER)
                .input('S', Items.STONE)
                .input('R', Blocks.REDSTONE_BLOCK)
                .pattern(" SL")
                .pattern("SRS")
                .pattern("SSS")
                .criterion(FabricRecipeProvider.hasItem(Items.LEVER), conditionsFromItem(Items.LEVER))
                .criterion(FabricRecipeProvider.hasItem(Items.STONE), conditionsFromItem(Items.STONE))
                .criterion(FabricRecipeProvider.hasItem(Blocks.REDSTONE_BLOCK), conditionsFromItem(Blocks.REDSTONE_BLOCK))
                .offerTo(recipeExporter);



        //WALL_SWITCH
        ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, BlockInit.WALL_SWITCH)
                .input('L', Items.LEVER)
                .input('Q', Items.QUARTZ)
                .input('R', Items.REDSTONE)
                .pattern(" R ")
                .pattern(" L ")
                .pattern("QQQ")
                .criterion(FabricRecipeProvider.hasItem(Items.LEVER), conditionsFromItem(Items.LEVER))
                .criterion(FabricRecipeProvider.hasItem(Items.STONE), conditionsFromItem(Items.STONE))
                .criterion(FabricRecipeProvider.hasItem(Blocks.REDSTONE_BLOCK), conditionsFromItem(Blocks.REDSTONE_BLOCK))
                .offerTo(recipeExporter);

        //medieval_1
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_1)
                .input('I', Items.IRON_INGOT)
                .input('T', Items.TORCH)
                .input('N', Items.IRON_NUGGET)
                .pattern(" N ")
                .pattern("ITI")
                .pattern(" I ")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.TORCH), conditionsFromItem(Items.TORCH))
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_NUGGET), conditionsFromItem(Items.IRON_NUGGET))
                .offerTo(recipeExporter);


        //medieval_2
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_2)
                .input('I', Items.IRON_INGOT)
                .input('T', Items.TORCH)
                .input('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("ITI")
                .pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.TORCH), conditionsFromItem(Items.TORCH))
                .offerTo(recipeExporter);


        //medieval_3
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_3)
                .input('T', Items.TORCH)
                .input('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("PTP")
                .pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.TORCH), conditionsFromItem(Items.TORCH))
                .offerTo(recipeExporter);

        //medieval_4
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_4)
                .input('T', Items.TORCH)
                .input('W', Items.WHITE_WOOL)
                .input('P', ItemTags.PLANKS)
                .pattern("W")
                .pattern("T")
                .pattern("P")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.TORCH), conditionsFromItem(Items.TORCH))
                .offerTo(recipeExporter);

        //medieval_5
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_5)
                .input('C', Items.CANDLE)
                .input('N', Items.GOLD_NUGGET)
                .input('G', Items.GOLD_INGOT)
                .pattern("CGC")
                .pattern("NGN")
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_INGOT), conditionsFromItem(Items.GOLD_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_NUGGET), conditionsFromItem(Items.GOLD_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);


        //medieval_6
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_6)
                .input('C', Items.CANDLE)
                .input('N', Items.IRON_NUGGET)
                .input('G', Items.IRON_INGOT)
                .pattern("CGC")
                .pattern("NGN")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_NUGGET), conditionsFromItem(Items.IRON_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);

        //medieval_7
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_7)
                .input('C', Items.CANDLE)
                .input('N', Items.GOLD_NUGGET)
                .input('G', Items.GOLD_INGOT)
                .pattern("NC")
                .pattern(" G")
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_INGOT), conditionsFromItem(Items.GOLD_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_NUGGET), conditionsFromItem(Items.GOLD_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);

        //medieval_8
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_8)
                .input('C', Items.CANDLE)
                .input('N', Items.IRON_NUGGET)
                .input('G', Items.IRON_INGOT)
                .pattern("NC")
                .pattern(" G")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_NUGGET), conditionsFromItem(Items.IRON_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);


        //medieval_9
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_9)
                .input('C', Items.CANDLE)
                .input('N', Items.IRON_NUGGET)
                .input('G', Items.IRON_INGOT)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_NUGGET), conditionsFromItem(Items.IRON_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);

        //medieval_10
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_10)
                .input('C', Items.CANDLE)
                .input('N', Items.GOLD_NUGGET)
                .input('G', Items.GOLD_INGOT)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_INGOT), conditionsFromItem(Items.GOLD_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_NUGGET), conditionsFromItem(Items.GOLD_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);



        //medieval_11
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_11)
                .input('C', Items.CANDLE)
                .input('N', Items.GOLD_NUGGET)
                .input('G', Items.GOLD_INGOT)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_INGOT), conditionsFromItem(Items.GOLD_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.GOLD_NUGGET), conditionsFromItem(Items.GOLD_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);


        //medieval_12
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.MEDIEVAL_LIGHT_12)
                .input('C', Items.CANDLE)
                .input('N', Items.IRON_NUGGET)
                .input('G', Items.IRON_INGOT)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
                .criterion(FabricRecipeProvider.hasItem(Items.IRON_NUGGET), conditionsFromItem(Items.IRON_NUGGET))
                .criterion(FabricRecipeProvider.hasItem(Items.CANDLE), conditionsFromItem(Items.CANDLE))
                .offerTo(recipeExporter);














        // DIMMABLE LIGHT
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.DIMMABLE_LIGHT, 2)
                .input('Q', Items.QUARTZ_BLOCK)
                .input('G', Items.GLOWSTONE_DUST)
                .input('R', Items.REDSTONE)
                .pattern("QQQ")
                .pattern("GRG")
                .criterion(FabricRecipeProvider.hasItem(Items.REDSTONE), conditionsFromItem(Items.REDSTONE))
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ_BLOCK), conditionsFromItem(Items.QUARTZ_BLOCK))
                .offerTo(recipeExporter);

        // EMERGENCY LIGHT
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.EMERGENCY_LIGHT)
                .input('I', Items.IRON_INGOT)
                .input('G', Items.GLOWSTONE)
                .input('R', Items.REDSTONE)
                .input('D', Blocks.DAYLIGHT_DETECTOR)
                .pattern("IRI")
                .pattern("IGI")
                .pattern("IDI")
                .criterion(FabricRecipeProvider.hasItem(Items.GLOWSTONE), conditionsFromItem(Items.GLOWSTONE))
                .criterion(FabricRecipeProvider.hasItem(Items.REDSTONE), conditionsFromItem(Items.REDSTONE))
                .offerTo(recipeExporter);

        // LIGHT_SENSOR — crafted with daylight sensor + quartz + redstone
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, BlockInit.LIGHT_SENSOR)
                .input('D', Blocks.DAYLIGHT_DETECTOR)
                .input('Q', Items.QUARTZ)
                .input('R', Items.REDSTONE)
                .pattern("QQQ")
                .pattern("RDR")
                .criterion(FabricRecipeProvider.hasItem(Blocks.DAYLIGHT_DETECTOR), conditionsFromItem(Blocks.DAYLIGHT_DETECTOR))
                .criterion(FabricRecipeProvider.hasItem(Items.REDSTONE), conditionsFromItem(Items.REDSTONE))
                .offerTo(recipeExporter);

        System.out.println("Done!");
    }
}
