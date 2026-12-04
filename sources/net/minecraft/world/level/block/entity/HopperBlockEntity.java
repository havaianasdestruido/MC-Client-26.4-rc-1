package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/HopperBlockEntity.class */
public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {
    public static final int MOVE_ITEM_SPEED = 8;
    public static final int HOPPER_CONTAINER_SIZE = 5;
    private static final int NO_COOLDOWN_TIME = -1;
    private NonNullList<ItemStack> items;
    private int cooldownTime;
    private long tickedGameTime;
    private Direction facing;
    private static final int[][] CACHED_SLOTS = new int[54];
    private static final Component DEFAULT_NAME = Component.translatable("container.hopper");

    public HopperBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.HOPPER, worldPosition, blockState);
        this.items = NonNullList.withSize(5, ItemStack.EMPTY);
        this.cooldownTime = -1;
        this.facing = (Direction) blockState.getValue(HopperBlock.FACING);
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
        this.cooldownTime = input.getIntOr("TransferCooldown", -1);
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
        output.putInt("TransferCooldown", this.cooldownTime);
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.items.size();
    }

    @Override // net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity, net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        unpackLootTable(null);
        return ContainerHelper.removeItem(getItems(), slot, count);
    }

    @Override // net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity, net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        unpackLootTable(null);
        getItems().set(slot, itemStack);
        itemStack.limitSize(getMaxStackSize(itemStack));
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setBlockState(final BlockState blockState) {
        super.setBlockState(blockState);
        this.facing = (Direction) blockState.getValue(HopperBlock.FACING);
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected Component getDefaultName() {
        return DEFAULT_NAME;
    }

    public static void pushItemsTick(final Level level, final BlockPos pos, final BlockState state, final HopperBlockEntity entity) {
        entity.cooldownTime--;
        entity.tickedGameTime = level.getGameTime();
        if (!entity.isOnCooldown()) {
            entity.setCooldown(0);
            tryMoveItems(level, pos, state, entity, () -> {
                return suckInItems(level, entity);
            });
        }
    }

    private static boolean tryMoveItems(final Level level, final BlockPos pos, final BlockState state, final HopperBlockEntity entity, final BooleanSupplier action) {
        if (!level.isClientSide() && !entity.isOnCooldown() && ((Boolean) state.getValue(HopperBlock.ENABLED)).booleanValue()) {
            boolean changed = false;
            if (!entity.isEmpty()) {
                changed = ejectItems(level, pos, entity);
            }
            if (!entity.inventoryFull()) {
                changed |= action.getAsBoolean();
            }
            if (changed) {
                entity.setCooldown(8);
                setChanged(level, pos, state);
                return true;
            }
            return false;
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:5:0x0011  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean inventoryFull() {
        /*
            r3 = this;
            r0 = r3
            net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> r0 = r0.items
            java.util.Iterator r0 = r0.iterator()
            r4 = r0
        L8:
            r0 = r4
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L32
            r0 = r4
            java.lang.Object r0 = r0.next()
            net.minecraft.world.item.ItemStack r0 = (net.minecraft.world.item.ItemStack) r0
            r5 = r0
            r0 = r5
            boolean r0 = r0.isEmpty()
            if (r0 != 0) goto L2d
            r0 = r5
            int r0 = r0.getCount()
            r1 = r5
            int r1 = r1.getMaxStackSize()
            if (r0 == r1) goto L2f
        L2d:
            r0 = 0
            return r0
        L2f:
            goto L8
        L32:
            r0 = 1
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.HopperBlockEntity.inventoryFull():boolean");
    }

    private static boolean ejectItems(final Level level, final BlockPos blockPos, final HopperBlockEntity self) {
        Container container = getAttachedContainer(level, blockPos, self);
        if (container == null) {
            return false;
        }
        Direction direction = self.facing.getOpposite();
        if (isFullContainer(container, direction)) {
            return false;
        }
        for (int slot = 0; slot < self.getContainerSize(); slot++) {
            ItemStack itemStack = self.getItem(slot);
            if (!itemStack.isEmpty()) {
                int originalCount = itemStack.getCount();
                ItemStack result = addItem(self, container, self.removeItem(slot, 1), direction);
                if (result.isEmpty()) {
                    container.setChanged();
                    return true;
                }
                itemStack.setCount(originalCount);
                if (originalCount == 1) {
                    self.setItem(slot, itemStack);
                }
            }
        }
        return false;
    }

    private static int[] getSlots(final Container container, final Direction direction) {
        if (container instanceof WorldlyContainer) {
            WorldlyContainer worldlyContainer = (WorldlyContainer) container;
            return worldlyContainer.getSlotsForFace(direction);
        }
        int containerSize = container.getContainerSize();
        if (containerSize < CACHED_SLOTS.length) {
            int[] cachedSlots = CACHED_SLOTS[containerSize];
            if (cachedSlots != null) {
                return cachedSlots;
            }
            int[] slots = createFlatSlots(containerSize);
            CACHED_SLOTS[containerSize] = slots;
            return slots;
        }
        return createFlatSlots(containerSize);
    }

    private static int[] createFlatSlots(final int containerSize) {
        int[] slots = new int[containerSize];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }

    private static boolean isFullContainer(final Container container, final Direction direction) {
        int[] slots = getSlots(container, direction);
        for (int slot : slots) {
            ItemStack itemStack = container.getItem(slot);
            if (itemStack.getCount() < itemStack.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }

    public static boolean suckInItems(final Level level, final Hopper hopper) {
        int[] slots;
        BlockPos blockPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0d, hopper.getLevelZ());
        BlockState blockState = level.getBlockState(blockPos);
        Container container = getSourceContainer(level, hopper, blockPos, blockState);
        if (container != null) {
            Direction direction = Direction.DOWN;
            for (int slot : getSlots(container, direction)) {
                if (tryTakeInItemFromSlot(hopper, container, slot, direction)) {
                    return true;
                }
            }
            return false;
        }
        boolean isBlocked = hopper.isGridAligned() && blockState.isCollisionShapeFullBlock(level, blockPos) && !blockState.is((TagKey) BlockTags.DOES_NOT_BLOCK_HOPPERS);
        if (!isBlocked) {
            for (ItemEntity entity : getItemsAtAndAbove(level, hopper)) {
                if (addItem(hopper, entity)) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    private static boolean tryTakeInItemFromSlot(final Hopper hopper, final Container container, final int slot, final Direction direction) {
        ItemStack itemStack = container.getItem(slot);
        if (!itemStack.isEmpty() && canTakeItemFromContainer(hopper, container, itemStack, slot, direction)) {
            int originalCount = itemStack.getCount();
            ItemStack result = addItem(container, hopper, container.removeItem(slot, 1), null);
            if (result.isEmpty()) {
                container.setChanged();
                return true;
            }
            itemStack.setCount(originalCount);
            if (originalCount == 1) {
                container.setItem(slot, itemStack);
                return false;
            }
            return false;
        }
        return false;
    }

    public static boolean addItem(final Container container, final ItemEntity entity) {
        boolean changed = false;
        ItemStack copy = entity.getItem().copy();
        ItemStack result = addItem(null, container, copy, null);
        if (result.isEmpty()) {
            changed = true;
            entity.setItem(ItemStack.EMPTY);
            entity.discard();
        } else {
            entity.setItem(result);
        }
        return changed;
    }

    public static ItemStack addItem(final Container from, final Container container, ItemStack itemStack, final Direction direction) {
        if (container instanceof WorldlyContainer) {
            WorldlyContainer worldly = (WorldlyContainer) container;
            if (direction != null) {
                int[] slots = worldly.getSlotsForFace(direction);
                for (int i = 0; i < slots.length && !itemStack.isEmpty(); i++) {
                    itemStack = tryMoveInItem(from, container, itemStack, slots[i], direction);
                }
                return itemStack;
            }
        }
        int size = container.getContainerSize();
        for (int i2 = 0; i2 < size && !itemStack.isEmpty(); i2++) {
            itemStack = tryMoveInItem(from, container, itemStack, i2, direction);
        }
        return itemStack;
    }

    private static boolean canPlaceItemInContainer(final Container container, final ItemStack itemStack, final int slot, final Direction direction) {
        if (!container.canPlaceItem(slot, itemStack)) {
            return false;
        }
        if (container instanceof WorldlyContainer) {
            WorldlyContainer worldly = (WorldlyContainer) container;
            if (!worldly.canPlaceItemThroughFace(slot, itemStack, direction)) {
                return false;
            }
        }
        return true;
    }

    private static boolean canTakeItemFromContainer(final Container into, final Container from, final ItemStack itemStack, final int slot, final Direction direction) {
        if (!from.canTakeItem(into, slot, itemStack)) {
            return false;
        }
        if (from instanceof WorldlyContainer) {
            WorldlyContainer worldly = (WorldlyContainer) from;
            if (!worldly.canTakeItemThroughFace(slot, itemStack, direction)) {
                return false;
            }
        }
        return true;
    }

    private static ItemStack tryMoveInItem(final Container from, final Container container, ItemStack itemStack, final int slot, final Direction direction) {
        ItemStack current = container.getItem(slot);
        if (canPlaceItemInContainer(container, itemStack, slot, direction)) {
            boolean success = false;
            boolean wasEmpty = container.isEmpty();
            if (current.isEmpty()) {
                container.setItem(slot, itemStack);
                itemStack = ItemStack.EMPTY;
                success = true;
            } else if (canMergeItems(current, itemStack)) {
                int space = itemStack.getMaxStackSize() - current.getCount();
                int count = Math.min(itemStack.getCount(), space);
                itemStack.shrink(count);
                current.grow(count);
                success = count > 0;
            }
            if (success) {
                if (wasEmpty && (container instanceof HopperBlockEntity)) {
                    HopperBlockEntity hopperBlockEntity = (HopperBlockEntity) container;
                    if (!hopperBlockEntity.isOnCustomCooldown()) {
                        int skipTickCount = 0;
                        if (from instanceof HopperBlockEntity) {
                            HopperBlockEntity fromHopper = (HopperBlockEntity) from;
                            if (hopperBlockEntity.tickedGameTime >= fromHopper.tickedGameTime) {
                                skipTickCount = 1;
                            }
                        }
                        hopperBlockEntity.setCooldown(8 - skipTickCount);
                    }
                }
                container.setChanged();
            }
        }
        return itemStack;
    }

    private static Container getAttachedContainer(final Level level, final BlockPos blockPos, final HopperBlockEntity self) {
        return getContainerAt(level, blockPos.relative(self.facing));
    }

    private static Container getSourceContainer(final Level level, final Hopper hopper, final BlockPos pos, final BlockState state) {
        return getContainerAt(level, pos, state, hopper.getLevelX(), hopper.getLevelY() + 1.0d, hopper.getLevelZ());
    }

    public static List<ItemEntity> getItemsAtAndAbove(final Level level, final Hopper hopper) {
        AABB aabb = hopper.getSuckAabb().move(hopper.getLevelX() - 0.5d, hopper.getLevelY() - 0.5d, hopper.getLevelZ() - 0.5d);
        return level.getEntitiesOfClass(ItemEntity.class, aabb, EntitySelector.ENTITY_STILL_ALIVE);
    }

    public static Container getContainerAt(final Level level, final BlockPos pos) {
        return getContainerAt(level, pos, level.getBlockState(pos), pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d);
    }

    private static Container getContainerAt(final Level level, final BlockPos pos, final BlockState state, final double x, final double y, final double z) {
        Container result = getBlockContainer(level, pos, state);
        if (result == null) {
            result = getEntityContainer(level, x, y, z);
        }
        return result;
    }

    private static Container getBlockContainer(final Level level, final BlockPos pos, final BlockState state) {
        Block block = state.getBlock();
        if (block instanceof WorldlyContainerHolder) {
            WorldlyContainerHolder worldlyContainerHolder = (WorldlyContainerHolder) block;
            return worldlyContainerHolder.getContainer(state, level, pos);
        } else if (state.hasBlockEntity()) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof Container) {
                Container container = (Container) entity;
                if ((container instanceof ChestBlockEntity) && (block instanceof ChestBlock)) {
                    ChestBlock chestBlock = (ChestBlock) block;
                    container = ChestBlock.getContainer(chestBlock, state, level, pos, true);
                }
                return container;
            }
            return null;
        } else {
            return null;
        }
    }

    private static Container getEntityContainer(final Level level, final double x, final double y, final double z) {
        List<Entity> entities = level.getEntities((Entity) null, new AABB(x - 0.5d, y - 0.5d, z - 0.5d, x + 0.5d, y + 0.5d, z + 0.5d), EntitySelector.CONTAINER_ENTITY_SELECTOR);
        if (!entities.isEmpty()) {
            return (Container) entities.get(level.getRandom().nextInt(entities.size()));
        }
        return null;
    }

    private static boolean canMergeItems(final ItemStack a, final ItemStack b) {
        return a.getCount() <= a.getMaxStackSize() && ItemStack.isSameItemSameComponents(a, b);
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public double getLevelX() {
        return this.worldPosition.getX() + 0.5d;
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public double getLevelY() {
        return this.worldPosition.getY() + 0.5d;
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public double getLevelZ() {
        return this.worldPosition.getZ() + 0.5d;
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public boolean isGridAligned() {
        return true;
    }

    private void setCooldown(final int time) {
        this.cooldownTime = time;
    }

    private boolean isOnCooldown() {
        return this.cooldownTime > 0;
    }

    private boolean isOnCustomCooldown() {
        return this.cooldownTime > 8;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }

    public static void entityInside(final Level level, final BlockPos pos, final BlockState blockState, final Entity entity, final HopperBlockEntity hopper) {
        if (entity instanceof ItemEntity) {
            ItemEntity itemEntity = (ItemEntity) entity;
            if (!itemEntity.getItem().isEmpty() && entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()).intersects(hopper.getSuckAabb())) {
                tryMoveItems(level, pos, blockState, hopper, () -> {
                    return addItem(hopper, itemEntity);
                });
            }
        }
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
        return new HopperMenu(containerId, inventory, this);
    }
}
