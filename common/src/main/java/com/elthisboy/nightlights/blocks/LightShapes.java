package com.elthisboy.nightlights.blocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * Los seis hitboxes de una luz, uno por cara a la que se puede pegar.
 *
 * Las luces existentes traen los seis explicitos porque no todas son
 * rotaciones limpias de la de arriba: por ejemplo modern_light_3 tiene WEST y
 * EAST con ejes distintos. Se conservan tal cual para no cambiar hitboxes en
 * mundos ya construidos.
 *
 * Para luces nuevas conviene {@link #rotated}, que deriva las seis caras de
 * una sola caja y no deja lugar a ese tipo de inconsistencia.
 */
public final class LightShapes {

    private LightShapes() {}

    /** Los seis hitboxes explicitos, en unidades de pixel (0-16). */
    public static Map<Direction, VoxelShape> of(VoxelShape up, VoxelShape down,
                                                VoxelShape north, VoxelShape south,
                                                VoxelShape west, VoxelShape east) {
        return Map.of(
                Direction.UP, up,
                Direction.DOWN, down,
                Direction.NORTH, north,
                Direction.SOUTH, south,
                Direction.WEST, west,
                Direction.EAST, east);
    }

    /** El mismo hitbox para las seis caras. */
    public static Map<Direction, VoxelShape> uniform(VoxelShape shape) {
        return of(shape, shape, shape, shape, shape, shape);
    }

    /**
     * Deriva las seis caras rotando una caja definida para UP, es decir apoyada
     * sobre la cara inferior del bloque. Pensado para luces nuevas.
     */
    public static Map<Direction, VoxelShape> rotated(double x1, double y1, double z1,
                                                     double x2, double y2, double z2) {
        return of(
                Block.box(x1, y1, z1, x2, y2, z2),
                Block.box(x1, 16 - y2, z1, x2, 16 - y1, z2),
                Block.box(x1, z1, 16 - y2, x2, z2, 16 - y1),
                Block.box(x1, z1, y1, x2, z2, y2),
                Block.box(16 - y2, z1, x1, 16 - y1, z2, x2),
                Block.box(y1, z1, x1, y2, z2, x2));
    }

    /** Atajo: {@code Block.box} con nombre corto, para que la tabla se lea. */
    public static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
        return Block.box(x1, y1, z1, x2, y2, z2);
    }

    // ── Formas usadas por el catalogo ─────────────────────────────────────────
    // Copiadas literal de las clases que existian antes, para que los hitboxes
    // no cambien en mundos ya construidos. Varias luces comparten forma.

    /** Domo chico de techo. modern_light_0 / 6 / 8. */
    public static final Map<Direction, VoxelShape> SMALL_DOME = of(
            box(5, 0, 5, 11,  5, 11), box(5, 11, 5, 11, 16, 11),
            box(5, 5, 11, 11, 11, 16), box(5, 5, 0, 11, 11,  5),
            box(11, 5, 5, 16, 11, 11), box(0, 5, 5,  5, 11, 11));

    /** Panel cuadrado fino. modern_light_1. */
    public static final Map<Direction, VoxelShape> FLAT_PANEL = of(
            box(3, 0, 3, 13,  4, 13), box(3, 12, 3, 13, 16, 13),
            box(3, 3, 12, 13, 13, 16), box(3, 3, 0, 13, 13,  4),
            box(12, 3, 3, 16, 13, 13), box(0, 3, 3,  4, 13, 13));

    /** Barra ancha en X. modern_light_2. */
    public static final Map<Direction, VoxelShape> WIDE_BAR = of(
            box(1, 0, 5, 15,  3, 11), box(1, 13, 5, 15, 16, 11),
            box(1, 5, 13, 15, 11, 16), box(1, 5, 0, 15, 11,  3),
            box(13, 5, 1, 16, 11, 15), box(0, 5, 1,  3, 11, 15));

    /** Barra larga en Z. modern_light_3. */
    public static final Map<Direction, VoxelShape> LONG_BAR = of(
            box(5, 0, 1, 11,  3, 15), box(5, 13, 1, 11, 16, 15),
            box(5, 1, 13, 11, 15, 16), box(5, 1, 0, 11, 15,  3),
            box(13, 1, 5, 16, 15, 11), box(0, 5, 1,  3, 11, 15));

    /** Panel grande. modern_light_4 / 9. */
    public static final Map<Direction, VoxelShape> BIG_PANEL = of(
            box(1, 0, 1, 15,  3, 15), box(1, 13, 1, 15, 16, 15),
            box(1, 1, 13, 15, 15, 16), box(1, 1, 0, 15, 15,  3),
            box(13, 1, 1, 16, 15, 15), box(0, 1, 1,  3, 15, 15));

    /** Barra de pared a pared. modern_light_5. */
    public static final Map<Direction, VoxelShape> FULL_BAR = of(
            box(0, 0, 5, 16,  3, 11), box(0, 13, 5, 16, 16, 11),
            box(0, 5, 13, 16, 11, 16), box(0, 5, 0, 16, 11,  3),
            box(13, 5, 0, 16, 11, 16), box(0, 5, 0,  3, 11, 16));

    /** Columna que cruza el bloque entero. modern_light_7. */
    public static final Map<Direction, VoxelShape> PILLAR = of(
            box(5, 0, 5, 11, 16, 11), box(5, 0, 5, 11, 16, 11),
            box(5, 5, 0, 11, 11, 16), box(5, 5, 0, 11, 11, 16),
            box(0, 5, 5, 16, 11, 11), box(0, 5, 5, 16, 11, 11));

    /** Farol colgante. medieval_light_1 / 2 / 9 / 10. */
    public static final Map<Direction, VoxelShape> LANTERN = of(
            box(3, 0, 3, 13, 16, 13), box(3, 0, 3, 13, 16, 13),
            box(3, 3, 0, 13, 13, 16), box(3, 3, 0, 13, 13, 16),
            box(3, 3, 0, 13, 13, 16), box(3, 3, 0, 13, 13, 16));

    /** Caja de madera. medieval_light_3. */
    public static final Map<Direction, VoxelShape> BOX_LANTERN = of(
            box(2, 0, 2, 14, 12, 14), box(2, 4, 2, 14, 16, 14),
            box(2, 2, 4, 14, 14, 16), box(2, 2, 0, 14, 14, 12),
            box(4, 2, 2, 16, 14, 14), box(0, 2, 2, 12, 14, 14));

    /** Farol alto. medieval_light_4. */
    public static final Map<Direction, VoxelShape> TALL_LANTERN = of(
            box(2, 0, 2, 14, 16, 14), box(2, 0, 2, 14, 16, 14),
            box(2, 2, 0, 14, 14, 16), box(2, 2, 0, 14, 14, 16),
            box(0, 2, 2, 16, 14, 14), box(0, 2, 2, 16, 14, 14));

    /** Bloque casi completo. medieval_light_5 / 6 / 11 / 12. */
    public static final Map<Direction, VoxelShape> FULL_BLOCK = uniform(box(1, 0, 1, 15, 16, 15));

    /** Mesa baja. medieval_light_7 / 8. */
    public static final Map<Direction, VoxelShape> LOW_TABLE = uniform(box(1, 0, 1, 15, 12, 15));

    /** Tira LED, larga y fina (1.5 de alto). modern_light_11. */
    public static final Map<Direction, VoxelShape> LED_STRIP = rotated(1, 0, 6, 15, 1.5, 10);

    /** Foco: base y cuerpo con la lente arriba. modern_light_12. */
    public static final Map<Direction, VoxelShape> SPOTLIGHT = rotated(4, 0, 4, 12, 6.5, 12);

    /** Aro cuadrado. modern_light_13. */
    public static final Map<Direction, VoxelShape> RING = rotated(2, 0, 2, 14, 1.5, 14);
}
