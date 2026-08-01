package com.elthisboy.nightlights.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Que una luz no quede flotando en el aire.
 *
 * Una luz del mod es una pieza fina pegada a una pared, a un techo o apoyada en
 * el piso: sin nada detras se ve como si levitara. Estas dos comprobaciones son
 * las mismas que usa vanilla para las antorchas de pared.
 *
 * Esta suelto y no en una clase base porque los bloques que lo necesitan no
 * comparten padre: unos heredan de AbstractNightLight y otros de Block.
 */
public final class LightSupport {

    private LightSupport() {}

    /** Si hay una cara firme del lado en el que la luz se apoya. */
    public static boolean canSurvive(LevelReader level, BlockPos pos, @Nullable Direction support) {
        if (support == null) return true; // se sostiene sola

        BlockPos anchor = pos.relative(support);
        return level.getBlockState(anchor).isFaceSturdy(level, anchor, support.getOpposite());
    }

    /**
     * Devuelve aire si desaparecio el bloque que la sostenia, que es como
     * Minecraft entiende "esto se cae"; al reemplazarla por aire la suelta como
     * item en vez de borrarla.
     *
     * Devuelve null si no hay nada que hacer, para que quien llame siga con su
     * updateShape normal.
     */
    @Nullable
    public static BlockState dropIfUnsupported(BlockState state, Direction changed, LevelAccessor level,
                                               BlockPos pos, @Nullable Direction support) {
        if (support == null || changed != support) return null;
        return canSurvive(level, pos, support) ? null : Blocks.AIR.defaultBlockState();
    }
}
