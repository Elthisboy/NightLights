package com.elthisboy.nightlights.blocks;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;

/** Como decide una luz hacia donde queda orientada al colocarla. */
public enum Placement {

    /** Se pega a la cara del bloque en la que hiciste click. */
    CLICKED_FACE {
        @Override
        public Direction facing(BlockPlaceContext ctx) {
            return ctx.getClickedFace();
        }
    },

    /** Se apoya en el piso y mira hacia el jugador. Para candelabros y mesas. */
    HORIZONTAL {
        @Override
        public Direction facing(BlockPlaceContext ctx) {
            return ctx.getHorizontalDirection().getOpposite();
        }
    };

    public abstract Direction facing(BlockPlaceContext ctx);

    /**
     * Hacia donde queda el bloque que sostiene una luz colocada asi.
     *
     * Pegada a una cara, el apoyo es esa misma cara, o sea el lado contrario al
     * que mira. Apoyada en el piso, el apoyo siempre esta abajo.
     */
    public Direction support(Direction facing) {
        return this == HORIZONTAL ? Direction.DOWN : facing.getOpposite();
    }
}
