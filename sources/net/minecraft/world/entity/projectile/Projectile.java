package net.minecraft.world.entity.projectile;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/Projectile.class */
public abstract class Projectile extends Entity implements TraceableEntity {
    private static final boolean DEFAULT_LEFT_OWNER = false;
    private static final boolean DEFAULT_HAS_BEEN_SHOT = false;
    private static final String TAG_OWNER = "Owner";
    private static final String TAG_LEFT_OWNER = "LeftOwner";
    private static final String TAG_HAS_BEEN_SHOT = "HasBeenShot";
    private static final String TAG_CAN_BREAK = "can_break";
    private static final double TRAJECTORY_RISE_COEFFICIENT = 4.0d;
    protected EntityReference<Entity> owner;
    private AdventureModePredicate canBreak;
    private boolean leftOwner;
    private boolean leftOwnerChecked;
    private boolean hasBeenShot;
    private Entity lastDeflectedBy;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/projectile/Projectile$ProjectileFactory.class */
    public interface ProjectileFactory<T extends Projectile> {
        T create(final ServerLevel level, LivingEntity entity, ItemStack itemStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Projectile(final EntityType<? extends Projectile> type, final Level level) {
        super(type, level);
        this.leftOwner = false;
        this.hasBeenShot = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.CAN_BREAK);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.CAN_BREAK) {
            this.canBreak = (AdventureModePredicate) castComponentValue(DataComponents.CAN_BREAK, value);
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setOwner(final EntityReference<Entity> owner) {
        this.owner = owner;
    }

    public void setOwner(final Entity owner) {
        setOwner(EntityReference.of(owner));
    }

    @Override // net.minecraft.world.entity.TraceableEntity
    public Entity getOwner() {
        return EntityReference.getEntity(this.owner, level());
    }

    public Entity getEffectSource() {
        return (Entity) MoreObjects.firstNonNull(getOwner(), this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        EntityReference.store(this.owner, output, TAG_OWNER);
        if (this.leftOwner) {
            output.putBoolean(TAG_LEFT_OWNER, true);
        }
        output.putBoolean(TAG_HAS_BEEN_SHOT, this.hasBeenShot);
        if (this.canBreak != null) {
            output.store(TAG_CAN_BREAK, AdventureModePredicate.CODEC, this.canBreak);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean ownedBy(final Entity entity) {
        return this.owner != null && this.owner.matches(entity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        setOwner(EntityReference.read(input, TAG_OWNER));
        this.leftOwner = input.getBooleanOr(TAG_LEFT_OWNER, false);
        this.hasBeenShot = input.getBooleanOr(TAG_HAS_BEEN_SHOT, false);
        this.canBreak = (AdventureModePredicate) input.read(TAG_CAN_BREAK, AdventureModePredicate.CODEC).orElse(null);
    }

    @Override // net.minecraft.world.entity.Entity
    public void restoreFrom(final Entity oldEntity) {
        super.restoreFrom(oldEntity);
        if (oldEntity instanceof Projectile) {
            Projectile projectile = (Projectile) oldEntity;
            this.owner = projectile.owner;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        if (!this.hasBeenShot) {
            gameEvent(GameEvent.PROJECTILE_SHOOT, getOwner());
            this.hasBeenShot = true;
        }
        checkLeftOwner();
        super.tick();
        this.leftOwnerChecked = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void checkLeftOwner() {
        if (!this.leftOwner && !this.leftOwnerChecked) {
            this.leftOwner = isOutsideOwnerCollisionRange();
            this.leftOwnerChecked = true;
        }
    }

    private boolean isOutsideOwnerCollisionRange() {
        Entity owner = getOwner();
        if (owner != null) {
            AABB aabb = getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0d);
            return owner.getRootVehicle().getSelfAndPassengers().noneMatch(entity -> {
                return aabb.intersects(entity.getBoundingBox());
            });
        }
        return true;
    }

    public Vec3 getMovementToShoot(final double xd, final double yd, final double zd, final float pow, final float uncertainty) {
        return new Vec3(xd, yd, zd).normalize().add(this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.0172275d * uncertainty), this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.0172275d * uncertainty), this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.0172275d * uncertainty)).scale(pow);
    }

    public void shoot(final double xd, final double yd, final double zd, final float pow, final float uncertainty) {
        Vec3 movement = getMovementToShoot(xd, yd, zd, pow, uncertainty);
        setDeltaMovement(movement);
        this.needsSync = true;
        double sd = movement.horizontalDistance();
        setYRot((float) (Mth.atan2(movement.x, movement.z) * 57.2957763671875d));
        setXRot((float) (Mth.atan2(movement.y, sd) * 57.2957763671875d));
        this.yRotO = getYRot();
        this.xRotO = getXRot();
    }

    public void shootFromRotation(final Entity source, final float xRot, final float yRot, final float yOffset, final float pow, final float uncertainty) {
        float xd = (-Mth.sin(yRot * 0.017453292f)) * Mth.cos(xRot * 0.017453292f);
        float yd = -Mth.sin((xRot + yOffset) * 0.017453292f);
        float zd = Mth.cos(yRot * 0.017453292f) * Mth.cos(xRot * 0.017453292f);
        shoot(xd, yd, zd, pow, uncertainty);
        Vec3 sourceMovement = source.getKnownMovement();
        addDeltaMovement(sourceMovement.x, source.onGround() ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : sourceMovement.y, sourceMovement.z);
    }

    @Override // net.minecraft.world.entity.Entity
    public void onAboveBubbleColumn(final boolean dragDown, final BlockPos pos) {
        double yd = dragDown ? -0.03d : 0.1d;
        addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, yd, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        sendBubbleColumnParticles(level(), pos);
    }

    @Override // net.minecraft.world.entity.Entity
    public void onInsideBubbleColumn(final boolean dragDown) {
        double yd = dragDown ? -0.03d : 0.06d;
        addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, yd, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        resetFallDistance();
    }

    public void addBubbleParticles(final Vec3 position) {
        Vec3 movement = getDeltaMovement();
        for (int i = 0; i < 4; i++) {
            level().addParticle(ParticleTypes.BUBBLE, position.x - (movement.x * 0.25d), position.y - (movement.y * 0.25d), position.z - (movement.z * 0.25d), movement.x, movement.y, movement.z);
        }
    }

    public boolean ownerCanBreakBlock(final ServerLevel level, final BlockInWorld blockInWorld) {
        if (this.canBreak != null && this.canBreak.test(blockInWorld)) {
            return true;
        }
        Entity owner = getOwner();
        GameType worldGameMode = level.getServer().getDefaultGameType();
        if (owner == null) {
            return worldGameMode != GameType.ADVENTURE;
        } else if (owner instanceof Player) {
            Player player = (Player) owner;
            return player.gameMode() != GameType.ADVENTURE;
        } else {
            return ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
        }
    }

    public static <T extends Projectile> T spawnProjectileFromRotation(final ProjectileFactory<T> creator, final ServerLevel serverLevel, final ItemStack itemStack, final LivingEntity source, final float yOffset, final float pow, final float uncertainty) {
        return (T) spawnProjectile(creator.create(serverLevel, source, itemStack), serverLevel, itemStack, projectile -> {
            projectile.shootFromRotation(source, source.getXRot(), source.getYRot(), yOffset, pow, uncertainty);
        });
    }

    public static <T extends Projectile> T spawnProjectileUsingShoot(final ProjectileFactory<T> creator, final ServerLevel serverLevel, final ItemStack itemStack, final LivingEntity source, final double targetX, final double targetY, final double targetZ, final float pow, final float uncertainty) {
        return (T) spawnProjectile(creator.create(serverLevel, source, itemStack), serverLevel, itemStack, projectile -> {
            projectile.shoot(targetX, targetY, targetZ, pow, uncertainty);
        });
    }

    public static <T extends Projectile> T spawnProjectileUsingShoot(final T projectile, final ServerLevel serverLevel, final ItemStack itemStack, final double targetX, final double targetY, final double targetZ, final float pow, final float uncertainty) {
        return (T) spawnProjectile(projectile, serverLevel, itemStack, i -> {
            projectile.shoot(targetX, targetY, targetZ, pow, uncertainty);
        });
    }

    public static <T extends Projectile> T spawnProjectile(final T projectile, final ServerLevel serverLevel, final ItemStack itemStack) {
        return (T) spawnProjectile(projectile, serverLevel, itemStack, ignored -> {
        });
    }

    public static <T extends Projectile> T spawnProjectile(final T projectile, final ServerLevel serverLevel, final ItemStack itemStack, final Consumer<T> shootFunction) {
        shootFunction.accept(projectile);
        serverLevel.addFreshEntity(projectile);
        projectile.applyOnProjectileSpawned(serverLevel, itemStack);
        return projectile;
    }

    public void applyOnProjectileSpawned(final ServerLevel serverLevel, final ItemStack pickupItemStack) {
        AbstractArrow arrow;
        ItemStack weapon;
        EnchantmentHelper.onProjectileSpawned(serverLevel, pickupItemStack, this, item -> {
        });
        if ((this instanceof AbstractArrow) && (weapon = (arrow = (AbstractArrow) this).getWeaponItem()) != null && !weapon.isEmpty() && !pickupItemStack.getItem().equals(weapon.getItem())) {
            Objects.requireNonNull(arrow);
            EnchantmentHelper.onProjectileSpawned(serverLevel, weapon, this, this::onItemBreak);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ProjectileDeflection hitTargetOrDeflectSelf(final HitResult hitResult) {
        if (hitResult instanceof EntityHitResult) {
            EntityHitResult entityHitResult = (EntityHitResult) hitResult;
            Entity entity = entityHitResult.getEntity();
            ProjectileDeflection deflection = entity.deflection(this);
            if (deflection != ProjectileDeflection.NONE) {
                if (entity != this.lastDeflectedBy && deflect(deflection, entity, this.owner, false, 1.0d)) {
                    this.lastDeflectedBy = entity;
                }
                return deflection;
            }
        } else if (hitResult instanceof BlockHitResult) {
            BlockHitResult blockHitResult = (BlockHitResult) hitResult;
            if (!blockHitResult.isWorldBorderHit()) {
                BlockState collidedWith = level().getBlockState(blockHitResult.getBlockPos());
                if (collidedWith.isAir()) {
                    return ProjectileDeflection.NONE;
                }
            } else if (shouldBounceOnWorldBorder()) {
                ProjectileDeflection deflection2 = ProjectileDeflection.REVERSE;
                if (deflect(deflection2, (Entity) null, this.owner, false, 0.2d)) {
                    return deflection2;
                }
            }
        }
        onHit(hitResult);
        return ProjectileDeflection.NONE;
    }

    protected boolean shouldBounceOnWorldBorder() {
        return false;
    }

    public boolean deflect(final ProjectileDeflection deflection, final Entity deflectingEntity, final EntityReference<Entity> newOwner, final boolean byAttack, final Vec3 power) {
        if (!level().isClientSide()) {
            deflection.deflect(this, deflectingEntity, this.random, power);
            setOwner(newOwner);
            onDeflection(byAttack);
            return true;
        }
        return true;
    }

    public boolean deflect(final ProjectileDeflection deflection, final Entity deflectingEntity, final EntityReference<Entity> newOwner, final boolean byAttack, final double power) {
        return deflect(deflection, deflectingEntity, newOwner, byAttack, new Vec3(power, power, power));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onDeflection(final boolean byAttack) {
    }

    protected void onItemBreak(final ItemStack item) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onHit(final HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type != HitResult.Type.ENTITY) {
            if (type == HitResult.Type.BLOCK) {
                BlockHitResult blockHit = (BlockHitResult) hitResult;
                onHitBlock(blockHit);
                BlockPos target = blockHit.getBlockPos();
                level().gameEvent(GameEvent.PROJECTILE_LAND, target, GameEvent.Context.of(this, level().getBlockState(target)));
                return;
            }
            return;
        }
        EntityHitResult entityHitResult = (EntityHitResult) hitResult;
        Entity entityHit = entityHitResult.getEntity();
        if (entityHit.is((TagKey) EntityTypeTags.REDIRECTABLE_PROJECTILE) && (entityHit instanceof Projectile)) {
            Projectile projectile = (Projectile) entityHit;
            onRedirectProjectile(projectile);
        }
        onHitEntity(entityHitResult);
        level().gameEvent(GameEvent.PROJECTILE_LAND, hitResult.getLocation(), GameEvent.Context.of(this, null));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onHitEntity(final EntityHitResult hitResult) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onHitBlock(final BlockHitResult hitResult) {
        BlockState state = level().getBlockState(hitResult.getBlockPos());
        state.onProjectileHit(level(), state, hitResult, this);
    }

    protected void onRedirectProjectile(final Projectile hitProjectile) {
        hitProjectile.deflect(ProjectileDeflection.AIM_DEFLECT, getOwner(), this.owner, true, 1.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canHitEntity(final Entity entity) {
        if (!entity.canBeHitByProjectile()) {
            return false;
        }
        Entity owner = getOwner();
        return owner == null || this.leftOwner || !owner.isPartOfSameEntityGraph(entity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateRotation() {
        Vec3 movement = getDeltaMovement();
        double sd = movement.horizontalDistance();
        setXRot(lerpRotation(this.xRotO, (float) (Mth.atan2(movement.y, sd) * 57.2957763671875d)));
        setYRot(lerpRotation(this.yRotO, (float) (Mth.atan2(movement.x, movement.z) * 57.2957763671875d)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static float lerpRotation(float rotO, final float rot) {
        while (rot - rotO < -180.0f) {
            rotO -= 360.0f;
        }
        while (rot - rotO >= 180.0f) {
            rotO += 360.0f;
        }
        return Mth.lerp(0.2f, rotO, rot);
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        Entity owner = getOwner();
        return new ClientboundAddEntityPacket(this, serverEntity, owner == null ? 0 : owner.getId());
    }

    @Override // net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        Entity owner = level().getEntity(packet.getData());
        if (owner != null) {
            setOwner(owner);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean mayInteract(final ServerLevel level, final BlockPos pos) {
        Entity owner = getOwner();
        if (owner instanceof Player) {
            return owner.mayInteract(level, pos);
        }
        return owner == null || ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
    }

    public boolean mayBreak(final ServerLevel level, final BlockPos pos) {
        return is((TagKey) EntityTypeTags.IMPACT_PROJECTILES) && ((Boolean) level.getGameRules().get(GameRules.PROJECTILES_CAN_BREAK_BLOCKS)).booleanValue() && ownerCanBreakBlock(level, new BlockInWorld(level, pos, false));
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return is((TagKey) EntityTypeTags.REDIRECTABLE_PROJECTILE);
    }

    @Override // net.minecraft.world.entity.Entity
    public float getPickRadius() {
        return isPickable() ? 1.0f : 0.0f;
    }

    public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(final LivingEntity hurtEntity, final DamageSource damageSource) {
        double dx = getDeltaMovement().x;
        double dz = getDeltaMovement().z;
        return DoubleDoubleImmutablePair.of(dx, dz);
    }

    @Override // net.minecraft.world.entity.Entity
    public int getDimensionChangingDelay() {
        return 2;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (!isInvulnerableToBase(source)) {
            markHurt();
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }

    public double getTrajectoryCorrectionFactor() {
        return getGravity() * 4.0d;
    }
}
