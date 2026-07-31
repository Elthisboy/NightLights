package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.blocks.custom.AbstractNightLight;
import com.elthisboy.nightlights.blocks.custom.WoodenLamp;
import com.elthisboy.nightlights.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Genera los blockstates de las luces que siguen la regla de montaje por cara.
 *
 * No genera modelos: los ~130 modelos de bloque e item son geometria hecha en
 * Blockbench, o sea arte, no boilerplate. Se escriben a mano y se quedan como
 * estan.
 *
 * Las luces con ModelStyle.HANDWRITTEN tampoco se generan; el motivo esta
 * documentado en ese enum.
 */
public class NightLightsProvider extends FabricModelProvider {

    public NightLightsProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        for (LightCatalog light : LightCatalog.values()) {
            switch (light.modelStyle()) {
                case FACE_MOUNTED, FACE_MOUNTED_DARK ->
                        faceMounted(generators, light.block(), light.model(false), light.model(true));
                case HORIZONTAL ->
                        horizontal(generators, light.block(), light.model(false), light.model(true),
                                AbstractNightLight.ACTIVATED);
                case HANDWRITTEN -> { }
            }
        }

        // emergency_light tiene clase propia pero sigue la regla de montaje por cara
        faceMounted(generators, BlockInit.EMERGENCY_LIGHT, "emergency_light_off", "emergency_light_on");

        // Las lamparas de madera se apoyan en el piso, como las velas.
        // WoodenLamp declara su propia property ACTIVATED, no la de AbstractNightLight.
        horizontal(generators, BlockInit.WOODEN_LAMP_RED,   "wooden_lamp_red_off",   "wooden_lamp_red_on",   WoodenLamp.ACTIVATED);
        horizontal(generators, BlockInit.WOODEN_LAMP_GREEN, "wooden_lamp_green_off", "wooden_lamp_green_on", WoodenLamp.ACTIVATED);
        horizontal(generators, BlockInit.WOODEN_LAMP_BLUE,  "wooden_lamp_blue_off",  "wooden_lamp_blue_on",  WoodenLamp.ACTIVATED);
    }

    /**
     * Blockstate de una luz que se pega a la cara donde hiciste click.
     *
     * La rotacion por cara es siempre la misma: UP sin rotar, DOWN x180,
     * NORTH x90, SOUTH x270, WEST x90+y270, EAST x90+y90.
     */
    private static void faceMounted(BlockModelGenerators generators, Block block,
                                    String offModel, String onModel) {
        // El modelo de item ya existe hecho a mano en Blockbench. Sin esto,
        // vanilla emite uno automatico apuntando a block/<id>, que ni siquiera
        // existe (los modelos reales son <id>_off / <id>_on).
        generators.skipAutoItemBlock(block);

        ResourceLocation off = model(offModel);
        ResourceLocation on  = model(onModel);
        var r90  = VariantProperties.Rotation.R90;
        var r180 = VariantProperties.Rotation.R180;
        var r270 = VariantProperties.Rotation.R270;

        generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.properties(AbstractNightLight.FACING, AbstractNightLight.ACTIVATED)
                        .select(Direction.UP,    false, variant(off, null, null))
                        .select(Direction.UP,    true,  variant(on,  null, null))
                        .select(Direction.DOWN,  false, variant(off, r180, null))
                        .select(Direction.DOWN,  true,  variant(on,  r180, null))
                        .select(Direction.NORTH, false, variant(off, r90,  null))
                        .select(Direction.NORTH, true,  variant(on,  r90,  null))
                        .select(Direction.SOUTH, false, variant(off, r270, null))
                        .select(Direction.SOUTH, true,  variant(on,  r270, null))
                        .select(Direction.WEST,  false, variant(off, r90,  r270))
                        .select(Direction.WEST,  true,  variant(on,  r90,  r270))
                        .select(Direction.EAST,  false, variant(off, r90,  r90))
                        .select(Direction.EAST,  true,  variant(on,  r90,  r90))));
    }

    /**
     * Blockstate de una luz que se apoya en el piso y mira al jugador: cuatro
     * caras horizontales rotadas en Y (NORTH 0, EAST 90, SOUTH 180, WEST 270).
     *
     * UP y DOWN se emiten igual que NORTH aunque no se puedan colocar asi.
     * Minecraft valida TODOS los estados posibles al cargar recursos, no solo
     * los alcanzables, y si falta uno loguea un warning por cada combinacion de
     * las demas properties: en este mod eran 456 warnings en cada arranque.
     */
    private static void horizontal(BlockModelGenerators generators, Block block,
                                   String offModel, String onModel, BooleanProperty activated) {
        generators.skipAutoItemBlock(block);

        ResourceLocation off = model(offModel);
        ResourceLocation on  = model(onModel);
        var r90  = VariantProperties.Rotation.R90;
        var r180 = VariantProperties.Rotation.R180;
        var r270 = VariantProperties.Rotation.R270;

        generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.properties(BlockStateProperties.FACING, activated)
                        .select(Direction.NORTH, false, variant(off, null, null))
                        .select(Direction.NORTH, true,  variant(on,  null, null))
                        .select(Direction.EAST,  false, variant(off, null, r90))
                        .select(Direction.EAST,  true,  variant(on,  null, r90))
                        .select(Direction.SOUTH, false, variant(off, null, r180))
                        .select(Direction.SOUTH, true,  variant(on,  null, r180))
                        .select(Direction.WEST,  false, variant(off, null, r270))
                        .select(Direction.WEST,  true,  variant(on,  null, r270))
                        // Inalcanzables al colocar, pero el validador los exige
                        .select(Direction.UP,    false, variant(off, null, null))
                        .select(Direction.UP,    true,  variant(on,  null, null))
                        .select(Direction.DOWN,  false, variant(off, null, null))
                        .select(Direction.DOWN,  true,  variant(on,  null, null))));
    }

    private static Variant variant(ResourceLocation model,
                                   VariantProperties.Rotation x,
                                   VariantProperties.Rotation y) {
        Variant v = Variant.variant().with(VariantProperties.MODEL, model);
        if (x != null) v = v.with(VariantProperties.X_ROT, x);
        if (y != null) v = v.with(VariantProperties.Y_ROT, y);
        return v;
    }

    private static ResourceLocation model(String name) {
        return NightLights.id("block/" + name);
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        // Los modelos de item son arte hecha en Blockbench; no se generan.
    }
}
