package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TradeWithVillager.class */
public class TradeWithVillager extends Behavior<Villager> {
    private Set<Item> trades;

    public TradeWithVillager() {
        super(ImmutableMap.of(MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
        this.trades = ImmutableSet.of();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final Villager body) {
        return BehaviorUtils.targetIsValid(body.getBrain(), MemoryModuleType.INTERACTION_TARGET, EntityTypes.VILLAGER);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Villager body, final long timestamp) {
        return checkExtraStartConditions(level, body);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Villager myBody, final long timestamp) {
        Villager target = (Villager) myBody.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
        BehaviorUtils.lockGazeAndWalkToEachOther(myBody, target, 0.5f, 2);
        this.trades = figureOutWhatIAmWillingToTrade(myBody, target);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final Villager body, final long timestamp) {
        Villager target = (Villager) body.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
        if (body.distanceToSqr(target) > 5.0d) {
            return;
        }
        BehaviorUtils.lockGazeAndWalkToEachOther(body, target, 0.5f, 2);
        body.gossip(level, target, timestamp);
        boolean isFarmer = body.getVillagerData().profession().is(VillagerProfession.FARMER);
        if (body.hasExcessFood() && (isFarmer || target.wantsMoreFood())) {
            throwHalfStack(body, itemStack -> {
                return itemStack.has(DataComponents.VILLAGER_FOOD);
            }, target);
        }
        if (isFarmer && body.getInventory().countItem(Items.WHEAT) > Items.WHEAT.getDefaultMaxStackSize() / 2) {
            throwHalfStack(body, itemStack2 -> {
                return itemStack2.is((ItemStack) Items.WHEAT);
            }, target);
        }
        if (!this.trades.isEmpty() && body.getInventory().hasAnyOf(this.trades)) {
            throwHalfStack(body, itemStack3 -> {
                return this.trades.contains(itemStack3.getItem());
            }, target);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final Villager body, final long timestamp) {
        body.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
    }

    private static Set<Item> figureOutWhatIAmWillingToTrade(final Villager myBody, final Villager target) {
        ImmutableSet<Item> targetItems = target.getVillagerData().profession().value().requestedItems();
        ImmutableSet<Item> selfItems = myBody.getVillagerData().profession().value().requestedItems();
        return (Set) targetItems.stream().filter(entry -> {
            return !selfItems.contains(entry);
        }).collect(Collectors.toSet());
    }

    private static void throwHalfStack(final Villager villager, final Predicate<ItemStack> predicate, final LivingEntity target) {
        int count;
        SimpleContainer inventory = villager.getInventory();
        ItemStack toThrow = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty() && predicate.test(itemStack)) {
                if (itemStack.getCount() > itemStack.getMaxStackSize() / 2) {
                    count = itemStack.getCount() / 2;
                } else if (itemStack.getCount() > 24) {
                    count = itemStack.getCount() - 24;
                }
                toThrow = itemStack.split(count);
                break;
            }
        }
        if (!toThrow.isEmpty()) {
            BehaviorUtils.throwItem(villager, toThrow, target.position());
        }
    }
}
