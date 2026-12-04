package net.minecraft.server.commands.item;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LootModifierArgument;
import net.minecraft.commands.arguments.SlotSourceArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.ArgProvider;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.slot.CountingModifier;
import net.minecraft.world.item.slot.SlotCollection;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.item.slot.TrackingSlotSelector;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/* loaded from: client (1).jar:net/minecraft/server/commands/item/ItemCommands.class */
public class ItemCommands {
    public static final Dynamic3CommandExceptionType ERROR_TARGET_NOT_A_CONTAINER = new Dynamic3CommandExceptionType(x, y, z -> {
        return Component.translatableEscape("commands.item.target.not_a_container", x, y, z);
    });
    public static final Dynamic3CommandExceptionType ERROR_SOURCE_NOT_A_CONTAINER = new Dynamic3CommandExceptionType(x, y, z -> {
        return Component.translatableEscape("commands.item.source.not_a_container", x, y, z);
    });
    public static final DynamicCommandExceptionType ERROR_TARGET_INAPPLICABLE_SLOT = new DynamicCommandExceptionType(slot -> {
        return Component.translatableEscape("commands.item.target.no_such_slot", slot);
    });
    private static final SimpleCommandExceptionType ERROR_TARGET_INAPPLICABLE_UNNAMED_SLOT = new SimpleCommandExceptionType(Component.translatable("commands.item.target.no_such_slot.unnamed"));
    private static final DynamicCommandExceptionType ERROR_SOURCE_INAPPLICABLE_SLOT = new DynamicCommandExceptionType(slot -> {
        return Component.translatableEscape("commands.item.source.no_such_slot", slot);
    });
    private static final SimpleCommandExceptionType ERROR_SOURCE_INAPPLICABLE_UNNAMED_SLOT = new SimpleCommandExceptionType(Component.translatable("commands.item.source.no_such_slot.unnamed"));
    public static final SimpleCommandExceptionType ERROR_TARGET_NO_CHANGES = new SimpleCommandExceptionType(Component.translatable("commands.item.target.failed"));
    public static final DynamicCommandExceptionType ERROR_TARGET_NO_CHANGES_KNOWN_ITEM = new DynamicCommandExceptionType(item -> {
        return Component.translatableEscape("commands.item.target.failed.known_item", item);
    });
    public static final List<ArgProvider.Factory<ItemAccessor<?>>> ALL_PROVIDERS = List.of(EntityItemAccessor.PROVIDER, BlockItemAccessor.PROVIDER);
    public static final List<ArgProvider<ItemAccessor<?>>> TARGET_PROVIDERS = ArgProvider.buildList(JigsawBlockEntity.TARGET, ALL_PROVIDERS);
    public static final List<ArgProvider<ItemAccessor<?>>> SOURCE_PROVIDERS = ArgProvider.buildList("source", ALL_PROVIDERS);
    public static final ContextKeySet SLOT_SOURCE_CONTEXT = LootContextParamSets.COMMAND_SLOT_SOURCE;

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/item/ItemCommands$ItemDistributor.class */
    public interface ItemDistributor {
        ItemProvider apply(Collection<ItemStack> items);
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(DecoratedPotBlockEntity.TAG_ITEM).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        for (ArgProvider<ItemAccessor<?>> targetProvider : TARGET_PROVIDERS) {
            root.then(wrapSetItems(Commands.literal("replace"), targetProvider, ItemCommands::replaceItemProvider, true)).then(wrapSetItems(Commands.literal("fill"), targetProvider, ItemCommands::fillItemProvider, true)).then(wrapSetItems(Commands.literal("override"), targetProvider, ItemCommands::overrideItemProvider, false)).then(targetProvider.wrap(Commands.literal("modify"), p -> {
                return p.then(Commands.argument("slots", SlotSourceArgument.slotSource(SLOT_SOURCE_CONTEXT)).then(Commands.argument("modifier", LootModifierArgument.lootModifier(LootContextParamSets.COMMAND_MODIFIER)).executes(c -> {
                    return modifyItems((CommandSourceStack) c.getSource(), (ItemAccessor) targetProvider.access(c), SlotSourceArgument.getSlotSource(c, "slots"), LootModifierArgument.getLootModifier(c, "modifier"));
                })));
            }));
        }
        dispatcher.register(root);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wrapSetItems(final ArgumentBuilder<CommandSourceStack, ?> builder, final ArgProvider<ItemAccessor<?>> targetProvider, final ItemDistributor distributor, final boolean requireNonEmptySlotSource) {
        return targetProvider.wrap(builder, t -> {
            RequiredArgumentBuilder argument = Commands.argument("slots", SlotSourceArgument.slotSource(SLOT_SOURCE_CONTEXT));
            for (ArgProvider<ItemAccessor<?>> sourceProvider : SOURCE_PROVIDERS) {
                argument.then(sourceProvider.wrap(Commands.literal("from"), p -> {
                    return p.then(Commands.argument("sourceSlots", SlotSourceArgument.slotSource(SLOT_SOURCE_CONTEXT)).executes(c -> {
                        return setItems((CommandSourceStack) c.getSource(), (ItemAccessor) targetProvider.access(c), SlotSourceArgument.getSlotSource(c, "slots"), distributor, getItems((CommandSourceStack) c.getSource(), (ItemAccessor) sourceProvider.access(c), SlotSourceArgument.getSlotSource(c, "sourceSlots"), requireNonEmptySlotSource, null));
                    }).then(Commands.argument("modifier", LootModifierArgument.lootModifier(LootContextParamSets.COMMAND_MODIFIER)).executes(c2 -> {
                        return setItems((CommandSourceStack) c2.getSource(), (ItemAccessor) targetProvider.access(c2), SlotSourceArgument.getSlotSource(c2, "slots"), distributor, getItems((CommandSourceStack) c2.getSource(), (ItemAccessor) sourceProvider.access(c2), SlotSourceArgument.getSlotSource(c2, "sourceSlots"), requireNonEmptySlotSource, LootModifierArgument.getLootModifier(c2, "modifier")));
                    })));
                }));
            }
            argument.then(Commands.literal("with").then(Commands.argument(DecoratedPotBlockEntity.TAG_ITEM, ItemArgument.item()).executes(c -> {
                return setItem((CommandSourceStack) c.getSource(), (ItemAccessor) targetProvider.access(c), SlotSourceArgument.getSlotSource(c, "slots"), distributor, ItemArgument.getItem(c, DecoratedPotBlockEntity.TAG_ITEM).createItemStack(1));
            }).then(Commands.argument(ItemInstance.FIELD_COUNT, IntegerArgument.integer(1, 99)).executes(c2 -> {
                return setItem((CommandSourceStack) c2.getSource(), (ItemAccessor) targetProvider.access(c2), SlotSourceArgument.getSlotSource(c2, "slots"), distributor, ItemArgument.getItem(c2, DecoratedPotBlockEntity.TAG_ITEM).createItemStack(IntegerArgument.getInteger(c2, ItemInstance.FIELD_COUNT)));
            }))));
            return t.then(argument);
        });
    }

    public static ItemProvider replaceItemProvider(final Collection<ItemStack> items) {
        return ItemProvider.of(items);
    }

    public static ItemProvider fillItemProvider(final Collection<ItemStack> items) {
        return ItemProvider.cycle(items);
    }

    public static ItemProvider overrideItemProvider(final Collection<ItemStack> items) {
        return ItemProvider.of(items).orElseProvide(ItemStack.EMPTY);
    }

    private static <Target> int setItems(final CommandSourceStack source, final ItemAccessor<Target> accessor, final SlotSourceArgument.SlotResult slotSource, final ItemProvider items, final ItemStack knownItem) throws CommandSyntaxException {
        TrackingSlotSelector slotSelector = new TrackingSlotSelector();
        CommandResponseTracker<Target> tracker = CommandResponseTracker.create();
        accessor.setItems(source, slotSource.value(), target, slots -> {
            items.restart();
            int count = slots.replaceSlotItems(items, slotSelector);
            tracker.track((CommandResponseTracker) target, count);
            return count;
        });
        if (slotSelector.selectedCount() == 0) {
            Optional<String> name = slotSource.name();
            DynamicCommandExceptionType dynamicCommandExceptionType = ERROR_TARGET_INAPPLICABLE_SLOT;
            Objects.requireNonNull(dynamicCommandExceptionType);
            Optional<U> map = name.map((v1) -> {
                return r1.create(v1);
            });
            SimpleCommandExceptionType simpleCommandExceptionType = ERROR_TARGET_INAPPLICABLE_UNNAMED_SLOT;
            Objects.requireNonNull(simpleCommandExceptionType);
            throw ((CommandSyntaxException) map.orElseGet(this::create));
        }
        return accessor.getReplaceSuccess(source, tracker, knownItem);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setItems(final CommandSourceStack source, final ItemAccessor<?> accessor, final SlotSourceArgument.SlotResult slotSource, final ItemDistributor distributor, final Collection<ItemStack> items) throws CommandSyntaxException {
        return setItems(source, accessor, slotSource, distributor.apply(items), (ItemStack) null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setItem(final CommandSourceStack source, final ItemAccessor<?> accessor, final SlotSourceArgument.SlotResult slotSource, final ItemDistributor distributor, final ItemStack item) throws CommandSyntaxException {
        return setItems(source, accessor, slotSource, distributor.apply(List.of(item)), item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <Target> int modifyItems(final CommandSourceStack source, final ItemAccessor<Target> accessor, final SlotSourceArgument.SlotResult slotSource, final ValidationWrapper<LootItemFunction> modifier) throws CommandSyntaxException {
        TrackingSlotSelector slotSelector = new TrackingSlotSelector();
        CountingModifier countingModifier = new CountingModifier(applyModifier(source, modifier));
        CommandResponseTracker<Target> tracker = CommandResponseTracker.create();
        accessor.setItems(source, slotSource.value(), target, slots -> {
            int lastUpdated = countingModifier.updatedCount();
            slots.modifySlots(countingModifier, slotSelector);
            int count = countingModifier.updatedCount() - lastUpdated;
            tracker.track((CommandResponseTracker) target, count);
            return count;
        });
        if (slotSelector.selectedCount() == 0) {
            Optional<String> name = slotSource.name();
            DynamicCommandExceptionType dynamicCommandExceptionType = ERROR_TARGET_INAPPLICABLE_SLOT;
            Objects.requireNonNull(dynamicCommandExceptionType);
            Optional<U> map = name.map((v1) -> {
                return r1.create(v1);
            });
            SimpleCommandExceptionType simpleCommandExceptionType = ERROR_TARGET_INAPPLICABLE_UNNAMED_SLOT;
            Objects.requireNonNull(simpleCommandExceptionType);
            throw ((CommandSyntaxException) map.orElseGet(this::create));
        }
        return accessor.getModifySuccess(source, tracker);
    }

    private static Collection<ItemStack> getItems(final CommandSourceStack source, final ItemAccessor<?> accessor, final SlotSourceArgument.SlotResult slotSource, final boolean requireNonEmptySlotSource, final ValidationWrapper<LootItemFunction> modifier) throws CommandSyntaxException {
        Collection<ItemStack> list;
        SlotCollection slots = accessor.getSlots(source, slotSource.value());
        if (modifier != null) {
            list = slots.itemCopies().map(applyModifier(source, modifier)).toList();
        } else {
            list = slots.itemCopies().toList();
        }
        Collection<ItemStack> items = list;
        if (requireNonEmptySlotSource && items.isEmpty()) {
            Optional<String> name = slotSource.name();
            DynamicCommandExceptionType dynamicCommandExceptionType = ERROR_SOURCE_INAPPLICABLE_SLOT;
            Objects.requireNonNull(dynamicCommandExceptionType);
            Optional<U> map = name.map((v1) -> {
                return r1.create(v1);
            });
            SimpleCommandExceptionType simpleCommandExceptionType = ERROR_SOURCE_INAPPLICABLE_UNNAMED_SLOT;
            Objects.requireNonNull(simpleCommandExceptionType);
            throw ((CommandSyntaxException) map.orElseGet(this::create));
        }
        return items;
    }

    private static UnaryOperator<ItemStack> applyModifier(final CommandSourceStack source, final ValidationWrapper<LootItemFunction> modifierWrapper) throws CommandSyntaxException {
        LootItemFunction modifier = modifierWrapper.validateAndGet(LootContextParamSets.COMMAND_MODIFIER).value();
        LootParams lootParams = new LootParams.Builder(source.getLevel()).withParameter(LootContextParams.ORIGIN, source.getPosition()).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).create(LootContextParamSets.COMMAND_MODIFIER);
        LootContext context = new LootContext.Builder(lootParams).create(Optional.empty());
        context.pushVisitedElement(LootContext.createVisitedEntry(modifier));
        return item -> {
            ItemStack newItem = modifier.apply(item, context);
            newItem.limitSize(newItem.getMaxStackSize());
            return newItem;
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static SlotCollection getSlotsFromProvider(final CommandSourceStack source, final SlotProvider container, final ValidationWrapper<SlotSource> wrappedSlotSource) throws CommandSyntaxException {
        SlotSource slotSource = wrappedSlotSource.validateAndGet(SLOT_SOURCE_CONTEXT).value();
        LootParams lootParams = new LootParams.Builder(source.getLevel()).withParameter(LootContextParams.ORIGIN, source.getPosition()).withParameter(LootContextParams.CONTAINER, container).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).create(SLOT_SOURCE_CONTEXT);
        LootContext context = new LootContext.Builder(lootParams).create(Optional.empty());
        context.pushVisitedElement(LootContext.createVisitedEntry(slotSource));
        return slotSource.provide(context);
    }
}
