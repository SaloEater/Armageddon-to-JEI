package com.armageddon.jei.command;

import com.armageddon.jei.ArmageddonJEI;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ReloadTreasureBagsCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("reloadtreasurebags")
                        .requires(source -> source.hasPermission(2)) // Op level 2
                        .executes(context -> {

                            // Reload all configs
                            ArmageddonJEI.reloadConfigs();

                            int count = ArmageddonJEI.getRegistry().size();
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Reloaded " + count + " treasure bag configurations. You can also use /reload to reload these configs."),
                                    true
                            );

                            return 1;
                        })
        );
    }
}
