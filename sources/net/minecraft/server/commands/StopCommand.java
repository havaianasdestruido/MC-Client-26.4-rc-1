package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/commands/StopCommand.class */
public class StopCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("stop").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)).executes(c -> {
            ((CommandSourceStack) c.getSource()).sendSuccess(() -> {
                return Component.translatable("commands.stop.stopping");
            }, true);
            ((CommandSourceStack) c.getSource()).getServer().halt(false);
            return 1;
        }));
    }
}
