package com.elthisboy.nightlights.client;

import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * Hace que la parte encendida de una luz se dibuje a brillo pleno.
 *
 * NeoForge lee esto del propio JSON con neoforge_data. Fabric no tiene nada
 * equivalente, asi que hay que envolver el modelo ya horneado y volver a emitir
 * sus caras con un material emissive.
 *
 * Cuales son esas caras viene marcado en el tintindex, que es el unico dato por
 * cara que sobrevive al horneado. Ver {@link TintIndex}.
 *
 * Si el jugador tiene un renderer que no soporta esto, el mod sigue andando: se
 * dibuja como antes, sin brillo.
 */
public class EmissiveModel extends ForwardingBakedModel {

    /** null si el renderer de turno no ofrece materiales. */
    private static RenderMaterial emissiveMaterial;

    private static final RenderContext.QuadTransform GLOW = quad -> {
        if (emissiveMaterial != null && TintIndex.isEmissive(quad.colorIndex())) {
            quad.material(emissiveMaterial);
        }
        return true;
    };

    public EmissiveModel(BakedModel wrapped) {
        this.wrapped = wrapped;
    }

    /**
     * Prepara el material una sola vez. Devuelve false si no hay renderer, para
     * que ni valga la pena envolver los modelos.
     */
    public static boolean prepare() {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        if (renderer == null) return false;
        emissiveMaterial = renderer.materialFinder().emissive(true).find();
        return true;
    }

    @Override
    public boolean isVanillaAdapter() {
        // Sin esto Minecraft toma el atajo de dibujar el modelo tal cual y las
        // transformaciones no llegan a correr
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        context.pushTransform(GLOW);
        super.emitBlockQuads(view, state, pos, random, context);
        context.popTransform();
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext context) {
        context.pushTransform(GLOW);
        super.emitItemQuads(stack, random, context);
        context.popTransform();
    }
}
