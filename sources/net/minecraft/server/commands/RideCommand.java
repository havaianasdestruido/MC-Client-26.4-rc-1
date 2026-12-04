package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/RideCommand.class */
public class RideCommand {
    private static final DynamicCommandExceptionType ERROR_NOT_RIDING = new DynamicCommandExceptionType(entity -> {
        return Component.translatableEscape("commands.ride.not_riding", entity);
    });
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_RIDING = new Dynamic2CommandExceptionType(entity, vehicle -> {
        return Component.translatableEscape("commands.ride.already_riding", entity, vehicle);
    });
    private static final Dynamic2CommandExceptionType ERROR_MOUNT_FAILED = new Dynamic2CommandExceptionType(entity, vehicle -> {
        return Component.translatableEscape("commands.ride.mount.failure.generic", entity, vehicle);
    });
    private static final SimpleCommandExceptionType ERROR_MOUNTING_PLAYER = new SimpleCommandExceptionType(Component.translatable("commands.ride.mount.failure.cant_ride_players"));
    private static final SimpleCommandExceptionType ERROR_MOUNTING_LOOP = new SimpleCommandExceptionType(Component.translatable("commands.ride.mount.failure.loop"));
    private static final SimpleCommandExceptionType ERROR_WRONG_DIMENSION = new SimpleCommandExceptionType(Component.translatable("commands.ride.mount.failure.wrong_dimension"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ride").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.entity()).then(Commands.literal("mount").then(Commands.argument("vehicle", EntityArgument.entity()).executes(c -> {
            return mount((CommandSourceStack) c.getSource(), EntityArgument.getEntity(c, JigsawBlockEntity.TARGET), EntityArgument.getEntity(c, "vehicle"));
        }))).then(Commands.literal("dismount").executes(c2 -> {
            return dismount((CommandSourceStack) c2.getSource(), EntityArgument.getEntity(c2, JigsawBlockEntity.TARGET));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int mount(final CommandSourceStack source, final Entity target, final Entity vehicle) throws CommandSyntaxException {
        Entity currentVehicle = target.getVehicle();
        if (currentVehicle != null) {
            throw ERROR_ALREADY_RIDING.create(target.getDisplayName(), currentVehicle.getDisplayName());
        }
        if (vehicle.is((Entity) EntityTypes.PLAYER)) {
            throw ERROR_MOUNTING_PLAYER.create();
        }
        if (target.getSelfAndPassengers().anyMatch(e -> {
            return e == vehicle;
        })) {
            throw ERROR_MOUNTING_LOOP.create();
        }
        if (target.level() != vehicle.level()) {
            throw ERROR_WRONG_DIMENSION.create();
        }
        if (!target.startRiding(vehicle, true, true)) {
            throw ERROR_MOUNT_FAILED.create(target.getDisplayName(), vehicle.getDisplayName());
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.ride.mount.success", target.getDisplayName(), vehicle.getDisplayName());
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dismount(final CommandSourceStack source, final Entity target) throws CommandSyntaxException {
        Entity vehicle = target.getVehicle();
        if (vehicle == null) {
            throw ERROR_NOT_RIDING.create(target.getDisplayName());
        }
        target.stopRiding();
        source.sendSuccess(() -> {
            return Component.translatable("commands.ride.dismount.success", target.getDisplayName(), vehicle.getDisplayName());
        }, true);
        return 1;
    }
}
