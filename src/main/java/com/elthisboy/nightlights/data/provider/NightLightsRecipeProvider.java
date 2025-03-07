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
















        System.out.println("🎨 TODO GENERADO!!");

    }
}
