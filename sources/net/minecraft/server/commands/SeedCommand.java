package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:net/minecraft/server/commands/SeedCommand.class */
public class SeedCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final boolean checkPermissions) {
        dispatcher.register(Commands.literal("seed").requires(Commands.hasPermission(checkPermissions ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL)).executes(c -> {
            long seed = ((CommandSourceStack) c.getSource()).getLevel().getSeed();
            Component seedText = ComponentUtils.copyOnClickText(String.valueOf(seed));
            ((CommandSourceStack) c.getSource()).sendSuccess(() -> {
                return Component.translatable("commands.seed.success", seedText);
            }, false);
            return (int) seed;
        }));
    }
}
