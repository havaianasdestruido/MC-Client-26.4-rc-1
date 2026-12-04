package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.suggestions.SuggestAvailableSounds;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/PlaySoundCommand.class */
public class PlaySoundCommand {
    private static final SimpleCommandExceptionType ERROR_TOO_FAR = new SimpleCommandExceptionType(Component.translatable("commands.playsound.failed"));
    private static final CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier> RESPONSE_PLAY = CommandResponseTracker.messages(ERROR_TOO_FAR, player, i, sound -> {
        return Component.translatable("commands.playsound.success.single", Component.translationArg(sound), player.getDisplayName());
    }, playerCount, i2, sound2 -> {
        return Component.translatable("commands.playsound.success.multiple", Component.translationArg(sound2), Integer.valueOf(playerCount));
    });
    private static final float DEFAULT_VOLUME = 1.0f;
    private static final float DEFAULT_PITCH = 1.0f;
    private static final float DEFAULT_MIN_VOLUME = 0.0f;

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        SoundSource[] values;
        RequiredArgumentBuilder<CommandSourceStack, Identifier> name = Commands.argument("sound", IdentifierArgument.id()).suggests(SuggestAvailableSounds.suggestAvailableSounds()).executes(c -> {
            return playSound((CommandSourceStack) c.getSource(), getCallingPlayerAsCollection(((CommandSourceStack) c.getSource()).getPlayer()), IdentifierArgument.getId(c, "sound"), SoundSource.MASTER, ((CommandSourceStack) c.getSource()).getPosition(), 1.0f, 1.0f, 0.0f);
        });
        for (SoundSource source : SoundSource.values()) {
            name.then(source(source));
        }
        dispatcher.register(Commands.literal("playsound").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(name));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> source(final SoundSource source) {
        return Commands.literal(source.getName()).executes(c -> {
            return playSound((CommandSourceStack) c.getSource(), getCallingPlayerAsCollection(((CommandSourceStack) c.getSource()).getPlayer()), IdentifierArgument.getId(c, "sound"), source, ((CommandSourceStack) c.getSource()).getPosition(), 1.0f, 1.0f, 0.0f);
        }).then(Commands.argument("targets", EntityArgument.players()).executes(c2 -> {
            return playSound((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), IdentifierArgument.getId(c2, "sound"), source, ((CommandSourceStack) c2.getSource()).getPosition(), 1.0f, 1.0f, 0.0f);
        }).then(Commands.argument("pos", Vec3Argument.vec3()).executes(c3 -> {
            return playSound((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), IdentifierArgument.getId(c3, "sound"), source, Vec3Argument.getVec3(c3, "pos"), 1.0f, 1.0f, 0.0f);
        }).then(Commands.argument("volume", FloatArgument.floatArg(0.0f)).executes(c4 -> {
            return playSound((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), IdentifierArgument.getId(c4, "sound"), source, Vec3Argument.getVec3(c4, "pos"), FloatArgument.getFloat(c4, "volume"), 1.0f, 0.0f);
        }).then(Commands.argument("pitch", FloatArgument.floatArg(0.0f, 2.0f)).executes(c5 -> {
            return playSound((CommandSourceStack) c5.getSource(), EntityArgument.getPlayers(c5, "targets"), IdentifierArgument.getId(c5, "sound"), source, Vec3Argument.getVec3(c5, "pos"), FloatArgument.getFloat(c5, "volume"), FloatArgument.getFloat(c5, "pitch"), 0.0f);
        }).then(Commands.argument("minVolume", FloatArgument.floatArg(0.0f, 1.0f)).executes(c6 -> {
            return playSound((CommandSourceStack) c6.getSource(), EntityArgument.getPlayers(c6, "targets"), IdentifierArgument.getId(c6, "sound"), source, Vec3Argument.getVec3(c6, "pos"), FloatArgument.getFloat(c6, "volume"), FloatArgument.getFloat(c6, "pitch"), FloatArgument.getFloat(c6, "minVolume"));
        }))))));
    }

    private static Collection<ServerPlayer> getCallingPlayerAsCollection(final ServerPlayer player) {
        return player != null ? List.of(player) : List.of();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int playSound(final CommandSourceStack source, final Collection<ServerPlayer> players, final Identifier sound, final SoundSource soundSource, final Vec3 position, final float volume, final float pitch, final float minVolume) throws CommandSyntaxException {
        Holder<SoundEvent> soundHolder = Holder.direct(SoundEvent.createVariableRangeEvent(sound));
        double maxDistSqr = Mth.square(soundHolder.value().getRange(volume));
        ServerLevel level = source.getLevel();
        long seed = level.getRandom().nextLong();
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            if (player.level() == level) {
                double deltaX = position.x - player.getX();
                double deltaY = position.y - player.getY();
                double deltaZ = position.z - player.getZ();
                double distSqr = (deltaX * deltaX) + (deltaY * deltaY) + (deltaZ * deltaZ);
                Vec3 localPosition = position;
                float localVolume = volume;
                if (distSqr > maxDistSqr) {
                    if (minVolume > 0.0f) {
                        double distance = Math.sqrt(distSqr);
                        localPosition = new Vec3(player.getX() + ((deltaX / distance) * 2.0d), player.getY() + ((deltaY / distance) * 2.0d), player.getZ() + ((deltaZ / distance) * 2.0d));
                        localVolume = minVolume;
                    }
                }
                player.connection.send(new ClientboundSoundPacket(soundHolder, soundSource, localPosition.x(), localPosition.y(), localPosition.z(), localVolume, pitch, seed));
                tracker.track(player);
            }
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier>>) RESPONSE_PLAY, (CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier>) sound);
    }
}
