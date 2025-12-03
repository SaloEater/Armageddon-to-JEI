package com.armageddon.jei.data;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class TreasureBagData {
    private final ResourceLocation bagItem;
    private final ResourceLocation summonItem;
    private final List<TreasureBagDrop> drops;

    public TreasureBagData(ResourceLocation bagItem, ResourceLocation summonItem, List<TreasureBagDrop> drops) {
        this.bagItem = bagItem;
        this.summonItem = summonItem;
        this.drops = drops;
    }

    public ResourceLocation getBagItem() {
        return bagItem;
    }

    public List<TreasureBagDrop> getDrops() {
        return drops;
    }

    public ResourceLocation getSummonItem() {
        return summonItem;
    }
}
