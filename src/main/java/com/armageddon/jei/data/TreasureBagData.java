package com.armageddon.jei.data;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class TreasureBagData {
    private final ResourceLocation bagItem;
    private final List<TreasureBagDrop> drops;

    public TreasureBagData(ResourceLocation bagItem, List<TreasureBagDrop> drops) {
        this.bagItem = bagItem;
        this.drops = drops;
    }

    public ResourceLocation getBagItem() {
        return bagItem;
    }

    public List<TreasureBagDrop> getDrops() {
        return drops;
    }
}
