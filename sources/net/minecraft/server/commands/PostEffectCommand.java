package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestPostEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/PostEffectCommand.class */
public class PostEffectCommand {
    private static final SimpleCommandExceptionType ERROR_ADD_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.posteffect.add.failed"));
    private static final SimpleCommandExceptionType ERROR_CLEAR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.posteffect.clear.failed"));
    private static final SimpleCommandExceptionType ERROR_REMOVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.posteffect.remove.failed"));
    private static final CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier> RESPONSE_ADD = CommandResponseTracker.messages(ERROR_ADD_FAILED, entity, i, posteffect -> {
        return Component.translatable("commands.posteffect.add.success.single", Component.translationArg(posteffect), entity.getDisplayName());
    }, entityCount, i2, posteffect2 -> {
        return Component.translatable("commands.posteffect.add.success.multiple", Component.translationArg(posteffect2), Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_CLEAR = CommandResponseTracker.messages(ERROR_CLEAR_FAILED, entity, i -> {
        return Component.translatable("commands.posteffect.clear.success.single", entity.getDisplayName());
    }, entityCount, i2 -> {
        return Component.translatable("commands.posteffect.clear.success.multiple", Integer.valueOf(entityCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier> RESPONSE_REMOVE = CommandResponseTracker.messages(ERROR_REMOVE_FAILED, entity, i, posteffect -> {
        return Component.translatable("commands.posteffect.remove.success.single", Component.translationArg(posteffect), entity.getDisplayName());
    }, entityCount, i2, posteffect2 -> {
        return Component.translatable("commands.posteffect.remove.success.multiple", Component.translationArg(posteffect2), Integer.valueOf(entityCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("posteffect").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("add").then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("posteffect", IdentifierArgument.id()).suggests(SuggestPostEffects.suggestPostEffects()).executes(c -> {
            return addPostEffect((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, "targets"), IdentifierArgument.getId(c, "posteffect"));
        })))).then(Commands.literal("clear").then(Commands.argument("targets", EntityArgument.players()).executes(c2 -> {
            return clearPostEffect((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"));
        }))).then(Commands.literal("list").then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.player()).executes(c3 -> {
            return listPostEffects((CommandSourceStack) c3.getSource(), EntityArgument.getPlayer(c3, JigsawBlockEntity.TARGET));
        }))).then(Commands.literal("remove").then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("posteffect", IdentifierArgument.id()).suggests(SuggestPostEffects.suggestPostEffects()).executes(c4 -> {
            return removePostEffect((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), IdentifierArgument.getId(c4, "posteffect"));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addPostEffect(final CommandSourceStack source, final Collection<ServerPlayer> players, final Identifier posteffect) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, player.addPostEffect(posteffect));
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier>>) RESPONSE_ADD, (CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier>) posteffect);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearPostEffect(final CommandSourceStack source, final Collection<ServerPlayer> players) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, player.clearPostEffects());
        }
        return tracker.sendFeedback(source, true, RESPONSE_CLEAR);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listPostEffects(final CommandSourceStack source, final ServerPlayer player) {
        List<Identifier> postEffects = player.getPostEffects();
        if (postEffects.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.posteffect.list.empty", player.getDisplayName());
            }, false);
        } else {
            String names = (String) postEffects.stream().map((v0) -> {
                return v0.toString();
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
            source.sendSuccess(() -> {
                return Component.translatable("commands.posteffect.list.success", player.getDisplayName(), Integer.valueOf(postEffects.size()), names);
            }, false);
        }
        return postEffects.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removePostEffect(final CommandSourceStack source, final Collection<ServerPlayer> players, final Identifier posteffect) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, player.removePostEffect(posteffect));
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier>>) RESPONSE_REMOVE, (CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier>) posteffect);
    }
}
