package de.teamlapen.vampirism.recipes;

import de.teamlapen.vampirism.core.ModRecipes;
import de.teamlapen.vampirism.items.component.AppliedOilContent;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class CleanOilRecipe extends CustomRecipe {

    public CleanOilRecipe(@NotNull CraftingBookCategory category) {
        super(category);
    }

    private static Item getCleaningOilItem() {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse("kubejs:cleaning_oil"));
    }

    @Override
    public boolean matches(CraftingInput inventory, @NotNull Level level) {
        ItemStack tool = null;
        ItemStack cleaningOil = null;
        Item cleaningOilItem = getCleaningOilItem();

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() == cleaningOilItem) {
                    if (cleaningOil == null) {
                        cleaningOil = stack;
                    }
                } else if (AppliedOilContent.getAppliedOil(stack).isPresent()) {
                    if (tool != null) return false;
                    tool = stack;
                } else {
                    return false;
                }
            }
        }

        return tool != null && cleaningOil != null;
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput inventory, @NotNull HolderLookup.Provider provider) {
        ItemStack tool = ItemStack.EMPTY;

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && AppliedOilContent.getAppliedOil(stack).isPresent()) {
                tool = stack;
                break;
            }
        }

        ItemStack result = tool.copy();
        AppliedOilContent.remove(result);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int x, int y) {
        return x * y >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipes.CLEAN_OIL.get();
    }
}