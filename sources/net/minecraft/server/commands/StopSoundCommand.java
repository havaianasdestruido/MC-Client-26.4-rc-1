package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.suggestions.SuggestAvailableSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.scores.ScoreHolder;

/* loaded from: client (1).jar:net/minecraft/server/commands/StopSoundCommand.class */
public class StopSoundCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        SoundSource[] values;
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> target = Commands.argument("targets", EntityArgument.players()).executes(c -> {
            return stopSound((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, "targets"), null, null);
        }).then(Commands.literal(ScoreHolder.WILDCARD_NAME).then(Commands.argument("sound", IdentifierArgument.id()).suggests(SuggestAvailableSounds.suggestAvailableSounds()).executes(c2 -> {
            return stopSound((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), null, IdentifierArgument.getId(c2, "sound"));
        })));
        for (SoundSource source : SoundSource.values()) {
            target.then(Commands.literal(source.getName()).executes(c3 -> {
                return stopSound((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), source, null);
            }).then(Commands.argument("sound", IdentifierArgument.id()).suggests(SuggestAvailableSounds.suggestAvailableSounds()).executes(c4 -> {
                return stopSound((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), source, IdentifierArgument.getId(c4, "sound"));
            })));
        }
        dispatcher.register(Commands.literal("stopsound").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(target));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stopSound(final CommandSourceStack source, final Collection<ServerPlayer> targets, final SoundSource soundSource, final Identifier sound) {
        ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(sound, soundSource);
        for (ServerPlayer player : targets) {
            player.connection.send(packet);
        }
        if (soundSource != null) {
            if (sound != null) {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.stopsound.success.source.sound", Component.translationArg(sound), soundSource.getName());
                }, true);
            } else {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.stopsound.success.source.any", soundSource.getName());
                }, true);
            }
        } else if (sound != null) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.stopsound.success.sourceless.sound", Component.translationArg(sound));
            }, true);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.stopsound.success.sourceless.any");
            }, true);
        }
        return targets.size();
    }
}
