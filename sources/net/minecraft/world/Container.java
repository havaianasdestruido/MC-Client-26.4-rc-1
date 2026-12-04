package net.minecraft.world;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/Container.class */
public interface Container extends Clearable, Iterable<ItemStack>, SlotProvider {
    public static final float DEFAULT_DISTANCE_BUFFER = 4.0f;

    int getContainerSize();

    boolean isEmpty();

    ItemStack getItem(int slot);

    ItemStack removeItem(int slot, int count);

    ItemStack removeItemNoUpdate(int slot);

    void setItem(int slot, ItemStack itemStack);

    void setChanged();

    boolean stillValid(Player player);

    default int getMaxStackSize() {
        return 99;
    }

    default int getMaxStackSize(final ItemStack itemStack) {
        return Math.min(getMaxStackSize(), itemStack.getMaxStackSize());
    }

    default void startOpen(final ContainerUser containerUser) {
    }

    default void stopOpen(final ContainerUser containerUser) {
    }

    default List<ContainerUser> getEntitiesWithContainerOpen() {
        return List.of();
    }

    default boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        return true;
    }

    default boolean canTakeItem(final Container into, final int slot, final ItemStack itemStack) {
        return true;
    }

    default int countItem(final Item item) {
        int count = 0;
        for (ItemStack slotItem : this) {
            if (slotItem.getItem().equals(item)) {
                count += slotItem.getCount();
            }
        }
        return count;
    }

    default boolean hasAnyOf(final Set<Item> item) {
        return hasAnyMatching(stack -> {
            return !stack.isEmpty() && item.contains(stack.getItem());
        });
    }

    default boolean hasAnyMatching(final Predicate<ItemStack> predicate) {
        for (ItemStack slotItem : this) {
            if (predicate.test(slotItem)) {
                return true;
            }
        }
        return false;
    }

    static boolean stillValidBlockEntity(final BlockEntity blockEntity, final Player player) {
        return stillValidBlockEntity(blockEntity, player, 4.0f);
    }

    static boolean stillValidBlockEntity(final BlockEntity blockEntity, final Player player, final float distanceBuffer) {
        Level level = blockEntity.getLevel();
        BlockPos worldPosition = blockEntity.getBlockPos();
        if (level == null || level.getBlockEntity(worldPosition) != blockEntity) {
            return false;
        }
        return player.isWithinBlockInteractionRange(worldPosition, distanceBuffer);
    }

    @Override // net.minecraft.world.entity.SlotProvider
    default SlotAccess getSlot(final int slot) {
        if (slot < 0 || slot >= getContainerSize()) {
            return null;
        }
        return new SlotAccess(this) { // from class: net.minecraft.world.Container.1
            final /* synthetic */ Container this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public ItemStack get() {
                return this.this$0.getItem(slot);
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public boolean set(final ItemStack itemStack) {
                this.this$0.setItem(slot, itemStack);
                return true;
            }
        };
    }

    /* loaded from: client (1).jar:net/minecraft/world/Container$ContainerIterator.class */
    public static class ContainerIterator implements Iterator<ItemStack> {
        private final Container container;
        private int index;
        private final int size;

        public ContainerIterator(final Container container) {
            this.container = container;
            this.size = container.getContainerSize();
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this.index < this.size;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // java.util.Iterator
        public ItemStack next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            Container container = this.container;
            int i = this.index;
            this.index = i + 1;
            return container.getItem(i);
        }
    }

    @Override // java.lang.Iterable
    default Iterator<ItemStack> iterator() {
        return new ContainerIterator(this);
    }
}
