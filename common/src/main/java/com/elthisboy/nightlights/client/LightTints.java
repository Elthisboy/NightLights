package com.elthisboy.nightlights.client;

import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Set;

/**
 * Las fuentes de color de las luces teñibles, una por tintindex (26.x pide una
 * lista en vez de una funcion que recibe el indice). Ver {@link TintIndex}:
 * 0 se tiñe, 1 brilla (blanco), 2 se tiñe y brilla.
 */
public final class LightTints {
    private LightTints() {}

    private static final BlockTintSource DYED = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return DyeableNightLightBlock.tintOf(state);
        }

        @Override
        public Set<Property<?>> relevantProperties() {
            return Set.of(DyeableNightLightBlock.COLOR);
        }
    };

    private static final BlockTintSource WHITE = state -> -1;

    public static List<BlockTintSource> sources() {
        return List.of(DYED, WHITE, DYED);
    }
}
