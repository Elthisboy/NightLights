package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public interface ToggleableBlock {
    void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate);
}
