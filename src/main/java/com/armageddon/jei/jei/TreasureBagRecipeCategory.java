package com.armageddon.jei.jei;

import com.armageddon.jei.data.TreasureBagDrop;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

import static net.mcreator.armageddonmod.init.ArmageddonModModItems.ARION_TREASUREBAG;

public class TreasureBagRecipeCategory implements IRecipeCategory<TreasureBagRecipe> {
    private final IDrawable background;
    private final IGuiHelper guiHelper;
    private IDrawable icon;

    public TreasureBagRecipeCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        // 180x130 background for up to ~42 drops (7 columns × 6 rows)
        this.background = guiHelper.createBlankDrawable(180, 130);
    }

    @Override
    public RecipeType<TreasureBagRecipe> getRecipeType() {
        return TreasureBagRecipeType.INSTANCE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.armageddon_jei.treasure_bag.title");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        // Lazy initialization - create icon when first requested (after items are registered)
        if (icon == null) {
            icon = createTreasureBagIcon();
        }
        return icon;
    }

    private IDrawable createTreasureBagIcon() {
        var arionBag = ARION_TREASUREBAG.get();
        return guiHelper.createDrawableItemStack(new ItemStack(arionBag));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, TreasureBagRecipe recipe, IFocusGroup focuses) {
        // Input: The treasure bag itself
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 10).addItemStack(recipe.getBagItem());
        // Input: The summoning item
        ItemStack summonItem = recipe.getSummonItem();
        if (!summonItem.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 28).addItemStack(summonItem);
        }

        // Outputs: All possible drops
        List<TreasureBagDrop> drops = recipe.getDrops();

        int x = 46;
        int y = 10;
        int slotSize = 18;
        int slotsPerRow = 7;

        for (int i = 0; i < drops.size(); i++) {
            TreasureBagDrop drop = drops.get(i);

            int slotX = x + (i % slotsPerRow) * slotSize;
            int slotY = y + (i / slotsPerRow) * slotSize;

            // Create stack with average quantity for display
            ItemStack stack = drop.getItem().copy();
            int avgQty = (drop.getMinQuantity() + drop.getMaxQuantity()) / 2;
            stack.setCount(Math.max(1, avgQty));

            builder.addSlot(RecipeIngredientRole.OUTPUT, slotX, slotY).addItemStack(stack).addTooltipCallback((recipeSlotView, tooltip) -> {
                // Add quantity range
                if (drop.getMinQuantity() != drop.getMaxQuantity() || drop.getMinQuantity() != 1) {
                    tooltip.add(Component.literal("Quantity: " + drop.getQuantityDisplay()));
                }

                // Add chance percentage
                tooltip.add(Component.literal("Chance: " + drop.getChanceDisplay()).withStyle(drop.isGuaranteed() ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
            });
        }
    }

    @Override
    public void draw(TreasureBagRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        // Draw title with truncation if needed
        var font = Minecraft.getInstance().font;
        var title = recipe.getBagItem().getDisplayName();

        int leftPadding = 10;
        int rightPadding = 10;
        int maxWidth = background.getWidth() - leftPadding - rightPadding;

        // Truncate with ellipsis if text is too long
        String titleText = title.getString();
        if (font.width(titleText) > maxWidth) {
            titleText = font.plainSubstrByWidth(titleText, maxWidth - font.width("...")) + "...";
        }

        guiGraphics.drawString(font, Component.literal(titleText), leftPadding, 0, 0x404040, false);
    }
}
