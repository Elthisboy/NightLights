package com.elthisboy.nightlights.items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Portable Lantern — A handheld light source.
 *   Main hand  → light level 15 (full brightness)
 *   Off hand   → light level 10 (dim, ambient)
 *
 * LambDynamicLights compatibility:
 *   LambDynamicLights v4 is data-driven — no Java registration needed.
 *   If installed, it reads assets/nightlights/dynamiclights/item/lantern.json automatically.
 *   If NOT installed, the NightLights client tick uses the LightSource block fallback.
 *
 *   We also expose getLuminance() methods for older LambDynamicLights versions
 *   that check for them via duck typing / interface.
 */
public class PortableLantern extends Item {

    public static final int LEVEL_MAIN = 15;
    public static final int LEVEL_OFF  = 10;

    public PortableLantern(Properties properties) {
        super(properties);
    }

    /**
     * Called by LambDynamicLights via interface check (duck typing).
     * Returns the light level this item emits when held.
     */
    public int getLuminance(ItemStack stack, boolean submerged) {
        return LEVEL_MAIN;
    }

    /** Some versions of LambDynamicLights call this simpler overload. */
    public int getLuminance(ItemStack stack) {
        return LEVEL_MAIN;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
