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
import com.elthisboy.nightlights.compat.CompatRecipeProvider;
import com.elthisboy.nightlights.compat.CompatRecipeProvider.Recipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class NightLightsRecipeProvider extends CompatRecipeProvider {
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

    /** Entrada de cada version (ver compat.CompatRecipeProvider). */
    @Override
    protected void build(Recipes p) {
        buildAll(p, p.out());
    }

    @Override
    public String getName() {
        return "Night Lights recipes";
    }

    /** Las recetas, igual que antes; {@code p} da shaped/has del RecipeProvider de 26.x. */
    private static void buildAll(Recipes p, RecipeOutput recipeExporter) {
        //MODERN_LIGHT_0
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_0_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_0_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(hasTag(CommonTags.BLACK_DYES), p.hasAny(CommonTags.BLACK_DYES))
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_0.block()), p.hasAny(LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_1
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_1.block(), 2)
                .define('G', LightCatalog.MODERN_LIGHT_0.block())
                .pattern("GG")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_0.block()), p.hasAny(LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_1_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_1_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_1.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(hasTag(CommonTags.BLACK_DYES), p.hasAny(CommonTags.BLACK_DYES))
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_1.block()), p.hasAny(LightCatalog.MODERN_LIGHT_1.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_2
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_2_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_2_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_2.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_2.block()), p.hasAny(LightCatalog.MODERN_LIGHT_2.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_3
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("QG")
                .pattern("QG")
                .pattern("QG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_3_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_3_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_3.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_3.block()), p.hasAny(LightCatalog.MODERN_LIGHT_3.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_4
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("QGG")
                .pattern("QGG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_4_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_4_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_4.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_4.block()), p.hasAny(LightCatalog.MODERN_LIGHT_4.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_5
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_5_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_5_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_5.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_5.block()), p.hasAny(LightCatalog.MODERN_LIGHT_5.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_6
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern(" G ")
                .pattern(" G ")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_6_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_6_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_6.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_6.block()), p.hasAny(LightCatalog.MODERN_LIGHT_6.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_7
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_7.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .pattern("GG")
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_8
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GG")
                .pattern("QQ")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_8_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_8_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_8.block()), p.hasAny(LightCatalog.MODERN_LIGHT_8.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_9
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9.block(), 4)
                .define('G', LightCatalog.MODERN_LIGHT_8.block())
                .pattern("GG")
                .pattern("GG")
                .unlockedBy(hasTag(CommonTags.QUARTZ_GEMS), p.hasAny(CommonTags.QUARTZ_GEMS))
                .save(recipeExporter);

        //MODERN_LIGHT_9_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_9_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_9.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_9.block()), p.hasAny(LightCatalog.MODERN_LIGHT_9.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_11: tira LED
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_11.block(), 6)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .pattern("GGG")
                .pattern("QQQ")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_12: foco
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_12.block(), 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('N', Items.IRON_NUGGET)
                .pattern("NGN")
                .pattern("NNN")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //MODERN_LIGHT_13: aro
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_13.block(), 2)
                .define('L', LightCatalog.MODERN_LIGHT_0.block())
                .pattern(" L ")
                .pattern("L L")
                .pattern(" L ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_0.block()), p.hasAny(LightCatalog.MODERN_LIGHT_0.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_11_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_11_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_11.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_11.block()), p.hasAny(LightCatalog.MODERN_LIGHT_11.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_12_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_12_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_12.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_12.block()), p.hasAny(LightCatalog.MODERN_LIGHT_12.block()))
                .save(recipeExporter);

        //MODERN_LIGHT_13_DARK
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MODERN_LIGHT_13_DARK.block())
                .define('G', LightCatalog.MODERN_LIGHT_13.block())
                .define('Q', CommonTags.BLACK_DYES)
                .pattern(" Q ")
                .pattern("QGQ")
                .pattern(" Q ")
                .unlockedBy(Recipes.hasName(LightCatalog.MODERN_LIGHT_13.block()), p.hasAny(LightCatalog.MODERN_LIGHT_13.block()))
                .save(recipeExporter);

        // Teñido: una receta comun por luz y color, ademas de la especial (light_dye).
        // Asi JEI, EMI, REI y el libro de recetas la muestran sin plugin propio.
        for (net.minecraft.world.level.block.Block block :
                com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock.allDyeable()) {
            String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
            for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) {
                if (color == com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock.DEFAULT) continue;
                var components = net.minecraft.core.component.DataComponentPatch.builder()
                        .set(net.minecraft.core.component.DataComponents.BLOCK_STATE,
                                net.minecraft.world.item.component.BlockItemStateProperties.EMPTY
                                        .with(com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock.COLOR, color))
                        .build();
                p.shapelessOf(RecipeCategory.DECORATIONS, block, components)
                        .requires(block)
                        .requires(vanilla(color.getSerializedName() + "_dye"))
                        .group("nightlights_dye")
                        .unlockedBy(Recipes.hasName(block), p.hasAny(block))
                        .save(recipeExporter, NightLights.id("dye/" + path + "/" + color.getSerializedName()).toString());
            }
        }

        //MODERN_LIGHT_10
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.MODERN_LIGHT_10, 2)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .pattern("G  ")
                .pattern(" G ")
                .pattern("  G")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_RED
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_RED)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.RED_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_GREEN
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_GREEN)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.GREEN_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //WOODEN_LAMP_BLUE
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.WOODEN_LAMP_BLUE)
                .define('P', ItemTags.PLANKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.BLUE_DYES)
                .pattern("RPR")
                .pattern("PG ")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.GLOWSTONE_DUSTS), p.hasAny(CommonTags.GLOWSTONE_DUSTS))
                .save(recipeExporter);

        //CONTROL
        p.shapedOf(RecipeCategory.REDSTONE, ItemInit.CONTROL)
                .define('L', Items.LEVER)
                .define('S', Items.STONE)
                .define('R', CommonTags.REDSTONE_BLOCKS)
                .pattern(" SL")
                .pattern("SRS")
                .pattern("SSS")
                .unlockedBy(Recipes.hasName(Items.LEVER), p.hasAny(Items.LEVER))
                .unlockedBy(Recipes.hasName(Items.STONE), p.hasAny(Items.STONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_BLOCKS), p.hasAny(CommonTags.REDSTONE_BLOCKS))
                .save(recipeExporter);

        // Copiar un control a otro. Es una receta especial: la logica esta en
        // ControlCopyRecipe, el JSON solo la habilita.
        SpecialRecipeBuilder.special(category -> ControlCopyRecipe.INSTANCE)
                .save(recipeExporter, NightLights.id("control_copy").toString().toString());

        // Teñir una luz sin colocarla: luz teñible + tinte en la mesa.
        SpecialRecipeBuilder.special(category -> LightDyeRecipe.INSTANCE)
                .save(recipeExporter, NightLights.id("light_dye").toString().toString());

        //CABLE  (uno solo: guarda a que switch esta conectando, asi que no apila)
        p.shapedOf(RecipeCategory.REDSTONE, ItemInit.CABLE)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .define('C', CommonTags.COPPER_INGOTS)
                .pattern("RCR")
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), p.hasAny(CommonTags.REDSTONE_DUSTS))
                .unlockedBy(hasTag(CommonTags.COPPER_INGOTS), p.hasAny(CommonTags.COPPER_INGOTS))
                .save(recipeExporter);

        //WALL_SWITCH
        p.shapedOf(RecipeCategory.REDSTONE, BlockInit.WALL_SWITCH)
                .define('L', Items.LEVER)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern(" R ")
                .pattern(" L ")
                .pattern("QQQ")
                .unlockedBy(Recipes.hasName(Items.LEVER), p.hasAny(Items.LEVER))
                .unlockedBy(Recipes.hasName(Items.STONE), p.hasAny(Items.STONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_BLOCKS), p.hasAny(CommonTags.REDSTONE_BLOCKS))
                .save(recipeExporter);

        //SMART_WALL_SWITCH — un switch normal con un reloj encima
        p.shapedOf(RecipeCategory.REDSTONE, BlockInit.SMART_WALL_SWITCH)
                .define('C', Items.CLOCK)
                .define('W', BlockInit.WALL_SWITCH)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern(" C ")
                .pattern("RWR")
                .unlockedBy(Recipes.hasName(Items.CLOCK), p.hasAny(Items.CLOCK))
                .unlockedBy(Recipes.hasName(BlockInit.WALL_SWITCH), p.hasAny(BlockInit.WALL_SWITCH))
                .save(recipeExporter);

        //medieval_1
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_1.block())
                .define('I', CommonTags.IRON_INGOTS)
                .define('T', Items.TORCH)
                .define('N', CommonTags.IRON_NUGGETS)
                .pattern(" N ")
                .pattern("ITI")
                .pattern(" I ")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), p.hasAny(Items.TORCH))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), p.hasAny(CommonTags.IRON_NUGGETS))
                .save(recipeExporter);

        //medieval_2
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_2.block())
                .define('I', CommonTags.IRON_INGOTS)
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("ITI")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), p.hasAny(Items.TORCH))
                .save(recipeExporter);

        //medieval_3
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_3.block())
                .define('T', Items.TORCH)
                .define('P', ItemTags.PLANKS)
                .pattern("PPP")
                .pattern("PTP")
                .pattern("PPP")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), p.hasAny(Items.TORCH))
                .save(recipeExporter);

        //medieval_4
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_4.block())
                .define('T', Items.TORCH)
                .define('W', vanilla("white_wool"))
                .define('P', ItemTags.PLANKS)
                .pattern("W")
                .pattern("T")
                .pattern("P")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(Recipes.hasName(Items.TORCH), p.hasAny(Items.TORCH))
                .save(recipeExporter);

        //medieval_5
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_5.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), p.hasAny(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), p.hasAny(CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_6
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_6.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CGC")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), p.hasAny(CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_7
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_7.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), p.hasAny(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), p.hasAny(CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_8
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_8.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("NC")
                .pattern(" G")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), p.hasAny(CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_9
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_9.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), p.hasAny(CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_10
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_10.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CGC")
                .pattern("NCN")
                .pattern("NGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), p.hasAny(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), p.hasAny(CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_11
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_11.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.GOLD_NUGGETS)
                .define('G', CommonTags.GOLD_INGOTS)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(hasTag(CommonTags.GOLD_INGOTS), p.hasAny(CommonTags.GOLD_INGOTS))
                .unlockedBy(hasTag(CommonTags.GOLD_NUGGETS), p.hasAny(CommonTags.GOLD_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        //medieval_12
        p.shapedOf(RecipeCategory.DECORATIONS, LightCatalog.MEDIEVAL_LIGHT_12.block())
                .define('C', Items.CANDLE)
                .define('N', CommonTags.IRON_NUGGETS)
                .define('G', CommonTags.IRON_INGOTS)
                .pattern("CN ")
                .pattern("GCC")
                .pattern("GGN")
                .unlockedBy(hasTag(CommonTags.IRON_INGOTS), p.hasAny(CommonTags.IRON_INGOTS))
                .unlockedBy(hasTag(CommonTags.IRON_NUGGETS), p.hasAny(CommonTags.IRON_NUGGETS))
                .unlockedBy(Recipes.hasName(Items.CANDLE), p.hasAny(Items.CANDLE))
                .save(recipeExporter);

        // DIMMABLE LIGHT
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.DIMMABLE_LIGHT, 2)
                .define('Q', CommonTags.QUARTZ_BLOCKS)
                .define('G', CommonTags.GLOWSTONE_DUSTS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern("QQQ")
                .pattern("GRG")
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), p.hasAny(CommonTags.REDSTONE_DUSTS))
                .unlockedBy(hasTag(CommonTags.QUARTZ_BLOCKS), p.hasAny(CommonTags.QUARTZ_BLOCKS))
                .save(recipeExporter);

        // EMERGENCY LIGHT
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.EMERGENCY_LIGHT)
                .define('I', CommonTags.IRON_INGOTS)
                .define('G', Items.GLOWSTONE)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .pattern("IRI")
                .pattern("IGI")
                .pattern("IDI")
                .unlockedBy(Recipes.hasName(Items.GLOWSTONE), p.hasAny(Items.GLOWSTONE))
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), p.hasAny(CommonTags.REDSTONE_DUSTS))
                .save(recipeExporter);

        // LIGHT_SENSOR — crafted with daylight sensor + quartz + redstone
        p.shapedOf(RecipeCategory.DECORATIONS, BlockInit.LIGHT_SENSOR)
                .define('D', Blocks.DAYLIGHT_DETECTOR)
                .define('Q', CommonTags.QUARTZ_GEMS)
                .define('R', CommonTags.REDSTONE_DUSTS)
                .pattern("QQQ")
                .pattern("RDR")
                .unlockedBy(Recipes.hasName(Blocks.DAYLIGHT_DETECTOR), p.hasAny(Blocks.DAYLIGHT_DETECTOR))
                .unlockedBy(hasTag(CommonTags.REDSTONE_DUSTS), p.hasAny(CommonTags.REDSTONE_DUSTS))
                .save(recipeExporter);
    }

    /** Item vanilla por id: los nombres de campo de Items cambian entre versiones (DYE.red() / RED_DYE). */
    static net.minecraft.world.item.Item vanilla(String path) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(path));
    }
}
