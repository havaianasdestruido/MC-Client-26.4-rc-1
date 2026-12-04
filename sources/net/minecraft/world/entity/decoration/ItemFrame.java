package net.minecraft.world.entity.decoration;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/ItemFrame.class */
public class ItemFrame extends HangingEntity {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(ItemFrame.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> DATA_ROTATION = SynchedEntityData.defineId(ItemFrame.class, EntityDataSerializers.INT);
    public static final int NUM_ROTATIONS = 8;
    private static final float DEPTH = 0.0625f;
    private static final float WIDTH = 0.75f;
    private static final float HEIGHT = 0.75f;
    private static final byte DEFAULT_ROTATION = 0;
    private static final float DEFAULT_DROP_CHANCE = 1.0f;
    private static final boolean DEFAULT_INVISIBLE = false;
    private static final boolean DEFAULT_FIXED = false;
    private float dropChance;
    private boolean fixed;

    public ItemFrame(final EntityType<? extends ItemFrame> type, final Level level) {
        super(type, level);
        this.dropChance = 1.0f;
        this.fixed = false;
        setInvisible(false);
    }

    public ItemFrame(final Level level, final BlockPos pos, final Direction direction) {
        this(EntityTypes.ITEM_FRAME, level, pos, direction);
    }

    public ItemFrame(final EntityType<? extends ItemFrame> type, final Level level, final BlockPos pos, final Direction direction) {
        super(type, level, pos);
        this.dropChance = 1.0f;
        this.fixed = false;
        setDirection(direction);
        setInvisible(false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.HangingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ITEM, ItemStack.EMPTY);
        entityData.define(DATA_ROTATION, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.HangingEntity
    public void setDirection(final Direction direction) {
        Objects.requireNonNull(direction);
        super.setDirectionRaw(direction);
        if (direction.getAxis().isHorizontal()) {
            setXRot(0.0f);
            setYRot(direction.get2DDataValue() * 90);
        } else {
            setXRot((-90) * direction.getAxisDirection().getStep());
            setYRot(0.0f);
        }
        this.xRotO = getXRot();
        this.yRotO = getYRot();
        recalculateBoundingBox();
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity
    protected AABB calculateBoundingBox(final BlockPos blockPos, final Direction direction) {
        return createBoundingBox(blockPos, direction, hasFramedMap());
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity
    protected AABB getPopBox() {
        return createBoundingBox(this.pos, getDirection(), false);
    }

    private AABB createBoundingBox(final BlockPos blockPos, final Direction direction, final boolean hasFramedMap) {
        Vec3 position = Vec3.atCenterOf(blockPos).relative(direction, -0.46875d);
        float width = hasFramedMap ? 1.0f : 0.75f;
        float height = hasFramedMap ? 1.0f : 0.75f;
        Direction.Axis axis = direction.getAxis();
        double xSize = axis == Direction.Axis.X ? 0.0625d : width;
        double ySize = axis == Direction.Axis.Y ? 0.0625d : height;
        double zSize = axis == Direction.Axis.Z ? 0.0625d : width;
        return AABB.ofSize(position, xSize, ySize, zSize);
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity, net.minecraft.world.entity.decoration.BlockAttachedEntity
    public boolean survives() {
        if (this.fixed) {
            return true;
        }
        if (collidesWithBlocks(getPopBox())) {
            return false;
        }
        BlockState state = level().getBlockState(this.pos.relative(getDirection().getOpposite()));
        if (!state.isSolid() && (!getDirection().getAxis().isHorizontal() || !DiodeBlock.isDiode(state))) {
            return false;
        }
        return canCoexist(true);
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void move(final MoverType moverType, final Vec3 delta) {
        if (!this.fixed) {
            super.move(moverType, delta);
        }
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void push(final double xa, final double ya, final double za) {
        if (!this.fixed) {
            super.push(xa, ya, za);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void kill(final ServerLevel level) {
        removeFramedMap(getItem());
        super.kill(level);
    }

    private boolean shouldDamageDropItem(final DamageSource source) {
        return (source.is(DamageTypeTags.IS_EXPLOSION) || getItem().isEmpty()) ? false : true;
    }

    private static boolean canHurtWhenFixed(final DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer();
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public boolean hurtClient(final DamageSource source) {
        return (!this.fixed || canHurtWhenFixed(source)) && !isInvulnerableToBase(source);
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (this.fixed) {
            return canHurtWhenFixed(source) && super.hurtServer(level, source, damage);
        } else if (isInvulnerableToBase(source)) {
            return false;
        } else {
            if (shouldDamageDropItem(source)) {
                dropItem(level, source.getEntity(), false);
                gameEvent(GameEvent.BLOCK_CHANGE, source.getEntity());
                playSound(getRemoveItemSound());
                return true;
            }
            return super.hurtServer(level, source, damage);
        }
    }

    public SoundEvent getRemoveItemSound() {
        return SoundEvents.ITEM_FRAME_REMOVE_ITEM;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = 16.0d * 64.0d * getViewScale();
        return distance < size * size;
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public void dropItem(final ServerLevel level, final Entity causedBy) {
        playSound(getBreakSound());
        dropItem(level, causedBy, true);
        gameEvent(GameEvent.BLOCK_CHANGE, causedBy);
    }

    public SoundEvent getBreakSound() {
        return SoundEvents.ITEM_FRAME_BREAK;
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity
    public void playPlacementSound() {
        playSound(getPlaceSound());
    }

    public SoundEvent getPlaceSound() {
        return SoundEvents.ITEM_FRAME_PLACE;
    }

    private void dropItem(final ServerLevel level, final Entity causedBy, final boolean withFrame) {
        if (this.fixed) {
            return;
        }
        ItemStack itemStack = getItem();
        setItem(ItemStack.EMPTY);
        if (!((Boolean) level.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
            if (causedBy == null) {
                removeFramedMap(itemStack);
                return;
            }
            return;
        }
        if (causedBy instanceof Player) {
            Player player = (Player) causedBy;
            if (player.hasInfiniteMaterials()) {
                removeFramedMap(itemStack);
                return;
            }
        }
        float yItemOffset = getDirection() == Direction.DOWN ? -0.25f : 0.0f;
        if (withFrame) {
            spawnAtLocation(level, getFrameItemStackWithData(), yItemOffset);
        }
        if (!itemStack.isEmpty()) {
            ItemStack itemStack2 = itemStack.copy();
            removeFramedMap(itemStack2);
            if (this.random.nextFloat() < this.dropChance) {
                spawnAtLocation(level, itemStack2, yItemOffset);
            }
        }
    }

    private void removeFramedMap(final ItemStack itemStack) {
        MapItemSavedData mapItemSavedData;
        MapId mapId = getFramedMapId(itemStack);
        if (mapId != null && (mapItemSavedData = MapItem.getSavedData(mapId, level())) != null) {
            mapItemSavedData.removedFromFrame(this.pos, getId());
        }
    }

    public ItemStack getItem() {
        return (ItemStack) getEntityData().get(DATA_ITEM);
    }

    public MapId getFramedMapId(final ItemStack itemStack) {
        return (MapId) itemStack.get(DataComponents.MAP_ID);
    }

    public boolean hasFramedMap() {
        return getItem().has(DataComponents.MAP_ID);
    }

    public void setItem(final ItemStack itemStack) {
        setItem(itemStack, true);
    }

    public void setItem(ItemStack itemStack, final boolean updateNeighbours) {
        if (!itemStack.isEmpty()) {
            itemStack = itemStack.copyWithCount(1);
        }
        onItemChanged(itemStack);
        getEntityData().set(DATA_ITEM, itemStack);
        if (!itemStack.isEmpty()) {
            playSound(getAddItemSound());
        }
        if (updateNeighbours && this.pos != null) {
            level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
        }
    }

    public SoundEvent getAddItemSound() {
        return SoundEvents.ITEM_FRAME_ADD_ITEM;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        if (slot == 0) {
            return SlotAccess.of(this::getItem, this::setItem);
        }
        return super.getSlot(slot);
    }

    @Override // net.minecraft.world.entity.decoration.HangingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (accessor.equals(DATA_ITEM)) {
            onItemChanged(getItem());
        }
    }

    private void onItemChanged(final ItemStack item) {
        recalculateBoundingBox();
    }

    public int getRotation() {
        return ((Integer) getEntityData().get(DATA_ROTATION)).intValue();
    }

    public void setRotation(final int rotation) {
        setRotation(rotation, true);
    }

    private void setRotation(final int rotation, final boolean updateNeighbours) {
        getEntityData().set(DATA_ROTATION, Integer.valueOf(rotation % 8));
        if (updateNeighbours && this.pos != null) {
            level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        ItemStack currentItem = getItem();
        if (!currentItem.isEmpty()) {
            output.store("Item", ItemStack.CODEC, currentItem);
        }
        output.putByte("ItemRotation", (byte) getRotation());
        output.putFloat("ItemDropChance", this.dropChance);
        output.store("Facing", Direction.LEGACY_ID_CODEC, getDirection());
        output.putBoolean("Invisible", isInvisible());
        output.putBoolean("Fixed", this.fixed);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        ItemStack itemStack = (ItemStack) input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        ItemStack currentItem = getItem();
        if (!currentItem.isEmpty() && !ItemStack.matches(itemStack, currentItem)) {
            removeFramedMap(currentItem);
        }
        setItem(itemStack, false);
        setRotation(input.getByteOr("ItemRotation", (byte) 0), false);
        this.dropChance = input.getFloatOr("ItemDropChance", 1.0f);
        setDirection((Direction) input.read("Facing", Direction.LEGACY_ID_CODEC).orElse(Direction.DOWN));
        setInvisible(input.getBooleanOr("Invisible", false));
        this.fixed = input.getBooleanOr("Fixed", false);
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        ItemStack itemStack = player.getItemInHand(hand);
        boolean frameHasItem = !getItem().isEmpty();
        boolean hasHeldItem = !itemStack.isEmpty();
        if (this.fixed) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            return (frameHasItem || hasHeldItem) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        } else if (!frameHasItem) {
            if (hasHeldItem && !isRemoved()) {
                MapItemSavedData data = MapItem.getSavedData(itemStack, level());
                if (data != null && data.isTrackedCountOverLimit(256)) {
                    return InteractionResult.FAIL;
                }
                setItem(itemStack);
                gameEvent(GameEvent.BLOCK_CHANGE, player);
                itemStack.consume(1, player);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        } else {
            playSound(getRotateItemSound());
            setRotation(getRotation() + 1);
            gameEvent(GameEvent.BLOCK_CHANGE, player);
            return InteractionResult.SUCCESS;
        }
    }

    public SoundEvent getRotateItemSound() {
        return SoundEvents.ITEM_FRAME_ROTATE_ITEM;
    }

    public int getAnalogOutput() {
        if (getItem().isEmpty()) {
            return 0;
        }
        return (getRotation() % 8) + 1;
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        ItemStack framedStack = getItem();
        if (framedStack.isEmpty()) {
            return getFrameItemStackWithData();
        }
        return framedStack.copy();
    }

    protected ItemStack getFrameItemStack() {
        return new ItemStack(Items.ITEM_FRAME);
    }

    private ItemStack getFrameItemStackWithData() {
        ItemStack itemStack = getFrameItemStack();
        itemStack.set(DataComponents.CUSTOM_NAME, getCustomName());
        return itemStack;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.ItemOwner
    public float getVisualRotationYInDegrees() {
        Direction frameDirection = getDirection();
        int rotationCorrection = frameDirection.getAxis().isVertical() ? 90 * frameDirection.getAxisDirection().getStep() : 0;
        return Mth.wrapDegrees(180 + (frameDirection.get2DDataValue() * 90) + (getRotation() * 45) + rotationCorrection);
    }
}
