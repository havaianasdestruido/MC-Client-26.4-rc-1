package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.commands.LookAt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/TeleportCommand.class */
public class TeleportCommand {
    private static final SimpleCommandExceptionType INVALID_POSITION = new SimpleCommandExceptionType(Component.translatable("commands.teleport.invalidPosition"));
    private static final CommandResponseTracker.MessagesWithArg<Entity, Entity> RESPONSE_TELEPORT_TO_ENTITY = CommandResponseTracker.messages(entity, i, destination -> {
        return Component.translatable("commands.teleport.success.entity.single", entity.getDisplayName(), destination.getDisplayName());
    }, elementCount, i2, destination2 -> {
        return Component.translatable("commands.teleport.success.entity.multiple", Integer.valueOf(elementCount), destination2.getDisplayName());
    });
    private static final CommandResponseTracker.MessagesWithArg<Entity, Vec3> RESPONSE_TELEPORT_TO_POS = CommandResponseTracker.messages(entity, i, pos -> {
        return Component.translatable("commands.teleport.success.location.single", entity.getDisplayName(), formatDouble(pos.x), formatDouble(pos.y), formatDouble(pos.z));
    }, elementCount, i2, pos2 -> {
        return Component.translatable("commands.teleport.success.location.multiple", Integer.valueOf(elementCount), formatDouble(pos2.x), formatDouble(pos2.y), formatDouble(pos2.z));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> teleport = dispatcher.register(Commands.literal("teleport").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("location", Vec3Argument.vec3()).executes(c -> {
            return teleportToPos((CommandSourceStack) c.getSource(), Collections.singleton(((CommandSourceStack) c.getSource()).getEntityOrException()), ((CommandSourceStack) c.getSource()).getLevel(), Vec3Argument.getCoordinates(c, "location"), null, null);
        })).then(Commands.argument("destination", EntityArgument.entity()).executes(c2 -> {
            return teleportToEntity((CommandSourceStack) c2.getSource(), Collections.singleton(((CommandSourceStack) c2.getSource()).getEntityOrException()), EntityArgument.getEntity(c2, "destination"));
        })).then(Commands.argument("targets", EntityArgument.entities()).then(Commands.argument("location", Vec3Argument.vec3()).executes(c3 -> {
            return teleportToPos((CommandSourceStack) c3.getSource(), EntityArgument.getEntities(c3, "targets"), ((CommandSourceStack) c3.getSource()).getLevel(), Vec3Argument.getCoordinates(c3, "location"), null, null);
        }).then(Commands.argument("rotation", RotationArgument.rotation()).executes(c4 -> {
            return teleportToPos((CommandSourceStack) c4.getSource(), EntityArgument.getEntities(c4, "targets"), ((CommandSourceStack) c4.getSource()).getLevel(), Vec3Argument.getCoordinates(c4, "location"), RotationArgument.getRotation(c4, "rotation"), null);
        })).then(Commands.literal("facing").then(Commands.literal(SpawnData.ENTITY_TAG).then(Commands.argument("facingEntity", EntityArgument.entity()).executes(c5 -> {
            return teleportToPos((CommandSourceStack) c5.getSource(), EntityArgument.getEntities(c5, "targets"), ((CommandSourceStack) c5.getSource()).getLevel(), Vec3Argument.getCoordinates(c5, "location"), null, new LookAt.LookAtEntity(EntityArgument.getEntity(c5, "facingEntity"), EntityAnchorArgument.Anchor.FEET));
        }).then(Commands.argument("facingAnchor", EntityAnchorArgument.anchor()).executes(c6 -> {
            return teleportToPos((CommandSourceStack) c6.getSource(), EntityArgument.getEntities(c6, "targets"), ((CommandSourceStack) c6.getSource()).getLevel(), Vec3Argument.getCoordinates(c6, "location"), null, new LookAt.LookAtEntity(EntityArgument.getEntity(c6, "facingEntity"), EntityAnchorArgument.getAnchor(c6, "facingAnchor")));
        })))).then(Commands.argument("facingLocation", Vec3Argument.vec3()).executes(c7 -> {
            return teleportToPos((CommandSourceStack) c7.getSource(), EntityArgument.getEntities(c7, "targets"), ((CommandSourceStack) c7.getSource()).getLevel(), Vec3Argument.getCoordinates(c7, "location"), null, new LookAt.LookAtPosition(Vec3Argument.getVec3(c7, "facingLocation")));
        })))).then(Commands.argument("destination", EntityArgument.entity()).executes(c8 -> {
            return teleportToEntity((CommandSourceStack) c8.getSource(), EntityArgument.getEntities(c8, "targets"), EntityArgument.getEntity(c8, "destination"));
        }))));
        dispatcher.register(Commands.literal("tp").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).redirect(teleport));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int teleportToEntity(final CommandSourceStack source, final Collection<? extends Entity> entities, final Entity destination) throws CommandSyntaxException {
        CommandResponseTracker<Entity> tracker = CommandResponseTracker.create();
        for (Entity entity : entities) {
            performTeleport(source, entity, (ServerLevel) destination.level(), destination.getX(), destination.getY(), destination.getZ(), EnumSet.noneOf(Relative.class), destination.getYRot(), destination.getXRot(), null);
            tracker.track(entity);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super Entity, CommandResponseTracker.MessagesWithArg<Entity, Entity>>) RESPONSE_TELEPORT_TO_ENTITY, (CommandResponseTracker.MessagesWithArg<Entity, Entity>) destination);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int teleportToPos(final CommandSourceStack source, final Collection<? extends Entity> entities, final ServerLevel level, final Coordinates destination, final Coordinates rotation, final LookAt lookAt) throws CommandSyntaxException {
        CommandResponseTracker<Entity> tracker = CommandResponseTracker.create();
        Vec3 pos = destination.getPosition(source);
        Vec2 rot = rotation == null ? null : rotation.getRotation(source);
        for (Entity entity : entities) {
            Set<Relative> relatives = getRelatives(destination, rotation, entity.level().dimension() == level.dimension());
            if (rot == null) {
                performTeleport(source, entity, level, pos.x, pos.y, pos.z, relatives, entity.getYRot(), entity.getXRot(), lookAt);
            } else {
                performTeleport(source, entity, level, pos.x, pos.y, pos.z, relatives, rot.y, rot.x, lookAt);
            }
            tracker.track(entity);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super Entity, CommandResponseTracker.MessagesWithArg<Entity, Vec3>>) RESPONSE_TELEPORT_TO_POS, (CommandResponseTracker.MessagesWithArg<Entity, Vec3>) pos);
    }

    private static Set<Relative> getRelatives(final Coordinates destination, final Coordinates rotation, final boolean sameDimension) {
        Set<Relative> dir = Relative.direction(destination.isXRelative(), destination.isYRelative(), destination.isZRelative());
        Set<Relative> pos = sameDimension ? Relative.position(destination.isXRelative(), destination.isYRelative(), destination.isZRelative()) : Set.of();
        Set<Relative> rot = rotation == null ? Relative.ROTATION : Relative.rotation(rotation.isYRelative(), rotation.isXRelative());
        return Relative.union(dir, pos, rot);
    }

    private static String formatDouble(final double value) {
        return String.format(Locale.ROOT, "%f", Double.valueOf(value));
    }

    /* JADX WARN: Code restructure failed: missing block: B:35:0x00e2, code lost:
        if (r0.isFallFlying() == false) goto L36;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static void performTeleport(final net.minecraft.commands.CommandSourceStack r13, final net.minecraft.world.entity.Entity r14, final net.minecraft.server.level.ServerLevel r15, final double r16, final double r18, final double r20, final java.util.Set<net.minecraft.world.entity.Relative> r22, final float r23, final float r24, final net.minecraft.server.commands.LookAt r25) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        /*
            Method dump skipped, instructions count: 270
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.TeleportCommand.performTeleport(net.minecraft.commands.CommandSourceStack, net.minecraft.world.entity.Entity, net.minecraft.server.level.ServerLevel, double, double, double, java.util.Set, float, float, net.minecraft.server.commands.LookAt):void");
    }
}
