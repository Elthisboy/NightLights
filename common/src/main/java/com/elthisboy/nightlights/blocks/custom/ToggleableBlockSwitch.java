package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public interface ToggleableBlockSwitch {
    void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate);
}
