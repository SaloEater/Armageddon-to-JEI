package com.armageddon.jei.jei;

import mezz.jei.api.recipe.RecipeType;
import net.minecraft.resources.ResourceLocation;

public class TreasureBagRecipeType {
    public static final RecipeType<TreasureBagRecipe> INSTANCE =
            RecipeType.create("armageddon_jei", "treasure_bag", TreasureBagRecipe.class);
}
