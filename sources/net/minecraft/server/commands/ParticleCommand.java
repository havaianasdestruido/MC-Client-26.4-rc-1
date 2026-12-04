package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/ParticleCommand.class */
public class ParticleCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.particle.failed"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(UnbakedModel.PARTICLE_TEXTURE_REFERENCE).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(JigsawBlockEntity.NAME, ParticleArgument.particle()).executes(c -> {
            return sendParticles((CommandSourceStack) c.getSource(), ParticleArgument.getParticle(c, JigsawBlockEntity.NAME), ((CommandSourceStack) c.getSource()).getPosition(), Vec3.ZERO, 0.0f, 0, false, ((CommandSourceStack) c.getSource()).getServer().getPlayerList().getPlayers());
        }).then(Commands.argument("pos", Vec3Argument.vec3()).executes(c2 -> {
            return sendParticles((CommandSourceStack) c2.getSource(), ParticleArgument.getParticle(c2, JigsawBlockEntity.NAME), Vec3Argument.getVec3(c2, "pos"), Vec3.ZERO, 0.0f, 0, false, ((CommandSourceStack) c2.getSource()).getServer().getPlayerList().getPlayers());
        }).then(Commands.argument("delta", Vec3Argument.vec3(false)).then(Commands.argument("speed", FloatArgument.floatArg(0.0f)).then(Commands.argument(ItemInstance.FIELD_COUNT, IntegerArgument.integer(0)).executes(c3 -> {
            return sendParticles((CommandSourceStack) c3.getSource(), ParticleArgument.getParticle(c3, JigsawBlockEntity.NAME), Vec3Argument.getVec3(c3, "pos"), Vec3Argument.getVec3(c3, "delta"), FloatArgument.getFloat(c3, "speed"), IntegerArgument.getInteger(c3, ItemInstance.FIELD_COUNT), false, ((CommandSourceStack) c3.getSource()).getServer().getPlayerList().getPlayers());
        }).then(Commands.literal("force").executes(c4 -> {
            return sendParticles((CommandSourceStack) c4.getSource(), ParticleArgument.getParticle(c4, JigsawBlockEntity.NAME), Vec3Argument.getVec3(c4, "pos"), Vec3Argument.getVec3(c4, "delta"), FloatArgument.getFloat(c4, "speed"), IntegerArgument.getInteger(c4, ItemInstance.FIELD_COUNT), true, ((CommandSourceStack) c4.getSource()).getServer().getPlayerList().getPlayers());
        }).then(Commands.argument("viewers", EntityArgument.players()).executes(c5 -> {
            return sendParticles((CommandSourceStack) c5.getSource(), ParticleArgument.getParticle(c5, JigsawBlockEntity.NAME), Vec3Argument.getVec3(c5, "pos"), Vec3Argument.getVec3(c5, "delta"), FloatArgument.getFloat(c5, "speed"), IntegerArgument.getInteger(c5, ItemInstance.FIELD_COUNT), true, EntityArgument.getPlayers(c5, "viewers"));
        }))).then(Commands.literal("normal").executes(c6 -> {
            return sendParticles((CommandSourceStack) c6.getSource(), ParticleArgument.getParticle(c6, JigsawBlockEntity.NAME), Vec3Argument.getVec3(c6, "pos"), Vec3Argument.getVec3(c6, "delta"), FloatArgument.getFloat(c6, "speed"), IntegerArgument.getInteger(c6, ItemInstance.FIELD_COUNT), false, ((CommandSourceStack) c6.getSource()).getServer().getPlayerList().getPlayers());
        }).then(Commands.argument("viewers", EntityArgument.players()).executes(c7 -> {
            return sendParticles((CommandSourceStack) c7.getSource(), ParticleArgument.getParticle(c7, JigsawBlockEntity.NAME), Vec3Argument.getVec3(c7, "pos"), Vec3Argument.getVec3(c7, "delta"), FloatArgument.getFloat(c7, "speed"), IntegerArgument.getInteger(c7, ItemInstance.FIELD_COUNT), false, EntityArgument.getPlayers(c7, "viewers"));
        })))))))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int sendParticles(final CommandSourceStack source, final ParticleOptions particle, final Vec3 pos, final Vec3 delta, final float speed, final int count, final boolean force, final Collection<ServerPlayer> players) throws CommandSyntaxException {
        int result = 0;
        for (ServerPlayer player : players) {
            if (source.getLevel().sendParticles(player, (ServerPlayer) particle, force, false, pos.x, pos.y, pos.z, count, delta.x, delta.y, delta.z, speed)) {
                result++;
            }
        }
        if (result == 0) {
            throw ERROR_FAILED.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.particle.success", BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType()).toString());
        }, true);
        return result;
    }
}
