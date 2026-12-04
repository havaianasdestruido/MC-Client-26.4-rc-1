package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.LookAt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.phys.Vec2;

/* loaded from: client (1).jar:net/minecraft/server/commands/RotateCommand.class */
public class RotateCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rotate").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.entity()).then(Commands.argument("rotation", RotationArgument.rotation()).executes(c -> {
            return rotate((CommandSourceStack) c.getSource(), EntityArgument.getEntity(c, JigsawBlockEntity.TARGET), RotationArgument.getRotation(c, "rotation"));
        })).then(Commands.literal("facing").then(Commands.literal(SpawnData.ENTITY_TAG).then(Commands.argument("facingEntity", EntityArgument.entity()).executes(c2 -> {
            return rotate((CommandSourceStack) c2.getSource(), EntityArgument.getEntity(c2, JigsawBlockEntity.TARGET), new LookAt.LookAtEntity(EntityArgument.getEntity(c2, "facingEntity"), EntityAnchorArgument.Anchor.FEET));
        }).then(Commands.argument("facingAnchor", EntityAnchorArgument.anchor()).executes(c3 -> {
            return rotate((CommandSourceStack) c3.getSource(), EntityArgument.getEntity(c3, JigsawBlockEntity.TARGET), new LookAt.LookAtEntity(EntityArgument.getEntity(c3, "facingEntity"), EntityAnchorArgument.getAnchor(c3, "facingAnchor")));
        })))).then(Commands.argument("facingLocation", Vec3Argument.vec3()).executes(c4 -> {
            return rotate((CommandSourceStack) c4.getSource(), EntityArgument.getEntity(c4, JigsawBlockEntity.TARGET), new LookAt.LookAtPosition(Vec3Argument.getVec3(c4, "facingLocation")));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int rotate(final CommandSourceStack source, final Entity entity, final Coordinates rotation) {
        Vec2 rot = rotation.getRotation(source);
        float relativeOrAbsoluteYRot = rotation.isYRelative() ? rot.y - entity.getYRot() : rot.y;
        float relativeOrAbsoluteXRot = rotation.isXRelative() ? rot.x - entity.getXRot() : rot.x;
        entity.forceSetRotation(relativeOrAbsoluteYRot, rotation.isYRelative(), relativeOrAbsoluteXRot, rotation.isXRelative());
        source.sendSuccess(() -> {
            return Component.translatable("commands.rotate.success", entity.getDisplayName());
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int rotate(final CommandSourceStack source, final Entity entity, final LookAt facing) {
        facing.perform(source, entity);
        source.sendSuccess(() -> {
            return Component.translatable("commands.rotate.success", entity.getDisplayName());
        }, true);
        return 1;
    }
}
