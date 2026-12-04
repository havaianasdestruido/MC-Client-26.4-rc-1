package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.function.Function;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/server/commands/TitleCommand.class */
public class TitleCommand {
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_CLEAR_TITLE = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.title.cleared.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.title.cleared.multiple", Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_RESET_TITLE = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.title.reset.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.title.reset.multiple", Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_SHOW_TITLE = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.title.show.title.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.title.show.title.multiple", Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_SHOW_ACTIONBAR = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.title.show.actionbar.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.title.show.actionbar.multiple", Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_SHOW_SUBTITLE = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.title.show.subtitle.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.title.show.subtitle.multiple", Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_SET_TIMES = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.title.times.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.title.times.multiple", Integer.valueOf(playerCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("title").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", EntityArgument.players()).then(Commands.literal("clear").executes(c -> {
            return clearTitle((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, "targets"));
        })).then(Commands.literal("reset").executes(c2 -> {
            return resetTitle((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"));
        })).then(Commands.literal("title").then(Commands.argument("title", ComponentArgument.textComponent()).executes(c3 -> {
            return showTitle((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), ComponentArgument.getRawComponent(c3, "title"), RESPONSE_SHOW_TITLE, ClientboundSetTitleTextPacket::new);
        }))).then(Commands.literal("subtitle").then(Commands.argument("title", ComponentArgument.textComponent()).executes(c4 -> {
            return showTitle((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), ComponentArgument.getRawComponent(c4, "title"), RESPONSE_SHOW_SUBTITLE, ClientboundSetSubtitleTextPacket::new);
        }))).then(Commands.literal("actionbar").then(Commands.argument("title", ComponentArgument.textComponent()).executes(c5 -> {
            return showTitle((CommandSourceStack) c5.getSource(), EntityArgument.getPlayers(c5, "targets"), ComponentArgument.getRawComponent(c5, "title"), RESPONSE_SHOW_ACTIONBAR, ClientboundSetActionBarTextPacket::new);
        }))).then(Commands.literal("times").then(Commands.argument("fadeIn", TimeArgument.time(0)).then(Commands.argument("stay", TimeArgument.time(0)).then(Commands.argument("fadeOut", TimeArgument.time(0)).executes(c6 -> {
            return setTimes((CommandSourceStack) c6.getSource(), EntityArgument.getPlayers(c6, "targets"), IntegerArgument.getInteger(c6, "fadeIn"), IntegerArgument.getInteger(c6, "stay"), IntegerArgument.getInteger(c6, "fadeOut"));
        })))))));
    }

    private static int sendPacketToPlayers(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Packet<?> packet, final CommandResponseTracker.Messages<ServerPlayer> messages) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : targets) {
            player.connection.send(packet);
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, messages);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearTitle(final CommandSourceStack source, final Collection<ServerPlayer> targets) throws CommandSyntaxException {
        return sendPacketToPlayers(source, targets, new ClientboundClearTitlesPacket(false), RESPONSE_CLEAR_TITLE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetTitle(final CommandSourceStack source, final Collection<ServerPlayer> targets) throws CommandSyntaxException {
        return sendPacketToPlayers(source, targets, new ClientboundClearTitlesPacket(true), RESPONSE_RESET_TITLE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int showTitle(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Component title, final CommandResponseTracker.Messages<ServerPlayer> messages, final Function<Component, Packet<?>> factory) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : targets) {
            player.connection.send(factory.apply(ComponentUtils.resolve(ResolutionContext.builder().withSource(source).withEntityOverride(player).build(), title)));
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, messages);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setTimes(final CommandSourceStack source, final Collection<ServerPlayer> targets, final int fadeIn, final int stay, final int fadeOut) throws CommandSyntaxException {
        return sendPacketToPlayers(source, targets, new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut), RESPONSE_SET_TIMES);
    }
}
