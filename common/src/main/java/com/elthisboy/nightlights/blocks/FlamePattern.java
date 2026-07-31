package com.elthisboy.nightlights.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Donde salen las llamas de una luz de fuego.
 *
 * Cada vela tiene su propio arreglo de velas encendidas, asi que esto es lo
 * unico que las distingue una de otra ademas del hitbox.
 */
@FunctionalInterface
public interface FlamePattern {

    void spawn(Level level, BlockPos pos, BlockState state, Direction facing);

    private static void flame(Level level, double x, double y, double z, double speed) {
        level.addParticle(ParticleTypes.FLAME, x, y, z, 0, speed, 0);
    }

    /** Candelabro de pared con dos velas, a los costados segun el eje. */
    FlamePattern WALL_PAIR = (level, pos, state, facing) -> {
        double x  = pos.getX() + 0.88, y  = pos.getY() + 0.95, z  = pos.getZ() + 0.5;
        double x2 = pos.getX() + 0.13, y2 = pos.getY() + 0.95, z2 = pos.getZ() + 0.5;
        double x3 = pos.getX() + 0.5,  y3 = pos.getY() + 0.95, z3 = pos.getZ() + 0.88;
        double x4 = pos.getX() + 0.5,  y4 = pos.getY() + 0.95, z4 = pos.getZ() + 0.13;
        switch (facing) {
            case NORTH, SOUTH -> {
                flame(level, x,  y,  z,  0.005);
                flame(level, x2, y2, z2, 0.005);
            }
            case EAST, WEST -> {
                flame(level, x3, y3, z3, 0.005);
                flame(level, x4, y4, z4, 0.005);
            }
            default -> {}
        }
    };

    /** Cuatro velas en cuadrado sobre una mesa baja. */
    FlamePattern TABLE_QUAD = (level, pos, state, facing) -> {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.85, z = pos.getZ() + 0.5;
        flame(level, x - 0.25, y, z - 0.25, 0.005);
        flame(level, x + 0.25, y, z + 0.25, 0.005);
        flame(level, x - 0.25, y, z + 0.25, 0.005);
        flame(level, x + 0.25, y, z - 0.25, 0.005);
    };

    /** Arana colgante: tres brazos en las caras laterales, cuatro arriba y abajo. */
    FlamePattern CHANDELIER = (level, pos, state, facing) -> {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.75;
        double z = pos.getZ() + 0.5;
        switch (facing) {
            case NORTH -> {
                flame(level, x,       y + 0.2, z - 0.115, 0.005);
                flame(level, x + 0.4, y + 0.2, z + 0.2,   0.005);
                flame(level, x - 0.4, y + 0.2, z + 0.2,   0.005);
            }
            case SOUTH -> {
                flame(level, x,       y + 0.2, z + 0.115, 0.005);
                flame(level, x + 0.4, y + 0.2, z - 0.2,   0.005);
                flame(level, x - 0.4, y + 0.2, z - 0.2,   0.005);
            }
            case EAST -> {
                flame(level, x + 0.115, y + 0.2, z,       0.005);
                flame(level, x - 0.2,   y + 0.2, z + 0.4, 0.005);
                flame(level, x - 0.2,   y + 0.2, z - 0.4, 0.005);
            }
            case WEST -> {
                flame(level, x - 0.115, y + 0.2, z,       0.005);
                flame(level, x + 0.2,   y + 0.2, z + 0.4, 0.005);
                flame(level, x + 0.2,   y + 0.2, z - 0.4, 0.005);
            }
            case UP -> {
                flame(level, x + 0.4, y + 0.5, z,       0.006);
                flame(level, x - 0.4, y + 0.5, z,       0.005);
                flame(level, x,       y + 0.5, z + 0.4, 0.002);
                flame(level, x,       y + 0.5, z - 0.4, 0.003);
            }
            case DOWN -> {
                flame(level, x + 0.4, y + 0.1, z,       0.004);
                flame(level, x - 0.4, y + 0.1, z,       0.002);
                flame(level, x,       y + 0.1, z + 0.4, 0.006);
                flame(level, x,       y + 0.1, z - 0.4, 0.003);
            }
        }
    };

    /** Candelabro alto de cuatro velas a distintas alturas segun la orientacion. */
    FlamePattern TALL_QUAD = (level, pos, state, facing) -> {
        double x = pos.getX(), y = pos.getY(), z = pos.getZ();
        switch (facing) {
            case NORTH -> {
                flame(level, x + 0.125, y + 1,    z + 0.5,   0.006);
                flame(level, x + 0.85,  y + 1.2,  z + 0.5,   0.005);
                flame(level, x + 0.5,   y + 0.8,  z + 0.85,  0.002);
                flame(level, x + 0.5,   y + 0.65, z + 0.125, 0.0003);
            }
            case SOUTH -> {
                flame(level, x + 0.125, y + 1.2,  z + 0.5,   0.006);
                flame(level, x + 0.85,  y + 1,    z + 0.5,   0.005);
                flame(level, x + 0.5,   y + 0.65, z + 0.85,  0.002);
                flame(level, x + 0.5,   y + 0.8,  z + 0.125, 0.0003);
            }
            case EAST -> {
                flame(level, x + 0.125, y + 0.8,  z + 0.5,   0.006);
                flame(level, x + 0.85,  y + 0.65, z + 0.5,   0.005);
                flame(level, x + 0.5,   y + 1.2,  z + 0.85,  0.002);
                flame(level, x + 0.5,   y + 1,    z + 0.125, 0.0003);
            }
            case WEST -> {
                flame(level, x + 0.125, y + 0.65, z + 0.5,   0.006);
                flame(level, x + 0.85,  y + 0.8,  z + 0.5,   0.005);
                flame(level, x + 0.5,   y + 1,    z + 0.85,  0.002);
                flame(level, x + 0.5,   y + 1.2,  z + 0.125, 0.0003);
            }
            default -> {}
        }
    };
}
