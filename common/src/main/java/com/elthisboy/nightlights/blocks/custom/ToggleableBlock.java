package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bloque que un WallSwitch, un LightSensor o el Control pueden encender/apagar.
 *
 * Toma ServerLevel a proposito: encender una luz escribe estado del mundo, asi
 * que solo puede pasar en el servidor. Que lo exija el tipo evita que se cuele
 * una llamada desde el cliente.
 */
public interface ToggleableBlock {
    void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate);
}
