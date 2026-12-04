package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/SpectateCommand.class */
public class SpectateCommand {
    private static final SimpleCommandExceptionType ERROR_SELF = new SimpleCommandExceptionType(Component.translatable("commands.spectate.self"));
    private static final DynamicCommandExceptionType ERROR_NOT_SPECTATOR = new DynamicCommandExceptionType(s -> {
        return Component.translatableEscape("commands.spectate.not_spectator", s);
    });
    private static final DynamicCommandExceptionType ERROR_CANNOT_SPECTATE = new DynamicCommandExceptionType(s -> {
        return Component.translatableEscape("commands.spectate.cannot_spectate", s);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spectate").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
            return spectate((CommandSourceStack) c.getSource(), null, ((CommandSourceStack) c.getSource()).getPlayerOrException());
        }).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.entity()).executes(c2 -> {
            return spectate((CommandSourceStack) c2.getSource(), EntityArgument.getEntity(c2, JigsawBlockEntity.TARGET), ((CommandSourceStack) c2.getSource()).getPlayerOrException());
        }).then(Commands.argument("player", EntityArgument.player()).executes(c3 -> {
            return spectate((CommandSourceStack) c3.getSource(), EntityArgument.getEntity(c3, JigsawBlockEntity.TARGET), EntityArgument.getPlayer(c3, "player"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int spectate(final CommandSourceStack source, final Entity target, final ServerPlayer player) throws CommandSyntaxException {
        if (player == target) {
            throw ERROR_SELF.create();
        }
        if (!player.isSpectator()) {
            throw ERROR_NOT_SPECTATOR.create(player.getDisplayName());
        }
        if (target != null && target.getType().clientTrackingRange() == 0) {
            throw ERROR_CANNOT_SPECTATE.create(target.getDisplayName());
        }
        player.setCamera(target);
        if (target != null) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.spectate.success.started", target.getDisplayName());
            }, false);
            return 1;
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.spectate.success.stopped");
        }, false);
        return 1;
    }
}
