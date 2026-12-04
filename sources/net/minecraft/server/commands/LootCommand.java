package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LootTableArgument;
import net.minecraft.commands.arguments.SlotArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.commands.item.BlockItemAccessor;
import net.minecraft.server.commands.item.ItemCommands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/commands/LootCommand.class */
public class LootCommand {
    private static final DynamicCommandExceptionType ERROR_NO_HELD_ITEMS = new DynamicCommandExceptionType(entity -> {
        return Component.translatableEscape("commands.drop.no_held_items", entity);
    });
    private static final DynamicCommandExceptionType ERROR_NO_ENTITY_LOOT_TABLE = new DynamicCommandExceptionType(entity -> {
        return Component.translatableEscape("commands.drop.no_loot_table.entity", entity);
    });
    private static final DynamicCommandExceptionType ERROR_NO_BLOCK_LOOT_TABLE = new DynamicCommandExceptionType(block -> {
        return Component.translatableEscape("commands.drop.no_loot_table.block", block);
    });
    private static final CommandResponseTracker.Messages<ItemStack> RESPONSE_WITHOUT_LOOT_TABLE = CommandResponseTracker.messages(drop, i -> {
        return Component.translatable("commands.drop.success.single", Integer.valueOf(drop.getCount()), drop.getDisplayName());
    }, dropCount, i2 -> {
        return Component.translatable("commands.drop.success.multiple", Integer.valueOf(dropCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<ItemStack, ResourceKey<LootTable>> RESPONSE_WITH_LOOT_TABLE = CommandResponseTracker.messages(drop, i, key -> {
        return Component.translatable("commands.drop.success.single_with_table", Integer.valueOf(drop.getCount()), drop.getDisplayName(), Component.translationArg(key.identifier()));
    }, dropCount, i2, key2 -> {
        return Component.translatable("commands.drop.success.multiple_with_table", Integer.valueOf(dropCount), Component.translationArg(key2.identifier()));
    });

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/LootCommand$DropConsumer.class */
    public interface DropConsumer {
        void accept(CommandContext<CommandSourceStack> context, List<ItemStack> drops, CommandResponseTracker<ItemStack> response) throws CommandSyntaxException;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/LootCommand$TailProvider.class */
    public interface TailProvider {
        ArgumentBuilder<CommandSourceStack, ?> construct(final ArgumentBuilder<CommandSourceStack, ?> root, DropConsumer consumer);
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(addTargets(Commands.literal("loot").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)), target, output -> {
            return target.then(Commands.literal("fish").then(Commands.argument("loot_table", LootTableArgument.lootTable(LootContextParamSets.FISHING)).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c -> {
                return dropFishingLoot(c, LootTableArgument.getLootTable(c, "loot_table"), BlockPosArgument.getLoadedBlockPos(c, "pos"), ItemStack.EMPTY, output);
            }).then(Commands.argument("tool", ItemArgument.item()).executes(c2 -> {
                return dropFishingLoot(c2, LootTableArgument.getLootTable(c2, "loot_table"), BlockPosArgument.getLoadedBlockPos(c2, "pos"), ItemArgument.getItem(c2, "tool").createItemStack(1), output);
            })).then(Commands.literal("mainhand").executes(c3 -> {
                return dropFishingLoot(c3, LootTableArgument.getLootTable(c3, "loot_table"), BlockPosArgument.getLoadedBlockPos(c3, "pos"), getSourceHandItem((CommandSourceStack) c3.getSource(), EquipmentSlot.MAINHAND), output);
            })).then(Commands.literal("offhand").executes(c4 -> {
                return dropFishingLoot(c4, LootTableArgument.getLootTable(c4, "loot_table"), BlockPosArgument.getLoadedBlockPos(c4, "pos"), getSourceHandItem((CommandSourceStack) c4.getSource(), EquipmentSlot.OFFHAND), output);
            }))))).then(Commands.literal("loot").then(Commands.argument("loot_table", LootTableArgument.lootTable(LootContextParamSets.CHEST)).executes(c5 -> {
                return dropChestLoot(c5, LootTableArgument.getLootTable(c5, "loot_table"), output);
            }))).then(Commands.literal("kill").then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.entity()).executes(c6 -> {
                return dropKillLoot(c6, EntityArgument.getEntity(c6, JigsawBlockEntity.TARGET), output);
            }))).then(Commands.literal("mine").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c7 -> {
                return dropBlockLoot(c7, BlockPosArgument.getLoadedBlockPos(c7, "pos"), ItemStack.EMPTY, output);
            }).then(Commands.argument("tool", ItemArgument.item()).executes(c8 -> {
                return dropBlockLoot(c8, BlockPosArgument.getLoadedBlockPos(c8, "pos"), ItemArgument.getItem(c8, "tool").createItemStack(1), output);
            })).then(Commands.literal("mainhand").executes(c9 -> {
                return dropBlockLoot(c9, BlockPosArgument.getLoadedBlockPos(c9, "pos"), getSourceHandItem((CommandSourceStack) c9.getSource(), EquipmentSlot.MAINHAND), output);
            })).then(Commands.literal("offhand").executes(c10 -> {
                return dropBlockLoot(c10, BlockPosArgument.getLoadedBlockPos(c10, "pos"), getSourceHandItem((CommandSourceStack) c10.getSource(), EquipmentSlot.OFFHAND), output);
            }))));
        }));
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T addTargets(final T root, final TailProvider tail) {
        return (T) root.then(Commands.literal("replace").then(Commands.literal(SpawnData.ENTITY_TAG).then(Commands.argument(StructureTemplate.ENTITIES_TAG, EntityArgument.entities()).then(tail.construct(Commands.argument("slot", SlotArgument.slot()), c, drops, usedItems -> {
            entityReplace(EntityArgument.getEntities(c, StructureTemplate.ENTITIES_TAG), SlotArgument.getSlot(c, "slot"), drops.size(), drops, usedItems);
        }).then(tail.construct(Commands.argument(ItemInstance.FIELD_COUNT, IntegerArgument.integer(0)), c2, drops2, usedItems2 -> {
            entityReplace(EntityArgument.getEntities(c2, StructureTemplate.ENTITIES_TAG), SlotArgument.getSlot(c2, "slot"), IntegerArgument.getInteger(c2, ItemInstance.FIELD_COUNT), drops2, usedItems2);
        }))))).then(Commands.literal("block").then(Commands.argument("targetPos", BlockPosArgument.blockPos()).then(tail.construct(Commands.argument("slot", SlotArgument.slot()), c3, drops3, usedItems3 -> {
            blockReplace((CommandSourceStack) c3.getSource(), BlockPosArgument.getLoadedBlockPos(c3, "targetPos"), SlotArgument.getSlot(c3, "slot"), drops3.size(), drops3, usedItems3);
        }).then(tail.construct(Commands.argument(ItemInstance.FIELD_COUNT, IntegerArgument.integer(0)), c4, drops4, usedItems4 -> {
            blockReplace((CommandSourceStack) c4.getSource(), BlockPosArgument.getLoadedBlockPos(c4, "targetPos"), IntegerArgument.getInteger(c4, "slot"), IntegerArgument.getInteger(c4, ItemInstance.FIELD_COUNT), drops4, usedItems4);
        })))))).then(Commands.literal("insert").then(tail.construct(Commands.argument("targetPos", BlockPosArgument.blockPos()), c5, drops5, usedItems5 -> {
            blockDistribute((CommandSourceStack) c5.getSource(), BlockPosArgument.getLoadedBlockPos(c5, "targetPos"), drops5, usedItems5);
        }))).then(Commands.literal("give").then(tail.construct(Commands.argument("players", EntityArgument.players()), c6, drops6, usedItems6 -> {
            playerGive(EntityArgument.getPlayers(c6, "players"), drops6, usedItems6);
        }))).then(Commands.literal("spawn").then(tail.construct(Commands.argument("targetPos", Vec3Argument.vec3()), c7, drops7, usedItems7 -> {
            dropInWorld((CommandSourceStack) c7.getSource(), Vec3Argument.getVec3(c7, "targetPos"), drops7, usedItems7);
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void blockDistribute(final CommandSourceStack source, final BlockPos pos, final List<ItemStack> drops, final CommandResponseTracker<ItemStack> usedItems) throws CommandSyntaxException {
        Container container = BlockItemAccessor.getContainer(source, pos, ItemCommands.ERROR_TARGET_NOT_A_CONTAINER);
        for (ItemStack drop : drops) {
            if (distributeToContainer(container, drop.copy())) {
                container.setChanged();
                usedItems.track(drop);
            }
        }
    }

    private static boolean distributeToContainer(final Container container, final ItemStack itemStack) {
        boolean changed = false;
        int slot = 0;
        while (true) {
            if (slot >= container.getContainerSize() || itemStack.isEmpty()) {
                break;
            }
            ItemStack current = container.getItem(slot);
            if (container.canPlaceItem(slot, itemStack)) {
                if (current.isEmpty()) {
                    container.setItem(slot, itemStack);
                    changed = true;
                    break;
                } else if (canMergeItems(current, itemStack)) {
                    int space = itemStack.getMaxStackSize() - current.getCount();
                    int count = Math.min(itemStack.getCount(), space);
                    itemStack.shrink(count);
                    current.grow(count);
                    changed = true;
                }
            }
            slot++;
        }
        return changed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void blockReplace(final CommandSourceStack source, final BlockPos pos, final int startSlot, final int slotCount, final List<ItemStack> drops, final CommandResponseTracker<ItemStack> usedItems) throws CommandSyntaxException {
        Container container = BlockItemAccessor.getContainer(source, pos, ItemCommands.ERROR_TARGET_NOT_A_CONTAINER);
        int maxSlot = container.getContainerSize();
        if (startSlot < 0 || startSlot >= maxSlot) {
            throw ItemCommands.ERROR_TARGET_INAPPLICABLE_SLOT.create(Integer.valueOf(startSlot));
        }
        int i = 0;
        while (i < slotCount) {
            int slot = startSlot + i;
            ItemStack toAdd = i < drops.size() ? drops.get(i) : ItemStack.EMPTY;
            if (container.canPlaceItem(slot, toAdd)) {
                container.setItem(slot, toAdd);
                usedItems.track(toAdd);
            }
            i++;
        }
    }

    private static boolean canMergeItems(final ItemStack a, final ItemStack b) {
        return a.getCount() <= a.getMaxStackSize() && ItemStack.isSameItemSameComponents(a, b);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void playerGive(final Collection<ServerPlayer> players, final List<ItemStack> drops, final CommandResponseTracker<ItemStack> usedItems) {
        for (ItemStack drop : drops) {
            for (ServerPlayer player : players) {
                if (player.getInventory().add(drop.copy())) {
                    usedItems.track(drop);
                }
            }
        }
    }

    private static void setSlots(final Entity entity, final List<ItemStack> itemsToSet, final int startSlot, final int count, final CommandResponseTracker<ItemStack> usedItems) {
        int i = 0;
        while (i < count) {
            ItemStack item = i < itemsToSet.size() ? itemsToSet.get(i) : ItemStack.EMPTY;
            SlotAccess slotAccess = entity.getSlot(startSlot + i);
            if (slotAccess != null && slotAccess.set(item.copy())) {
                usedItems.track(item);
            }
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void entityReplace(final Collection<? extends Entity> entities, final int startSlot, final int count, final List<ItemStack> drops, final CommandResponseTracker<ItemStack> usedItems) {
        for (Entity entity : entities) {
            if (entity instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) entity;
                setSlots(entity, drops, startSlot, count, usedItems);
                player.containerMenu.broadcastChanges();
            } else {
                setSlots(entity, drops, startSlot, count, usedItems);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dropInWorld(final CommandSourceStack source, final Vec3 pos, final List<ItemStack> drops, final CommandResponseTracker<ItemStack> usedItems) {
        ServerLevel level = source.getLevel();
        drops.forEach(drop -> {
            ItemEntity entity = new ItemEntity(level, pos.x, pos.y, pos.z, drop.copy());
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
            usedItems.track(drop);
        });
    }

    private static ItemStack getSourceHandItem(final CommandSourceStack source, final EquipmentSlot slot) throws CommandSyntaxException {
        Entity entity = source.getEntityOrException();
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            return livingEntity.getItemBySlot(slot);
        }
        throw ERROR_NO_HELD_ITEMS.create(entity.getDisplayName());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dropBlockLoot(final CommandContext<CommandSourceStack> context, final BlockPos pos, final ItemInstance tool, final DropConsumer output) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack) context.getSource();
        ServerLevel level = source.getLevel();
        BlockState blockState = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        Optional<ResourceKey<LootTable>> lootTable = blockState.getBlock().getLootTable();
        if (lootTable.isEmpty()) {
            throw ERROR_NO_BLOCK_LOOT_TABLE.create(blockState.getBlock().getName());
        }
        LootParams.Builder lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.BLOCK_STATE, blockState).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).withParameter(LootContextParams.TOOL, tool);
        List<ItemStack> drops = blockState.getDrops(lootParams);
        CommandResponseTracker<ItemStack> usedItems = CommandResponseTracker.create();
        output.accept(context, drops, usedItems);
        return usedItems.sendFeedback(source, false, (CommandResponseTracker.MessagesWithArg<? super ItemStack, CommandResponseTracker.MessagesWithArg<ItemStack, ResourceKey<LootTable>>>) RESPONSE_WITH_LOOT_TABLE, (CommandResponseTracker.MessagesWithArg<ItemStack, ResourceKey<LootTable>>) lootTable.get());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dropKillLoot(final CommandContext<CommandSourceStack> context, final Entity target, final DropConsumer output) throws CommandSyntaxException {
        Optional<ResourceKey<LootTable>> lootTableId = target.getLootTable();
        if (lootTableId.isEmpty()) {
            throw ERROR_NO_ENTITY_LOOT_TABLE.create(target.getDisplayName());
        }
        CommandSourceStack source = (CommandSourceStack) context.getSource();
        LootParams.Builder builder = new LootParams.Builder(source.getLevel());
        Entity killer = source.getEntity();
        if (killer instanceof Player) {
            Player player = (Player) killer;
            builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);
        }
        builder.withParameter(LootContextParams.DAMAGE_SOURCE, target.damageSources().magic());
        builder.withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, killer);
        builder.withOptionalParameter(LootContextParams.ATTACKING_ENTITY, killer);
        builder.withParameter(LootContextParams.THIS_ENTITY, target);
        builder.withParameter(LootContextParams.ORIGIN, source.getPosition());
        LootParams lootParams = builder.create(LootContextParamSets.ENTITY);
        LootTable lootTable = source.getServer().reloadableRegistries().getLootTable(lootTableId.get());
        ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(lootParams);
        CommandResponseTracker<ItemStack> usedItems = CommandResponseTracker.create();
        output.accept(context, randomItems, usedItems);
        return usedItems.sendFeedback(source, false, (CommandResponseTracker.MessagesWithArg<? super ItemStack, CommandResponseTracker.MessagesWithArg<ItemStack, ResourceKey<LootTable>>>) RESPONSE_WITH_LOOT_TABLE, (CommandResponseTracker.MessagesWithArg<ItemStack, ResourceKey<LootTable>>) lootTableId.get());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dropChestLoot(final CommandContext<CommandSourceStack> context, final ValidationWrapper<LootTable> lootTable, final DropConsumer output) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack) context.getSource();
        LootParams lootParams = new LootParams.Builder(source.getLevel()).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).withParameter(LootContextParams.ORIGIN, source.getPosition()).create(LootContextParamSets.CHEST);
        return drop(context, lootTable.validateAndGet(LootContextParamSets.CHEST), lootParams, output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dropFishingLoot(final CommandContext<CommandSourceStack> context, final ValidationWrapper<LootTable> lootTable, final BlockPos pos, final ItemInstance tool, final DropConsumer output) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack) context.getSource();
        LootParams lootParams = new LootParams.Builder(source.getLevel()).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).create(LootContextParamSets.FISHING);
        return drop(context, lootTable.validateAndGet(LootContextParamSets.FISHING), lootParams, output);
    }

    private static int drop(final CommandContext<CommandSourceStack> context, final Holder<LootTable> lootTable, final LootParams lootParams, final DropConsumer output) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack) context.getSource();
        ObjectArrayList<ItemStack> randomItems = lootTable.value().getRandomItems(lootParams);
        CommandResponseTracker<ItemStack> usedItems = CommandResponseTracker.create();
        output.accept(context, randomItems, usedItems);
        return usedItems.sendFeedback(source, false, RESPONSE_WITHOUT_LOOT_TABLE);
    }
}
