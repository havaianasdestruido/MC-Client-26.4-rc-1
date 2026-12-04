package net.minecraft.world.entity;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.ShootProjectileDispenseBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/OminousItemSpawner.class */
public class OminousItemSpawner extends Entity {
    private static final int SPAWN_ITEM_DELAY_MIN = 60;
    private static final int SPAWN_ITEM_DELAY_MAX = 120;
    private static final String TAG_SPAWN_ITEM_AFTER_TICKS = "spawn_item_after_ticks";
    private static final String TAG_ITEM = "item";
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(OminousItemSpawner.class, EntityDataSerializers.ITEM_STACK);
    public static final int TICKS_BEFORE_ABOUT_TO_SPAWN_SOUND = 36;
    private long spawnItemAfterTicks;

    public OminousItemSpawner(final EntityType<? extends OminousItemSpawner> type, final Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static OminousItemSpawner create(final Level level, final ItemStack item) {
        OminousItemSpawner itemSpawner = new OminousItemSpawner(EntityTypes.OMINOUS_ITEM_SPAWNER, level);
        itemSpawner.spawnItemAfterTicks = level.getRandom().nextIntBetweenInclusive(60, 120);
        itemSpawner.setItem(item);
        return itemSpawner;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            tickServer(serverLevel);
            return;
        }
        tickClient();
    }

    private void tickServer(final ServerLevel level) {
        if (this.tickCount == this.spawnItemAfterTicks - 36) {
            level.playSound((Entity) null, blockPosition(), SoundEvents.TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM, SoundSource.NEUTRAL);
        }
        if (this.tickCount >= this.spawnItemAfterTicks) {
            spawnItem();
            kill(level);
        }
    }

    private void tickClient() {
        if (level().getGameTime() % 5 == 0) {
            addParticles();
        }
    }

    private void spawnItem() {
        Entity spawnedEntity;
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel) level;
        ItemStack item = getItem();
        if (item.isEmpty()) {
            return;
        }
        Item item2 = item.getItem();
        if (item2 instanceof ProjectileItem) {
            ProjectileItem projectileItem = (ProjectileItem) item2;
            spawnedEntity = spawnProjectile(level2, projectileItem, item);
        } else {
            spawnedEntity = new ItemEntity(level2, getX(), getY(), getZ(), item);
            level2.addFreshEntity(spawnedEntity);
        }
        level2.levelEvent(LevelEvent.PARTICLES_TRIAL_SPAWNER_SPAWN_ITEM, blockPosition(), 1);
        level2.gameEvent(spawnedEntity, GameEvent.ENTITY_PLACE, position());
        setItem(ItemStack.EMPTY);
    }

    private Entity spawnProjectile(final ServerLevel level, final ProjectileItem projectileItem, final ItemStack item) {
        Holder<List<DispenseBehavior>> holder = (Holder) item.get(DataComponents.DISPENSE_BEHAVIOR);
        List<DispenseBehavior> dispenseBehaviors = holder != null ? holder.value() : List.of();
        Stream<DispenseBehavior> stream = dispenseBehaviors.stream();
        Objects.requireNonNull(ShootProjectileDispenseBehavior.class);
        Stream<DispenseBehavior> filter = stream.filter((v1) -> {
            return r1.isInstance(v1);
        });
        Objects.requireNonNull(ShootProjectileDispenseBehavior.class);
        ShootProjectileDispenseBehavior dispenseConfig = (ShootProjectileDispenseBehavior) filter.map((v1) -> {
            return r1.cast(v1);
        }).findFirst().orElse(ShootProjectileDispenseBehavior.DEFAULT);
        Vec3 pos = position();
        dispenseConfig.sound().ifPresent(sound -> {
            level.playSound((Entity) null, pos.x(), pos.y(), pos.z(), sound.sound(), getSoundSource(), sound.volume().sample(this.random), sound.pitch().sample(this.random));
        });
        Direction direction = Direction.DOWN;
        Projectile projectile = Projectile.spawnProjectileUsingShoot(projectileItem.asProjectile(level, position(), item, direction), level, item, direction.getStepX(), direction.getStepY(), direction.getStepZ(), dispenseConfig.power(), dispenseConfig.uncertainty());
        projectile.setOwner(this);
        return projectile;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_ITEM, ItemStack.EMPTY);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        setItem((ItemStack) input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        this.spawnItemAfterTicks = input.getLongOr(TAG_SPAWN_ITEM_AFTER_TICKS, 0L);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        if (!getItem().isEmpty()) {
            output.store("item", ItemStack.CODEC, getItem());
        }
        output.putLong(TAG_SPAWN_ITEM_AFTER_TICKS, this.spawnItemAfterTicks);
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canAddPassenger(final Entity passenger) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean couldAcceptPassenger() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addPassenger(final Entity passenger) {
        throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
    }

    @Override // net.minecraft.world.entity.Entity
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    public void addParticles() {
        Vec3 flyTowards = position();
        int particleCount = this.random.nextIntBetweenInclusive(1, 3);
        for (int i = 0; i < particleCount; i++) {
            Vec3 flyFrom = new Vec3(getX() + (0.4d * (this.random.nextGaussian() - this.random.nextGaussian())), getY() + (0.4d * (this.random.nextGaussian() - this.random.nextGaussian())), getZ() + (0.4d * (this.random.nextGaussian() - this.random.nextGaussian())));
            Vec3 randomDirection = flyTowards.vectorTo(flyFrom);
            level().addParticle(ParticleTypes.OMINOUS_SPAWNING, flyTowards.x(), flyTowards.y(), flyTowards.z(), randomDirection.x(), randomDirection.y(), randomDirection.z());
        }
    }

    public ItemStack getItem() {
        return (ItemStack) getEntityData().get(DATA_ITEM);
    }

    private void setItem(final ItemStack itemStack) {
        getEntityData().set(DATA_ITEM, itemStack);
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }
}
