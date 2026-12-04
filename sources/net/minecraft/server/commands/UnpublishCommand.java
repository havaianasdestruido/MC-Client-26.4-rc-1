package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/commands/UnpublishCommand.class */
public class UnpublishCommand {
    private static final SimpleCommandExceptionType ERROR_NOT_PUBLISHED = new SimpleCommandExceptionType(Component.translatable("commands.unpublish.notPublished"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("unpublish").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)).executes(c -> {
            return unpublish((CommandSourceStack) c.getSource());
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int unpublish(final CommandSourceStack source) throws CommandSyntaxException {
        if (!source.getServer().unpublishServer()) {
            throw ERROR_NOT_PUBLISHED.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.unpublish.success");
        }, true);
        return 1;
    }
}
