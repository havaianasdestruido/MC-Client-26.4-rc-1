package net.minecraft.world.entity.item;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/item/ItemEntity.class */
public class ItemEntity extends Entity implements TraceableEntity {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(ItemEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final float FLOAT_HEIGHT = 0.1f;
    public static final float EYE_HEIGHT = 0.2125f;
    private static final int LIFETIME = 6000;
    private static final int INFINITE_PICKUP_DELAY = 32767;
    private static final int INFINITE_LIFETIME = -32768;
    public static final int DEFAULT_HEALTH = 5;
    private static final short DEFAULT_AGE = 0;
    private static final short DEFAULT_PICKUP_DELAY = 0;
    private int age;
    private int pickupDelay;
    private int health;
    private EntityReference<Entity> thrower;
    private UUID target;
    public final float bobOffs;

    public ItemEntity(final EntityType<? extends ItemEntity> type, final Level level) {
        super(type, level);
        this.age = 0;
        this.pickupDelay = 0;
        this.health = 5;
        this.bobOffs = this.random.nextFloat() * 3.1415927f * 2.0f;
        setYRot(this.random.nextFloat() * 360.0f);
    }

    public ItemEntity(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
        this(EntityTypes.ITEM, level);
        setPos(x, y, z);
        setItem(itemStack);
        setDeltaMovement((this.random.nextDouble() * 0.2d) - 0.1d, 0.2d, (this.random.nextDouble() * 0.2d) - 0.1d);
    }

    public ItemEntity(final Level level, final double x, final double y, final double z, final ItemStack itemStack, final double deltaX, final double deltaY, final double deltaZ) {
        this(EntityTypes.ITEM, level);
        setPos(x, y, z);
        setItem(itemStack);
        setDeltaMovement(deltaX, deltaY, deltaZ);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean dampensVibrations() {
        return getItem().is((TagKey) ItemTags.DAMPENS_VIBRATIONS);
    }

    @Override // net.minecraft.world.entity.TraceableEntity
    public Entity getOwner() {
        return EntityReference.getEntity(this.thrower, level());
    }

    @Override // net.minecraft.world.entity.Entity
    public void restoreFrom(final Entity oldEntity) {
        super.restoreFrom(oldEntity);
        if (oldEntity instanceof ItemEntity) {
            ItemEntity item = (ItemEntity) oldEntity;
            this.thrower = item.thrower;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_ITEM, ItemStack.EMPTY);
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.04d;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        if (getItem().isEmpty()) {
            discard();
            return;
        }
        super.tick();
        if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
            this.pickupDelay--;
        }
        this.xo = getX();
        this.yo = getY();
        this.zo = getZ();
        Vec3 oldMovement = getDeltaMovement();
        if (isInWater() && getFluidHeight(FluidTags.WATER) > 0.10000000149011612d) {
            setUnderwaterMovement();
        } else if (isInLava() && getFluidHeight(FluidTags.LAVA) > 0.10000000149011612d) {
            setUnderLavaMovement();
        } else {
            applyGravity();
        }
        if (level().isClientSide()) {
            this.noPhysics = false;
        } else {
            this.noPhysics = !level().noCollision(this, getBoundingBox().deflate(1.0E-7d));
            if (this.noPhysics) {
                moveTowardsClosestSpace(getX(), (getBoundingBox().minY + getBoundingBox().maxY) / 2.0d, getZ());
            }
        }
        if (!onGround() || getDeltaMovement().horizontalDistanceSqr() > 9.999999747378752E-6d || (this.tickCount + getId()) % 4 == 0) {
            move(MoverType.SELF, getDeltaMovement());
            applyEffectsFromBlocks();
            float airDrag = getAirDrag();
            float groundFriction = airDrag;
            if (onGround()) {
                groundFriction *= level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction();
            }
            setDeltaMovement(getDeltaMovement().multiply(groundFriction, airDrag, groundFriction));
            if (onGround()) {
                Vec3 movement = getDeltaMovement();
                if (movement.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    setDeltaMovement(movement.multiply(1.0d, -0.5d, 1.0d));
                }
            }
        } else {
            applyEffectsFromBlocksForLastMovements();
        }
        boolean moved = (Mth.floor(this.xo) == Mth.floor(getX()) && Mth.floor(this.yo) == Mth.floor(getY()) && Mth.floor(this.zo) == Mth.floor(getZ())) ? false : true;
        int rate = moved ? 2 : 40;
        if (this.tickCount % rate == 0 && !level().isClientSide() && isMergable()) {
            mergeWithNeighbours();
        }
        if (this.age != INFINITE_LIFETIME) {
            this.age++;
        }
        this.needsSync |= updateFluidInteraction();
        if (!level().isClientSide()) {
            double value = getDeltaMovement().subtract(oldMovement).lengthSqr();
            if (value > 0.01d) {
                this.needsSync = true;
            }
        }
        if (!level().isClientSide() && this.age >= LIFETIME) {
            discard();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return getOnPos(0.999999f);
    }

    private void setUnderwaterMovement() {
        setFluidMovement(0.9900000095367432d);
    }

    private void setUnderLavaMovement() {
        setFluidMovement(0.949999988079071d);
    }

    private void setFluidMovement(final double multiplier) {
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x * multiplier, movement.y + (movement.y < 0.05999999865889549d ? 5.0E-4f : 0.0f), movement.z * multiplier);
    }

    private void mergeWithNeighbours() {
        if (!isMergable()) {
            return;
        }
        List<ItemEntity> items = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d), other -> {
            return other != this && other.isMergable();
        });
        for (ItemEntity entity : items) {
            if (entity.isMergable()) {
                tryToMerge(entity);
                if (isRemoved()) {
                    return;
                }
            }
        }
    }

    private boolean isMergable() {
        ItemStack item = getItem();
        return isAlive() && this.pickupDelay != 32767 && this.age != INFINITE_LIFETIME && this.age < LIFETIME && item.getCount() < item.getMaxStackSize();
    }

    private void tryToMerge(final ItemEntity other) {
        ItemStack thisItemStack = getItem();
        ItemStack otherItemStack = other.getItem();
        if (!Objects.equals(this.target, other.target) || !areMergable(thisItemStack, otherItemStack)) {
            return;
        }
        if (otherItemStack.getCount() < thisItemStack.getCount()) {
            merge(this, thisItemStack, other, otherItemStack);
        } else {
            merge(other, otherItemStack, this, thisItemStack);
        }
    }

    public static boolean areMergable(final ItemStack thisItemStack, final ItemStack otherItemStack) {
        if (otherItemStack.getCount() + thisItemStack.getCount() > otherItemStack.getMaxStackSize()) {
            return false;
        }
        return ItemStack.isSameItemSameComponents(thisItemStack, otherItemStack);
    }

    public static ItemStack merge(final ItemStack toStack, final ItemStack fromStack, final int maxCount) {
        int delta = Math.min(Math.min(toStack.getMaxStackSize(), maxCount) - toStack.getCount(), fromStack.getCount());
        ItemStack newToStack = toStack.copyWithCount(toStack.getCount() + delta);
        fromStack.shrink(delta);
        return newToStack;
    }

    private static void merge(final ItemEntity toItem, final ItemStack toStack, final ItemStack fromStack) {
        ItemStack newToStack = merge(toStack, fromStack, 64);
        toItem.setItem(newToStack);
    }

    private static void merge(final ItemEntity toItem, final ItemStack toStack, final ItemEntity fromItem, final ItemStack fromStack) {
        merge(toItem, toStack, fromStack);
        toItem.pickupDelay = Math.max(toItem.pickupDelay, fromItem.pickupDelay);
        toItem.age = Math.min(toItem.age, fromItem.age);
        if (fromStack.isEmpty()) {
            fromItem.discard();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean fireImmune() {
        return !getItem().canBeHurtBy(damageSources().inFire()) || super.fireImmune();
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean shouldPlayLavaHurtSound() {
        return this.health <= 0 || this.tickCount % 10 == 0;
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtClient(final DamageSource source) {
        if (isInvulnerableToBase(source)) {
            return false;
        }
        return getItem().canBeHurtBy(source);
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableToBase(source)) {
            return false;
        }
        if ((!((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && (source.getEntity() instanceof Mob)) || !getItem().canBeHurtBy(source)) {
            return false;
        }
        markHurt();
        this.health = (int) (this.health - damage);
        gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
        if (this.health <= 0) {
            getItem().onDestroyed(this);
            discard();
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean ignoreExplosion(final Explosion explosion) {
        if (explosion.shouldAffectBlocklikeEntities()) {
            return super.ignoreExplosion(explosion);
        }
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putShort(LivingEntity.TAG_HEALTH, (short) this.health);
        output.putShort("Age", (short) this.age);
        output.putShort("PickupDelay", (short) this.pickupDelay);
        EntityReference.store(this.thrower, output, "Thrower");
        output.storeNullable("Owner", UUIDUtil.CODEC, this.target);
        if (!getItem().isEmpty()) {
            output.store("Item", ItemStack.CODEC, getItem());
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        this.health = input.getShortOr(LivingEntity.TAG_HEALTH, (short) 5);
        this.age = input.getShortOr("Age", (short) 0);
        this.pickupDelay = input.getShortOr("PickupDelay", (short) 0);
        this.target = (UUID) input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.thrower = EntityReference.read(input, "Thrower");
        setItem((ItemStack) input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        if (getItem().isEmpty()) {
            discard();
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        if (level().isClientSide()) {
            return;
        }
        ItemStack itemStack = getItem();
        Item item = itemStack.getItem();
        int orgCount = itemStack.getCount();
        if (this.pickupDelay == 0) {
            if ((this.target == null || this.target.equals(player.getUUID())) && player.getInventory().add(itemStack)) {
                player.take(this, orgCount);
                if (itemStack.isEmpty()) {
                    discard();
                    itemStack.setCount(orgCount);
                }
                player.awardStat(Stats.ITEM_PICKED_UP.get(item), orgCount);
                player.onItemPickup(this);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.Nameable
    public Component getName() {
        Component name = getCustomName();
        if (name != null) {
            return name;
        }
        return getItem().getItemName();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAttackable() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public Entity teleport(final TeleportTransition transition) {
        Entity entity = super.teleport(transition);
        if (!level().isClientSide() && (entity instanceof ItemEntity)) {
            ItemEntity item = (ItemEntity) entity;
            item.mergeWithNeighbours();
        }
        return entity;
    }

    public ItemStack getItem() {
        return (ItemStack) getEntityData().get(DATA_ITEM);
    }

    public void setItem(final ItemStack itemStack) {
        getEntityData().set(DATA_ITEM, itemStack);
    }

    public void setTarget(final UUID target) {
        this.target = target;
    }

    public void setThrower(final Entity thrower) {
        this.thrower = EntityReference.of(thrower);
    }

    public int getAge() {
        return this.age;
    }

    public void setDefaultPickUpDelay() {
        this.pickupDelay = 10;
    }

    public void setNoPickUpDelay() {
        this.pickupDelay = 0;
    }

    public void setNeverPickUp() {
        this.pickupDelay = 32767;
    }

    public void setPickUpDelay(final int ticks) {
        this.pickupDelay = ticks;
    }

    public boolean hasPickUpDelay() {
        return this.pickupDelay > 0;
    }

    public void setUnlimitedLifetime() {
        this.age = INFINITE_LIFETIME;
    }

    public void setExtendedLifetime() {
        this.age = -6000;
    }

    public void makeFakeItem() {
        setNeverPickUp();
        this.age = 5999;
    }

    public static float getSpin(final float ageInTicks, final float bobOffset) {
        return (ageInTicks / 20.0f) + bobOffset;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.AMBIENT;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.ItemOwner
    public float getVisualRotationYInDegrees() {
        return 180.0f - ((getSpin(getAge() + 0.5f, this.bobOffs) / 6.2831855f) * 360.0f);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        if (slot == 0) {
            return SlotAccess.of(this::getItem, this::setItem);
        }
        return super.getSlot(slot);
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }
}
