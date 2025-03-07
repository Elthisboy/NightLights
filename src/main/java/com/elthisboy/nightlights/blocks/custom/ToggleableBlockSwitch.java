package com.elthisboy.nightlights.blocks.custom;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface ToggleableBlockSwitch {
    void toggleState(World world, BlockPos pos, BlockState state, boolean activate);
}
