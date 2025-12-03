package com.armageddon.jei.jei;

import com.armageddon.jei.data.TreasureBagData;
import com.armageddon.jei.data.TreasureBagDrop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class TreasureBagRecipe {
    private final TreasureBagData data;

    public TreasureBagRecipe(TreasureBagData data) {
        this.data = data;
    }

    public ItemStack getBagItem() {
        var item = ForgeRegistries.ITEMS.getValue(data.getBagItem());
        return new ItemStack(item);
    }

    public ItemStack getSummonItem() {
        ResourceLocation summonItem = data.getSummonItem();
        if (summonItem == null) {
            return ItemStack.EMPTY;
        }
        var item = ForgeRegistries.ITEMS.getValue(summonItem);
        return new ItemStack(item);
    }

    public List<TreasureBagDrop> getDrops() {
        return data.getDrops(); // Already filtered during config loading
    }
}
