package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import net.minecraft.client.color.block.BlockColor;

/**
 * Color de las luces teñibles segun el tintindex de cada cara. Ver
 * {@link TintIndex}: 0 se tiñe, 1 brilla (blanco), 2 se tiñe y brilla.
 */
public final class LightTints {
    private LightTints() {}

    public static BlockColor color() {
        return (state, level, pos, tintIndex) ->
                tintIndex == 1 ? -1 : DyeableNightLightBlock.tintOf(state);
    }
}
