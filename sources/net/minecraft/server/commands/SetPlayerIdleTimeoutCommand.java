package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/commands/SetPlayerIdleTimeoutCommand.class */
public class SetPlayerIdleTimeoutCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("setidletimeout").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument("minutes", IntegerArgument.integer(0)).executes(c -> {
            return setIdleTimeout((CommandSourceStack) c.getSource(), IntegerArgument.getInteger(c, "minutes"));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setIdleTimeout(final CommandSourceStack source, final int time) {
        source.getServer().setPlayerIdleTimeout(time);
        if (time > 0) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.setidletimeout.success", Integer.valueOf(time));
            }, true);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.setidletimeout.success.disabled");
            }, true);
        }
        return time;
    }
}
