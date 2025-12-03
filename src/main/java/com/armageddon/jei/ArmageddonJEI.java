package com.armageddon.jei;

import com.armageddon.jei.command.ReloadTreasureBagsCommand;
import com.armageddon.jei.config.TreasureBagConfigLoader;
import com.armageddon.jei.data.TreasureBagRegistry;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(ArmageddonJEI.MODID)
public class ArmageddonJEI {
    public static final String MODID = "armageddon_jei";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static TreasureBagRegistry registry;

    public ArmageddonJEI() {
        var modBus = MinecraftForge.EVENT_BUS;
        modBus.register(this);

        LOGGER.info("Armageddon JEI Integration initializing...");

        // Initialize registry and load configs early, before JEI plugin methods are called
        registry = new TreasureBagRegistry();
        TreasureBagConfigLoader.loadAllConfigs(registry);

        LOGGER.info("Loaded {} treasure bag configurations", registry.size());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ReloadTreasureBagsCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onAddReloadListener(AddReloadListenerEvent event) {
        // React to /reload command by reloading treasure bag configs
        event.addListener((preparationBarrier, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor) -> {
            return preparationBarrier.wait(null).thenRunAsync(() -> {
                LOGGER.info("Server reloading - reloading treasure bag configurations...");
                reloadConfigs();
            }, gameExecutor);
        });
    }

    public static TreasureBagRegistry getRegistry() {
        return registry;
    }

    public static void reloadConfigs() {
        if (registry == null) {
            registry = new TreasureBagRegistry();
        }
        registry.clear();
        TreasureBagConfigLoader.loadAllConfigs(registry);
        LOGGER.info("Reloaded {} treasure bag configurations", registry.size());
    }
}
