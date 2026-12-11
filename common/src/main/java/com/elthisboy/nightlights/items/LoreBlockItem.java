package com.elthisboy.nightlights.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** BlockItem que muestra unas lineas fijas de descripcion en el tooltip. */
public class LoreBlockItem extends BlockItem {

    private final List<Component> lore;

    public LoreBlockItem(Block block, Properties properties, List<Component> lore) {
        super(block, properties);
        this.lore = List.copyOf(lore);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            java.util.function.Consumer<Component> lines, TooltipFlag flag) {
        lore.forEach(lines);
    }
}
