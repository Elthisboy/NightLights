package com.elthisboy.nightlights.recipe;

import com.elthisboy.nightlights.items.custom.Control;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Copiar un Control a otro.
 *
 * Pone en la mesa un control con luces y otro vacio: el vacio sale con la
 * misma lista y el original vuelve intacto, asi que se puede repartir el mismo
 * mando entre varios jugadores sin rehacer el cableado.
 *
 * El serializer se registra en cada loader; la logica es esta y es compartida.
 */
public class ControlCopyRecipe extends CustomRecipe {

    /** Sin parametros: el JSON solo nombra el tipo. Cada loader lo registra. */
    public static final ControlCopyRecipe INSTANCE = new ControlCopyRecipe(CraftingBookCategory.MISC);
    public static final RecipeSerializer<ControlCopyRecipe> SERIALIZER = new CustomRecipe.Serializer<>(category -> INSTANCE);

    public ControlCopyRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack source = ItemStack.EMPTY;
        ItemStack target = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (!(stack.getItem() instanceof Control)) return false;

            if (Control.getLights(stack).isEmpty()) {
                if (!target.isEmpty()) return false; // dos vacios: no hay nada que copiar
                target = stack;
            } else {
                if (!source.isEmpty()) return false; // dos con luces: no se sabe cual manda
                source = stack;
            }
        }

        return !source.isEmpty() && !target.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, net.minecraft.core.HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof Control && !Control.getLights(stack).isEmpty()) {
                // El resultado es una copia del que tiene la lista
                return stack.copyWithCount(1);
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Devuelve el control original a la mesa: la receta copia, no consume.
     * El vacio si se gasta, porque es el que se convierte en el resultado.
     */
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof Control && !Control.getLights(stack).isEmpty()) {
                remaining.set(i, stack.copy());
            }
        }
        return remaining;
    }


    @Override
    public RecipeSerializer<ControlCopyRecipe> getSerializer() {
        return SERIALIZER;
    }
}
