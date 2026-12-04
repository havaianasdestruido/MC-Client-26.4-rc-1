package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Predicate;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/ClearInventoryCommands.class */
public class ClearInventoryCommands {
    private static final DynamicCommandExceptionType ERROR_SINGLE = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("clear.failed.single", name);
    });
    private static final DynamicCommandExceptionType ERROR_MULTIPLE = new DynamicCommandExceptionType(count -> {
        return Component.translatableEscape("clear.failed.multiple", count);
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_TEST = CommandResponseTracker.messages(player, totalValue -> {
        return Component.translatable("commands.clear.test.single", Integer.valueOf(totalValue), player.getDisplayName());
    }, playerCount, totalValue2 -> {
        return Component.translatable("commands.clear.test.multiple", Integer.valueOf(totalValue2), Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_CLEAR = CommandResponseTracker.messages(player, totalValue -> {
        return Component.translatable("commands.clear.success.single", Integer.valueOf(totalValue), player.getDisplayName());
    }, playerCount, totalValue2 -> {
        return Component.translatable("commands.clear.success.multiple", Integer.valueOf(totalValue2), Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Dispatch<CommandSyntaxException, ServerPlayer> ERROR_DISPATCH = new CommandResponseTracker.Dispatch<>(player, i -> {
        return ERROR_SINGLE.create(player.getDisplayName());
    }, playerCount, i2 -> {
        return ERROR_MULTIPLE.create(Integer.valueOf(playerCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("clear").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
            return clearUnlimited((CommandSourceStack) c.getSource(), Collections.singleton(((CommandSourceStack) c.getSource()).getPlayerOrException()), itemStack -> {
                return true;
            });
        }).then(Commands.argument("targets", EntityArgument.players()).executes(c2 -> {
            return clearUnlimited((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), itemStack -> {
                return true;
            });
        }).then(Commands.argument(DecoratedPotBlockEntity.TAG_ITEM, ItemPredicateArgument.itemPredicate()).executes(c3 -> {
            return clearUnlimited((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), ItemPredicateArgument.getItemPredicate(c3, DecoratedPotBlockEntity.TAG_ITEM));
        }).then(Commands.argument("maxCount", IntegerArgument.integer(0)).executes(c4 -> {
            return clearInventory((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), ItemPredicateArgument.getItemPredicate(c4, DecoratedPotBlockEntity.TAG_ITEM), IntegerArgument.getInteger(c4, "maxCount"));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearUnlimited(final CommandSourceStack source, final Collection<ServerPlayer> players, final Predicate<ItemStack> predicate) throws CommandSyntaxException {
        return clearInventory(source, players, predicate, -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearInventory(final CommandSourceStack source, final Collection<ServerPlayer> players, final Predicate<ItemStack> predicate, final int maxCount) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        boolean countingOnly = maxCount == 0;
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, player.getInventory().clearOrCountMatchingItems(predicate, countingOnly, maxCount, player.inventoryMenu.getCraftSlots()));
            if (!countingOnly) {
                player.containerMenu.broadcastChanges();
                player.inventoryMenu.slotsChanged(player.getInventory());
            }
        }
        if (tracker.totalValue() == 0) {
            throw ((CommandSyntaxException) tracker.dispatch(CommandResponseTracker.ElementType.ANY, ERROR_DISPATCH));
        }
        return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.NON_ZERO, maxCount == 0 ? RESPONSE_TEST : RESPONSE_CLEAR);
    }
}
