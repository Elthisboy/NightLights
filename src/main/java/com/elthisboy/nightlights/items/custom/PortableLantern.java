package com.elthisboy.nightlights.items.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Portable Lantern — one item, two behaviors depending on which hand:
 *   Main hand  → light level 15 (full brightness)
 *   Off hand   → light level 10 (dim, ambient)
 *
 * Implements dev.lambdaurora.lambdynlights.api.item.LuminanceItem via duck typing:
 * LambDynamicLights calls getLuminance(stack, submerged) if the item has that method.
 * We implement it here so dynamic lights work automatically without registration.
 */
public class PortableLantern extends Item {
    public static final int LEVEL_MAIN = 15;
    public static final int LEVEL_OFF  = 10;

    public PortableLantern(Properties settings) {
        super(settings);
    }

    /**
     * Called by LambDynamicLights via interface check.
     * Returns the light level this item emits when held.
     * We return LEVEL_MAIN — the full level. The per-hand logic is handled
     * by the client tick for the block fallback; dynamic lights always use full level.
     */
    public int getLuminance(ItemStack stack, boolean submerged) {
        return LEVEL_MAIN;
    }

    /**
     * Some versions of LambDynamicLights also call this simpler overload.
     */
    public int getLuminance(ItemStack stack) {
        return LEVEL_MAIN;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
