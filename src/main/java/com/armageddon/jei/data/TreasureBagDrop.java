package com.armageddon.jei.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public class TreasureBagDrop {
    private final ResourceLocation itemId;
    private final double chance;
    private final int minQuantity;
    private final int maxQuantity;
    private final ConfigFlag configFlag;

    public enum ConfigFlag {
        WEAPONS_AND_ARTIFACTS("weapons_and_artifacts"),
        ORES("ores"),
        NONE("none");

        private final String jsonKey;

        ConfigFlag(String jsonKey) {
            this.jsonKey = jsonKey;
        }

        public static ConfigFlag fromJson(String key) {
            for (ConfigFlag flag : values()) {
                if (flag.jsonKey.equals(key)) {
                    return flag;
                }
            }
            return NONE;
        }

        public String getJsonKey() {
            return jsonKey;
        }
    }

    public TreasureBagDrop(ResourceLocation itemId, double chance, int minQuantity, int maxQuantity, ConfigFlag configFlag) {
        this.itemId = itemId;
        this.chance = chance;
        this.minQuantity = minQuantity;
        this.maxQuantity = maxQuantity;
        this.configFlag = configFlag;
    }

    public ItemStack getItem() {
        // Lazy creation - resolve item when needed, not during config loading
        var item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) {
            org.slf4j.LoggerFactory.getLogger(TreasureBagDrop.class)
                    .warn("Could not find item: {}", itemId);
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, 1);
    }

    public ResourceLocation getItemId() {
        return itemId;
    }

    public double getChance() {
        return chance;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public int getMaxQuantity() {
        return maxQuantity;
    }

    public ConfigFlag getConfigFlag() {
        return configFlag;
    }

    public boolean isGuaranteed() {
        return chance >= 1.0;
    }

    public String getQuantityDisplay() {
        if (minQuantity == maxQuantity) {
            return String.valueOf(minQuantity);
        }
        return minQuantity + "-" + maxQuantity;
    }

    public String getChanceDisplay() {
        if (isGuaranteed()) {
            return "100%";
        }
        return String.format("%.1f%%", chance * 100);
    }
}
