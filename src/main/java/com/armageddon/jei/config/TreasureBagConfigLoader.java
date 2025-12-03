package com.armageddon.jei.config;

import com.armageddon.jei.data.*;
import com.google.gson.*;
import net.mcreator.armageddonmod.configuration.ArmageddonConfigConfiguration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class TreasureBagConfigLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FOLDER = "treasurebags";
    private static final String RESOURCE_PATH = "/data/armageddon_jei/treasurebags/";

    public static void loadAllConfigs(TreasureBagRegistry registry) {
        Path configDir = FMLPaths.CONFIGDIR.get().resolve("armageddon_jei").resolve(CONFIG_FOLDER);

        // Ensure config directory exists
        if (!Files.exists(configDir)) {
            try {
                Files.createDirectories(configDir);
                LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                        .info("Created config directory at {}", configDir);
            } catch (IOException e) {
                LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                        .error("Failed to create config directory", e);
                return;
            }
        }

        // Export default configs if they don't exist
        exportDefaultConfigs(configDir);

        // Load all configs from config directory
        loadFromConfigDir(registry, configDir);
    }

    private static List<String> discoverResourceFiles() {
        List<String> files = new ArrayList<>();

        try {
            // Get URL to the resource directory
            var url = TreasureBagConfigLoader.class.getResource(RESOURCE_PATH);

            if (url != null) {
                // Handle both file system (development) and JAR (production)
                if (url.getProtocol().equals("union")) {
                    // Development: read from file system
                    Path resourceDir = Paths.get(url.toURI());
                    try (var stream = Files.walk(resourceDir, 1)) {
                        stream.filter(path -> path.toString().endsWith(".json"))
                              .forEach(path -> files.add(path.getFileName().toString()));
                    }
                } else if (url.getProtocol().equals("jar")) {
                    // Production: read from JAR
                    var connection = url.openConnection();
                    if (connection instanceof java.net.JarURLConnection) {
                        var jarConnection = (java.net.JarURLConnection) connection;
                        try (var jarFile = jarConnection.getJarFile()) {
                            var entries = jarFile.entries();
                            String resourcePath = RESOURCE_PATH.substring(1); // Remove leading /

                            while (entries.hasMoreElements()) {
                                var entry = entries.nextElement();
                                String name = entry.getName();

                                // Check if it's in our directory and is a JSON file
                                if (name.startsWith(resourcePath) &&
                                    name.endsWith(".json") &&
                                    !name.equals(resourcePath)) {
                                    String fileName = name.substring(resourcePath.length());
                                    // Only direct children, not subdirectories
                                    if (!fileName.contains("/")) {
                                        files.add(fileName);
                                    }
                                }
                            }
                        }
                    }
                }

                LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                        .info("Discovered {} treasure bag config files in resources", files.size());
            } else {
                LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                        .warn("Could not find resource directory: {}", RESOURCE_PATH);
            }
        } catch (Exception e) {
            LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                    .error("Failed to discover resource files", e);
        }

        return files;
    }

    private static void exportDefaultConfigs(Path configDir) {
        // Export README file
        Path readmeFile = configDir.resolve("README.txt");
        if (!Files.exists(readmeFile)) {
            try (InputStream is = TreasureBagConfigLoader.class.getResourceAsStream(RESOURCE_PATH + "README.txt")) {
                if (is != null) {
                    Files.copy(is, readmeFile);
                    LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                            .info("Exported README.txt to config directory");
                }
            } catch (IOException e) {
                LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                        .error("Failed to export README.txt", e);
            }
        }

        // Dynamically discover treasure bag configs from resources
        List<String> treasureBagFiles = discoverResourceFiles();

        // Export all treasure bag configs
        for (String fileName : treasureBagFiles) {
            Path configFile = configDir.resolve(fileName);

            // Only create if it doesn't exist (don't overwrite user edits)
            if (!Files.exists(configFile)) {
                try (InputStream is = TreasureBagConfigLoader.class.getResourceAsStream(RESOURCE_PATH + fileName)) {
                    if (is != null) {
                        Files.copy(is, configFile);
                        LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                                .info("Exported default config: {}", fileName);
                    } else {
                        LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                                .warn("Could not find default config in resources: {}", fileName);
                    }
                } catch (IOException e) {
                    LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                            .error("Failed to export default config: {}", fileName, e);
                }
            }
        }
    }

    private static void loadFromConfigDir(TreasureBagRegistry registry, Path configDir) {
        try {
            Files.walk(configDir)
                    .filter(path -> path.toString().endsWith(".json"))
                    .forEach(path -> loadConfigFile(path, registry));
        } catch (IOException e) {
            LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                    .error("Failed to load treasure bag configs from config dir", e);
        }
    }

    private static void loadConfigFile(Path file, TreasureBagRegistry registry) {
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            TreasureBagData data = parseConfig(json);
            registry.register(data);

            LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                    .info("Loaded treasure bag config: {}", data.getBagItem().toString());

        } catch (Exception e) {
            LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                    .error("Failed to load config file: {}", file, e);
        }
    }

    private static TreasureBagData parseConfig(JsonObject json) {
        ResourceLocation bagItem = new ResourceLocation(json.get("bag_item").getAsString());
        ResourceLocation summonItem = json.has("summon_item") ? new ResourceLocation(json.get("summon_item").getAsString()): null;

        List<TreasureBagDrop> drops = new ArrayList<>();
        JsonArray dropsArray = json.getAsJsonArray("drops");
        int totalDrops = dropsArray.size();
        int filteredCount = 0;

        for (JsonElement element : dropsArray) {
            JsonObject dropObj = element.getAsJsonObject();
            TreasureBagDrop drop = parseDrop(dropObj);

            // Check if this drop should be included based on config flags
            if (shouldIncludeDrop(drop)) {
                drops.add(drop);
            } else {
                filteredCount++;
            }
        }

        if (filteredCount > 0) {
            LoggerFactory.getLogger(TreasureBagConfigLoader.class)
                    .info("Filtered {} of {} drops for {} based on Armageddon config settings",
                          filteredCount, totalDrops, bagItem);
        }

        return new TreasureBagData(bagItem, summonItem, drops);
    }

    private static boolean shouldIncludeDrop(TreasureBagDrop drop) {
        switch (drop.getConfigFlag()) {
            case WEAPONS_AND_ARTIFACTS:
                return ArmageddonConfigConfiguration.ARE_WEAPONS_AND_ARTIFACTS_DROP_FROM_TREASUREBAGS.get();
            case ORES:
                return ArmageddonConfigConfiguration.ARE_ORES_DROPPING_FROM_TREASUREBAGS.get();
            case NONE:
            default:
                return true;
        }
    }

    private static TreasureBagDrop parseDrop(JsonObject json) {
        ResourceLocation itemId = new ResourceLocation(json.get("item").getAsString());

        double chance = json.get("chance").getAsDouble();
        int minQty = json.has("min_quantity") ? json.get("min_quantity").getAsInt() : 1;
        int maxQty = json.has("max_quantity") ? json.get("max_quantity").getAsInt() : 1;

        String configFlagStr = json.has("config_flag") ? json.get("config_flag").getAsString() : "none";
        TreasureBagDrop.ConfigFlag configFlag = TreasureBagDrop.ConfigFlag.fromJson(configFlagStr);

        // Store ResourceLocation, not ItemStack - items might not be registered yet
        return new TreasureBagDrop(
                itemId,
                chance,
                minQty,
                maxQty,
                configFlag
        );
    }
}
