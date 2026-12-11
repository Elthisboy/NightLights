package com.elthisboy.nightlights.recipe;

import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Teñir una luz en la mesa de trabajo, sin tener que colocarla primero.
 *
 * Una luz teñible mas un tinte cualquiera y sale la misma luz ya pintada, lista
 * para colocar. Es el mismo color que se consigue haciendole click al bloque
 * puesto, solo que asi se puede pintar todo un lote de una.
 *
 * El color viaja en el componente BLOCK_STATE, que es de vanilla, y BlockItem
 * lo aplica solo al colocar. Por eso no hacen falta 16 items por luz: sigue
 * habiendo uno solo, y el menu creativo no se llena de variantes.
 */
public class LightDyeRecipe extends CustomRecipe {

    /** Sin parametros: el JSON solo nombra el tipo. Cada loader lo registra. */
    public static final LightDyeRecipe INSTANCE = new LightDyeRecipe(CraftingBookCategory.MISC);
    public static final RecipeSerializer<LightDyeRecipe> SERIALIZER = new CustomRecipe.Serializer<>(category -> INSTANCE);

    public LightDyeRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** La luz teñible que hay en la mesa, o null si no hay exactamente una. */
    @Nullable
    private static ItemStack findLight(CraftingInput input) {
        ItemStack found = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (!(stack.getItem() instanceof BlockItem item)) continue;
            if (!DyeableNightLightBlock.isDyeable(item.getBlock())) continue;

            if (found != null) return null; // dos luces: no se sabe cual va
            found = stack;
        }
        return found;
    }

    /** El tinte que hay en la mesa, o null si no hay exactamente uno. */
    @Nullable
    private static DyeColor findDye(CraftingInput input) {
        DyeColor found = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (!(stack.getItem() instanceof DyeItem dyeItem)) continue;
            DyeColor dyeColor = dyeItem.getDyeColor();

            if (found != null) return null; // dos tintes: no se sabe cual gana
            found = dyeColor;
        }
        return found;
    }

    /** El color que ya tiene el item, que es blanco mientras nadie lo haya pintado. */
    private static DyeColor colorOf(ItemStack stack) {
        BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
        DyeColor color = props == null ? null : props.get(DyeableNightLightBlock.COLOR);
        return color == null ? DyeableNightLightBlock.DEFAULT : color;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack light = findLight(input);
        DyeColor dye = findDye(input);
        if (light == null || dye == null) return false;

        // Nada mas en la mesa: si sobra algo, esta receta no es la que va
        int used = 0;
        for (int i = 0; i < input.size(); i++) {
            if (!input.getItem(i).isEmpty()) used++;
        }
        if (used != 2) return false;

        // Repintar del mismo color solo gastaria el tinte
        return colorOf(light) != dye;
    }

    @Override
    public ItemStack assemble(CraftingInput input, net.minecraft.core.HolderLookup.Provider registries) {
        ItemStack light = findLight(input);
        DyeColor dye = findDye(input);
        if (light == null || dye == null) return ItemStack.EMPTY;

        ItemStack result = light.copyWithCount(1);
        BlockItemStateProperties props =
                result.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        result.set(DataComponents.BLOCK_STATE, props.with(DyeableNightLightBlock.COLOR, dye));
        return result;
    }


    @Override
    public RecipeSerializer<LightDyeRecipe> getSerializer() {
        return SERIALIZER;
    }
}
