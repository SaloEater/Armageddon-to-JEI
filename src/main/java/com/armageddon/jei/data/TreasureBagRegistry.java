package com.armageddon.jei.data;

import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class TreasureBagRegistry {
    private final Map<ResourceLocation, TreasureBagData> bags = new HashMap<>();

    public void register(TreasureBagData data) {
        bags.put(data.getBagItem(), data);
    }

    public TreasureBagData get(ResourceLocation bagItem) {
        return bags.get(bagItem);
    }

    public Collection<TreasureBagData> getAll() {
        return bags.values();
    }

    public void clear() {
        bags.clear();
    }

    public int size() {
        return bags.size();
    }
}
