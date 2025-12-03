package com.armageddon.jei.jei;

import com.armageddon.jei.ArmageddonJEI;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.stream.Collectors;

@JeiPlugin
public class ArmageddonJEIPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(ArmageddonJEI.MODID, "plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        // Register treasure bag category
        registration.addRecipeCategories(
                new TreasureBagRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Ensure registry is initialized
        var registry = ArmageddonJEI.getRegistry();
        if (registry == null) {
            com.mojang.logging.LogUtils.getLogger().error("TreasureBagRegistry is null during JEI recipe registration!");
            return;
        }

        // Convert TreasureBagData to JEI recipes
        List<TreasureBagRecipe> recipes = registry.getAll().stream()
                .map(TreasureBagRecipe::new)
                .collect(Collectors.toList());

        registration.addRecipes(TreasureBagRecipeType.INSTANCE, recipes);

        com.mojang.logging.LogUtils.getLogger().info("Registered {} treasure bag recipes with JEI", recipes.size());
    }
}
