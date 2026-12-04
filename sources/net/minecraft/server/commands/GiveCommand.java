package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/GiveCommand.class */
public class GiveCommand {
    private static final Dynamic2CommandExceptionType TOO_MANY_ITEMS = new Dynamic2CommandExceptionType(maxCount, item -> {
        return Component.translatableEscape("commands.give.failed.toomanyitems", maxCount, item);
    });
    private static final CommandResponseTracker.MessagesWithArgs<ServerPlayer, Integer, ItemStack> RESPONSE_GIVE = CommandResponseTracker.messages(player, i, count, prototypeItemStack -> {
        return Component.translatable("commands.give.success.single", count, prototypeItemStack.getDisplayName(), player.getDisplayName());
    }, playerCount, i2, count2, prototypeItemStack2 -> {
        return Component.translatable("commands.give.success.multiple", count2, prototypeItemStack2.getDisplayName(), Integer.valueOf(playerCount));
    });
    public static final int MAX_ALLOWED_ITEMSTACKS = 100;

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("give").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument(DecoratedPotBlockEntity.TAG_ITEM, ItemArgument.item()).executes(c -> {
            return giveItem((CommandSourceStack) c.getSource(), ItemArgument.getItem(c, DecoratedPotBlockEntity.TAG_ITEM), EntityArgument.getPlayers(c, "targets"), 1);
        }).then(Commands.argument(ItemInstance.FIELD_COUNT, IntegerArgument.integer(1)).executes(c2 -> {
            return giveItem((CommandSourceStack) c2.getSource(), ItemArgument.getItem(c2, DecoratedPotBlockEntity.TAG_ITEM), EntityArgument.getPlayers(c2, "targets"), IntegerArgument.getInteger(c2, ItemInstance.FIELD_COUNT));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int giveItem(final CommandSourceStack source, final ItemInput input, final Collection<ServerPlayer> players, final int count) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        ItemStack prototypeItemStack = input.createItemStack(1);
        int maxStackSize = prototypeItemStack.getMaxStackSize();
        int maxAllowedCount = maxStackSize * 100;
        if (count > maxAllowedCount) {
            throw TOO_MANY_ITEMS.create(Integer.valueOf(maxAllowedCount), prototypeItemStack.getDisplayName());
        }
        for (ServerPlayer player : players) {
            int remaining = count;
            while (remaining > 0) {
                int size = Math.min(maxStackSize, remaining);
                remaining -= size;
                ItemStack copyToDrop = prototypeItemStack.copyWithCount(size);
                boolean added = player.getInventory().add(copyToDrop);
                if (!added || !copyToDrop.isEmpty()) {
                    ItemEntity drop = player.createItemStackToDrop(copyToDrop, false, false);
                    if (drop != null) {
                        drop.setNoPickUpDelay();
                        drop.setTarget(player.getUUID());
                        drop.level().addFreshEntity(drop);
                    }
                } else {
                    ItemEntity drop2 = player.createItemStackToDrop(prototypeItemStack.copy(), false, false);
                    if (drop2 != null) {
                        drop2.makeFakeItem();
                        drop2.level().addFreshEntity(drop2);
                    }
                    player.level().playSound((Entity) null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, (((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7f) + 1.0f) * 2.0f);
                    player.containerMenu.broadcastChanges();
                }
            }
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArgs<? super ServerPlayer, CommandResponseTracker.MessagesWithArgs<ServerPlayer, Integer, ItemStack>, Integer>) RESPONSE_GIVE, (CommandResponseTracker.MessagesWithArgs<ServerPlayer, Integer, ItemStack>) Integer.valueOf(count), (Integer) prototypeItemStack);
    }
}
