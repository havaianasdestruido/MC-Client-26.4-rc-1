package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec2;

/* loaded from: client (1).jar:net/minecraft/server/commands/SetWorldSpawnCommand.class */
public class SetWorldSpawnCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("setworldspawn").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
            return setSpawn((CommandSourceStack) c.getSource(), BlockPos.containing(((CommandSourceStack) c.getSource()).getPosition()), WorldCoordinates.ZERO_ROTATION);
        }).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c2 -> {
            return setSpawn((CommandSourceStack) c2.getSource(), BlockPosArgument.getSpawnablePos(c2, "pos"), WorldCoordinates.ZERO_ROTATION);
        }).then(Commands.argument("rotation", RotationArgument.rotation()).executes(c3 -> {
            return setSpawn((CommandSourceStack) c3.getSource(), BlockPosArgument.getSpawnablePos(c3, "pos"), RotationArgument.getRotation(c3, "rotation"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setSpawn(final CommandSourceStack source, final BlockPos pos, final Coordinates rotation) {
        ServerLevel level = source.getLevel();
        Vec2 rotationVector = rotation.getRotation(source);
        float yaw = rotationVector.y;
        float pitch = rotationVector.x;
        LevelData.RespawnData respawnData = LevelData.RespawnData.of(level.dimension(), pos, yaw, pitch);
        level.setRespawnData(respawnData);
        source.sendSuccess(() -> {
            return Component.translatable("commands.setworldspawn.success", Integer.valueOf(pos.getX()), Integer.valueOf(pos.getY()), Integer.valueOf(pos.getZ()), Float.valueOf(respawnData.yaw()), Float.valueOf(respawnData.pitch()), level.dimension().identifier().toString());
        }, true);
        return 1;
    }
}
