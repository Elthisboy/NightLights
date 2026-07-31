package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.blocks.custom.AbstractNightLight;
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
            if (light.modelStyle() == LightCatalog.ModelStyle.HANDWRITTEN) continue;
            faceMounted(generators, light.block(), light.model(false), light.model(true));
        }

        // emergency_light tiene clase propia pero sigue la misma regla
        faceMounted(generators, BlockInit.EMERGENCY_LIGHT, "emergency_light_off", "emergency_light_on");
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
