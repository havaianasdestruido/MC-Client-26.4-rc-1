package net.minecraft.world.level.block.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ShulkerBoxBlockEntity.class */
public class ShulkerBoxBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
    public static final int COLUMNS = 9;
    public static final int ROWS = 3;
    public static final int CONTAINER_SIZE = 27;
    public static final int EVENT_SET_OPEN_COUNT = 1;
    public static final int OPENING_TICK_LENGTH = 10;
    public static final float MAX_LID_HEIGHT = 0.5f;
    public static final float MAX_LID_ROTATION = 270.0f;
    private static final int[] SLOTS = IntStream.range(0, 27).toArray();
    private static final Component DEFAULT_NAME = Component.translatable("container.shulkerBox");
    private NonNullList<ItemStack> itemStacks;
    private int openCount;
    private AnimationStatus animationStatus;
    private float progress;
    private float progressOld;
    private final DyeColor color;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ShulkerBoxBlockEntity$AnimationStatus.class */
    public enum AnimationStatus {
        CLOSED,
        OPENING,
        OPENED,
        CLOSING
    }

    public ShulkerBoxBlockEntity(final DyeColor color, final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.SHULKER_BOX, worldPosition, blockState);
        this.itemStacks = NonNullList.withSize(27, ItemStack.EMPTY);
        this.animationStatus = AnimationStatus.CLOSED;
        this.color = color;
    }

    public ShulkerBoxBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.SHULKER_BOX, worldPosition, blockState);
        DyeColor dyeColor;
        this.itemStacks = NonNullList.withSize(27, ItemStack.EMPTY);
        this.animationStatus = AnimationStatus.CLOSED;
        Block block = blockState.getBlock();
        if (block instanceof ShulkerBoxBlock) {
            ShulkerBoxBlock shulkerBoxBlock = (ShulkerBoxBlock) block;
            dyeColor = shulkerBoxBlock.getColor();
        } else {
            dyeColor = null;
        }
        this.color = dyeColor;
    }

    public static void tick(final Level level, final BlockPos pos, final BlockState state, final ShulkerBoxBlockEntity entity) {
        entity.updateAnimation(level, pos, state);
    }

    private void updateAnimation(final Level level, final BlockPos pos, final BlockState blockState) {
        this.progressOld = this.progress;
        switch (this.animationStatus.ordinal()) {
            case 0:
                this.progress = 0.0f;
                return;
            case 1:
                this.progress += 0.1f;
                if (this.progressOld == 0.0f) {
                    doNeighborUpdates(level, pos, blockState);
                }
                if (this.progress >= 1.0f) {
                    this.animationStatus = AnimationStatus.OPENED;
                    this.progress = 1.0f;
                    doNeighborUpdates(level, pos, blockState);
                }
                moveCollidedEntities(level, pos, blockState);
                return;
            case 2:
                this.progress = 1.0f;
                return;
            case 3:
                this.progress -= 0.1f;
                if (this.progressOld == 1.0f) {
                    doNeighborUpdates(level, pos, blockState);
                }
                if (this.progress <= 0.0f) {
                    this.animationStatus = AnimationStatus.CLOSED;
                    this.progress = 0.0f;
                    doNeighborUpdates(level, pos, blockState);
                    return;
                }
                return;
            default:
                return;
        }
    }

    public AnimationStatus getAnimationStatus() {
        return this.animationStatus;
    }

    public AABB getBoundingBox(final BlockState state) {
        Vec3 bottomCenter = new Vec3(0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
        return Shulker.getProgressAabb(1.0f, (Direction) state.getValue(ShulkerBoxBlock.FACING), 0.5f * getProgress(1.0f), bottomCenter);
    }

    private void moveCollidedEntities(final Level level, final BlockPos pos, final BlockState state) {
        if (!(state.getBlock() instanceof ShulkerBoxBlock)) {
            return;
        }
        Direction direction = (Direction) state.getValue(ShulkerBoxBlock.FACING);
        AABB aabb = Shulker.getProgressDeltaAabb(1.0f, direction, this.progressOld, this.progress, Vec3.atBottomCenterOf(pos));
        List<Entity> entities = level.getEntities(null, aabb);
        if (entities.isEmpty()) {
            return;
        }
        for (Entity entity : entities) {
            if (entity.getPistonPushReaction() != PushReaction.IGNORE_ENTITY) {
                entity.move(MoverType.SHULKER_BOX, new Vec3((aabb.getXsize() + 0.01d) * direction.getStepX(), (aabb.getYsize() + 0.01d) * direction.getStepY(), (aabb.getZsize() + 0.01d) * direction.getStepZ()));
            }
        }
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.itemStacks.size();
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public boolean triggerEvent(final int b0, final int b1) {
        if (b0 == 1) {
            this.openCount = b1;
            if (b1 == 0) {
                this.animationStatus = AnimationStatus.CLOSING;
            }
            if (b1 == 1) {
                this.animationStatus = AnimationStatus.OPENING;
                return true;
            }
            return true;
        }
        return super.triggerEvent(b0, b1);
    }

    private static void doNeighborUpdates(final Level level, final BlockPos pos, final BlockState blockState) {
        blockState.updateNeighbourShapes(level, pos, 3);
        level.updateNeighborsAt(pos, blockState.getBlock());
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
    }

    @Override // net.minecraft.world.Container
    public void startOpen(final ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            if (this.openCount < 0) {
                this.openCount = 0;
            }
            this.openCount++;
            this.level.blockEvent(this.worldPosition, getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount == 1) {
                this.level.gameEvent(containerUser.getLivingEntity(), GameEvent.CONTAINER_OPEN, this.worldPosition);
                this.level.playSound((Entity) null, this.worldPosition, SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS, 0.5f, (this.level.getRandom().nextFloat() * 0.1f) + 0.9f);
            }
        }
    }

    @Override // net.minecraft.world.Container
    public void stopOpen(final ContainerUser containerUser) {
        if (!this.remove && !containerUser.getLivingEntity().isSpectator()) {
            this.openCount--;
            this.level.blockEvent(this.worldPosition, getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount <= 0) {
                this.level.gameEvent(containerUser.getLivingEntity(), GameEvent.CONTAINER_CLOSE, this.worldPosition);
                this.level.playSound((Entity) null, this.worldPosition, SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS, 0.5f, (this.level.getRandom().nextFloat() * 0.1f) + 0.9f);
            }
        }
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected Component getDefaultName() {
        return DEFAULT_NAME;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        loadFromTag(input);
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity, net.minecraft.world.level.block.entity.BlockEntity
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.itemStacks, false);
        }
    }

    public void loadFromTag(final ValueInput input) {
        this.itemStacks = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.itemStacks);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected NonNullList<ItemStack> getItems() {
        return this.itemStacks;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected void setItems(final NonNullList<ItemStack> items) {
        this.itemStacks = items;
    }

    @Override // net.minecraft.world.WorldlyContainer
    public int[] getSlotsForFace(final Direction direction) {
        return SLOTS;
    }

    @Override // net.minecraft.world.WorldlyContainer
    public boolean canPlaceItemThroughFace(final int slot, final ItemStack itemStack, final Direction direction) {
        return !(Block.byItem(itemStack.getItem()) instanceof ShulkerBoxBlock);
    }

    @Override // net.minecraft.world.WorldlyContainer
    public boolean canTakeItemThroughFace(final int slot, final ItemStack itemStack, final Direction direction) {
        return true;
    }

    public float getProgress(final float a) {
        return Mth.lerp(a, this.progressOld, this.progress);
    }

    public DyeColor getColor() {
        return this.color;
    }

    @Override // net.minecraft.world.level.block.entity.BaseContainerBlockEntity
    protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
        return new ShulkerBoxMenu(containerId, inventory, this);
    }

    public boolean isClosed() {
        return this.animationStatus == AnimationStatus.CLOSED;
    }
}
