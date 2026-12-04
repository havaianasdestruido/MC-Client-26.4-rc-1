package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec2;

/* loaded from: client (1).jar:net/minecraft/server/commands/SetSpawnCommand.class */
public class SetSpawnCommand {
    private static final CommandResponseTracker.MessagesWithArg<ServerPlayer, LevelData.RespawnData> RESPONSE_SET = CommandResponseTracker.messages(player, i, respawnData -> {
        return Component.translatable("commands.spawnpoint.success.single", Integer.valueOf(respawnData.pos().getX()), Integer.valueOf(respawnData.pos().getY()), Integer.valueOf(respawnData.pos().getZ()), Float.valueOf(respawnData.yaw()), Float.valueOf(respawnData.pitch()), Component.translationArg(respawnData.dimension().identifier()), player.getDisplayName());
    }, playerCount, i2, respawnData2 -> {
        return Component.translatable("commands.spawnpoint.success.multiple", Integer.valueOf(respawnData2.pos().getX()), Integer.valueOf(respawnData2.pos().getY()), Integer.valueOf(respawnData2.pos().getZ()), Float.valueOf(respawnData2.yaw()), Float.valueOf(respawnData2.pitch()), Component.translationArg(respawnData2.dimension().identifier()), Integer.valueOf(playerCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spawnpoint").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
            return setSpawn((CommandSourceStack) c.getSource(), Collections.singleton(((CommandSourceStack) c.getSource()).getPlayerOrException()), BlockPos.containing(((CommandSourceStack) c.getSource()).getPosition()), WorldCoordinates.ZERO_ROTATION);
        }).then(Commands.argument("targets", EntityArgument.players()).executes(c2 -> {
            return setSpawn((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), BlockPos.containing(((CommandSourceStack) c2.getSource()).getPosition()), WorldCoordinates.ZERO_ROTATION);
        }).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c3 -> {
            return setSpawn((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), BlockPosArgument.getSpawnablePos(c3, "pos"), WorldCoordinates.ZERO_ROTATION);
        }).then(Commands.argument("rotation", RotationArgument.rotation()).executes(c4 -> {
            return setSpawn((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), BlockPosArgument.getSpawnablePos(c4, "pos"), RotationArgument.getRotation(c4, "rotation"));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setSpawn(final CommandSourceStack source, final Collection<ServerPlayer> targets, final BlockPos pos, final Coordinates rotation) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        ResourceKey<Level> dimension = source.getLevel().dimension();
        Vec2 rotationVector = rotation.getRotation(source);
        float yaw = Mth.wrapDegrees(rotationVector.y);
        float pitch = Math.clamp(rotationVector.x, -90.0f, 90.0f);
        LevelData.RespawnData respawnData = LevelData.RespawnData.of(dimension, pos, yaw, pitch);
        ServerPlayer.RespawnConfig respawnConfig = new ServerPlayer.RespawnConfig(respawnData, true);
        for (ServerPlayer target : targets) {
            target.setRespawnPosition(respawnConfig, false);
            tracker.track(target);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, LevelData.RespawnData>>) RESPONSE_SET, (CommandResponseTracker.MessagesWithArg<ServerPlayer, LevelData.RespawnData>) respawnData);
    }
}
