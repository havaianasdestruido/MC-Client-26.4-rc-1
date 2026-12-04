package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;

/* loaded from: client (1).jar:net/minecraft/server/commands/WhitelistCommand.class */
public class WhitelistCommand {
    private static final SimpleCommandExceptionType ERROR_ALREADY_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.whitelist.alreadyOn"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_DISABLED = new SimpleCommandExceptionType(Component.translatable("commands.whitelist.alreadyOff"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_WHITELISTED = new SimpleCommandExceptionType(Component.translatable("commands.whitelist.add.failed"));
    private static final SimpleCommandExceptionType ERROR_NOT_WHITELISTED = new SimpleCommandExceptionType(Component.translatable("commands.whitelist.remove.failed"));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_NOT_WHITELISTED_PLAYERS = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        PlayerList list = server.getPlayerList();
        return SuggestionContext.suggest(list.getPlayers().stream().map((v0) -> {
            return v0.nameAndId();
        }).filter(nameAndId -> {
            return !list.getWhiteList().isWhiteListed(nameAndId);
        }).map((v0) -> {
            return v0.name();
        }), builder);
    });
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_WHITELISTED_PLAYERS = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggest(server.getPlayerList().getWhiteListNames(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("whitelist").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.literal("on").executes(c -> {
            return enableWhitelist((CommandSourceStack) c.getSource());
        })).then(Commands.literal("off").executes(c2 -> {
            return disableWhitelist((CommandSourceStack) c2.getSource());
        })).then(Commands.literal("list").executes(c3 -> {
            return showList((CommandSourceStack) c3.getSource());
        })).then(Commands.literal("add").then(Commands.argument("targets", GameProfileArgument.gameProfile()).suggests(SUGGEST_NOT_WHITELISTED_PLAYERS).executes(c4 -> {
            return addPlayers((CommandSourceStack) c4.getSource(), GameProfileArgument.getGameProfiles(c4, "targets"));
        }))).then(Commands.literal("remove").then(Commands.argument("targets", GameProfileArgument.gameProfile()).suggests(SUGGEST_WHITELISTED_PLAYERS).executes(c5 -> {
            return removePlayers((CommandSourceStack) c5.getSource(), GameProfileArgument.getGameProfiles(c5, "targets"));
        }))).then(Commands.literal("reload").executes(c6 -> {
            return reload((CommandSourceStack) c6.getSource());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int reload(final CommandSourceStack source) {
        source.getServer().getPlayerList().reloadWhiteList();
        source.sendSuccess(() -> {
            return Component.translatable("commands.whitelist.reloaded");
        }, true);
        source.getServer().kickUnlistedPlayers();
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addPlayers(final CommandSourceStack source, final Collection<NameAndId> targets) throws CommandSyntaxException {
        UserWhiteList list = source.getServer().getPlayerList().getWhiteList();
        int success = 0;
        for (NameAndId target : targets) {
            if (!list.isWhiteListed(target)) {
                UserWhiteListEntry entry = new UserWhiteListEntry(target);
                list.add(entry);
                source.sendSuccess(() -> {
                    return Component.translatable("commands.whitelist.add.success", Component.literal(target.name()));
                }, true);
                success++;
            }
        }
        if (success == 0) {
            throw ERROR_ALREADY_WHITELISTED.create();
        }
        return success;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removePlayers(final CommandSourceStack source, final Collection<NameAndId> targets) throws CommandSyntaxException {
        UserWhiteList list = source.getServer().getPlayerList().getWhiteList();
        int success = 0;
        for (NameAndId target : targets) {
            if (list.isWhiteListed(target)) {
                UserWhiteListEntry entry = new UserWhiteListEntry(target);
                list.remove((StoredUserEntry) entry);
                source.sendSuccess(() -> {
                    return Component.translatable("commands.whitelist.remove.success", Component.literal(target.name()));
                }, true);
                success++;
            }
        }
        if (success == 0) {
            throw ERROR_NOT_WHITELISTED.create();
        }
        source.getServer().kickUnlistedPlayers();
        return success;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int enableWhitelist(final CommandSourceStack source) throws CommandSyntaxException {
        if (source.getServer().isUsingWhitelist()) {
            throw ERROR_ALREADY_ENABLED.create();
        }
        source.getServer().setUsingWhitelist(true);
        source.sendSuccess(() -> {
            return Component.translatable("commands.whitelist.enabled");
        }, true);
        source.getServer().kickUnlistedPlayers();
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int disableWhitelist(final CommandSourceStack source) throws CommandSyntaxException {
        if (!source.getServer().isUsingWhitelist()) {
            throw ERROR_ALREADY_DISABLED.create();
        }
        source.getServer().setUsingWhitelist(false);
        source.sendSuccess(() -> {
            return Component.translatable("commands.whitelist.disabled");
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int showList(final CommandSourceStack source) {
        String[] list = source.getServer().getPlayerList().getWhiteListNames();
        if (list.length == 0) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.whitelist.none");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.whitelist.list", Integer.valueOf(list.length), String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, list));
            }, false);
        }
        return list.length;
    }
}
