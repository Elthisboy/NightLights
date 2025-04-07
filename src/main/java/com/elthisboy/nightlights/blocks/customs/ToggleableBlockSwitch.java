package com.elthisboy.nightlights.blocks.customs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ToggleableBlockSwitch {
    void toggleState(Level world, BlockPos pos, BlockState state, boolean activate);
}
