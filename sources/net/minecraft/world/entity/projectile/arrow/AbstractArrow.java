package net.minecraft.world.entity.projectile.arrow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/arrow/AbstractArrow.class */
public abstract class AbstractArrow extends Projectile {
    private static final double ARROW_BASE_DAMAGE = 2.0d;
    private static final int SHAKE_TIME = 7;
    private static final float WATER_INERTIA = 0.6f;
    private static final float INERTIA = 0.99f;
    private static final short DEFAULT_LIFE = 0;
    private static final byte DEFAULT_SHAKE = 0;
    private static final boolean DEFAULT_IN_GROUND = false;
    private static final boolean DEFAULT_CRIT = false;
    private static final byte DEFAULT_PIERCE_LEVEL = 0;
    private static final EntityDataAccessor<Byte> ID_FLAGS = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> PIERCE_LEVEL = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> IN_GROUND = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BOOLEAN);
    private static final int FLAG_CRIT = 1;
    private static final int FLAG_NOPHYSICS = 2;
    private BlockState lastState;
    protected int inGroundTime;
    public Pickup pickup;
    public int shakeTime;
    private int life;
    private double baseDamage;
    private SoundEvent soundEvent;
    private IntOpenHashSet piercingIgnoreEntityIds;
    private List<Entity> piercedAndKilledEntities;
    private ItemStack pickupItemStack;
    private ItemStack firedFromWeapon;

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.entity.projectile.arrow.AbstractArrow.setOwner(net.minecraft.world.entity.Entity):void, file: client (1).jar:net/minecraft/world/entity/projectile/arrow/AbstractArrow.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void setOwner(net.minecraft.world.entity.Entity r1) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.entity.projectile.arrow.AbstractArrow.setOwner(net.minecraft.world.entity.Entity):void, file: client (1).jar:net/minecraft/world/entity/projectile/arrow/AbstractArrow.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.projectile.arrow.AbstractArrow.setOwner(net.minecraft.world.entity.Entity):void");
    }

    protected abstract ItemStack getDefaultPickupItem();

    /* loaded from: client (1).jar:net/minecraft/world/entity/projectile/arrow/AbstractArrow$Pickup.class */
    public enum Pickup {
        DISALLOWED,
        ALLOWED,
        CREATIVE_ONLY;
        
        public static final Codec<Pickup> LEGACY_CODEC = Codec.BYTE.xmap((v0) -> {
            return byOrdinal(v0);
        }, p -> {
            return Byte.valueOf((byte) p.ordinal());
        });

        public static Pickup byOrdinal(int ordinal) {
            if (ordinal < 0 || ordinal > values().length) {
                ordinal = 0;
            }
            return values()[ordinal];
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractArrow(final EntityType<? extends AbstractArrow> type, final Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
        this.shakeTime = 0;
        this.life = 0;
        this.baseDamage = ARROW_BASE_DAMAGE;
        this.soundEvent = getDefaultHitGroundSoundEvent();
        this.pickupItemStack = getDefaultPickupItem();
        this.firedFromWeapon = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractArrow(final EntityType<? extends AbstractArrow> type, final double x, final double y, final double z, final Level level, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        this(type, level);
        this.pickupItemStack = pickupItemStack.copy();
        applyComponentsFromItemStack(pickupItemStack);
        Unit intangible = (Unit) pickupItemStack.remove(DataComponents.INTANGIBLE_PROJECTILE);
        if (intangible != null) {
            this.pickup = Pickup.CREATIVE_ONLY;
        }
        setPos(x, y, z);
        if (firedFromWeapon != null && (level instanceof ServerLevel)) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (firedFromWeapon.isEmpty()) {
                throw new IllegalArgumentException("Invalid weapon firing an arrow");
            }
            this.firedFromWeapon = firedFromWeapon.copy();
            int pierceLevel = EnchantmentHelper.getPiercingCount(serverLevel, firedFromWeapon, this.pickupItemStack);
            if (pierceLevel > 0) {
                setPierceLevel((byte) pierceLevel);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractArrow(final EntityType<? extends AbstractArrow> type, final LivingEntity mob, final Level level, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        this(type, mob.getX(), mob.getEyeY() - 0.10000000149011612d, mob.getZ(), level, pickupItemStack, firedFromWeapon);
        setOwner(mob);
    }

    public void setSoundEvent(final SoundEvent soundEvent) {
        this.soundEvent = soundEvent;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = getBoundingBox().getSize() * 10.0d;
        if (Double.isNaN(size)) {
            size = 1.0d;
        }
        double size2 = size * 64.0d * getViewScale();
        return distance < size2 * size2;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(ID_FLAGS, (byte) 0);
        entityData.define(PIERCE_LEVEL, (byte) 0);
        entityData.define(IN_GROUND, false);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    public void shoot(final double xd, final double yd, final double zd, final float pow, final float uncertainty) {
        super.shoot(xd, yd, zd, pow, uncertainty);
        this.life = 0;
    }

    @Override // net.minecraft.world.entity.Entity
    public void lerpMotion(final Vec3 movement) {
        super.lerpMotion(movement);
        this.life = 0;
        if (isInGround() && movement.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            setInGround(false);
        }
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (!this.firstTick && this.shakeTime <= 0 && accessor.equals(IN_GROUND) && isInGround()) {
            this.shakeTime = 7;
        }
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        float yRot;
        boolean physicsEnabled = !isNoPhysics();
        Vec3 movement = getDeltaMovement();
        BlockPos blockPos = blockPosition();
        BlockState blockState = level().getBlockState(blockPos);
        if (!blockState.isAir() && physicsEnabled) {
            VoxelShape shape = blockState.getCollisionShape(level(), blockPos);
            if (!shape.isEmpty()) {
                Vec3 position = position();
                Iterator<AABB> it = shape.toAabbs().iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    AABB aabb = it.next();
                    if (aabb.move(blockPos).contains(position)) {
                        setDeltaMovement(Vec3.ZERO);
                        setInGround(true);
                        break;
                    }
                }
            }
        }
        if (this.shakeTime > 0) {
            this.shakeTime--;
        }
        if (isInWaterOrRain()) {
            clearFire();
        }
        if (isInGround() && physicsEnabled) {
            if (!level().isClientSide()) {
                if (this.lastState != blockState && shouldFall()) {
                    startFalling();
                } else {
                    tickDespawn();
                }
            }
            this.inGroundTime++;
            if (isAlive()) {
                applyEffectsFromBlocks();
            }
            if (!level().isClientSide()) {
                setSharedFlagOnFire(getRemainingFireTicks() > 0);
                return;
            }
            return;
        }
        this.inGroundTime = 0;
        Vec3 originalPosition = position();
        if (isInWater()) {
            applyInertia(getWaterInertia());
            addBubbleParticles(originalPosition);
        }
        if (isCritArrow()) {
            for (int i = 0; i < 4; i++) {
                level().addParticle(ParticleTypes.CRIT, originalPosition.x + ((movement.x * i) / 4.0d), originalPosition.y + ((movement.y * i) / 4.0d), originalPosition.z + ((movement.z * i) / 4.0d), -movement.x, (-movement.y) + 0.2d, -movement.z);
            }
        }
        if (!physicsEnabled) {
            yRot = (float) (Mth.atan2(-movement.x, -movement.z) * 57.2957763671875d);
        } else {
            yRot = (float) (Mth.atan2(movement.x, movement.z) * 57.2957763671875d);
        }
        float xRot = (float) (Mth.atan2(movement.y, movement.horizontalDistance()) * 57.2957763671875d);
        setXRot(lerpRotation(getXRot(), xRot));
        setYRot(lerpRotation(getYRot(), yRot));
        checkLeftOwner();
        if (physicsEnabled) {
            BlockHitResult blockHitResult = level().clipIncludingBorder(new ClipContext(originalPosition, originalPosition.add(movement), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            stepMoveAndHit(blockHitResult);
        } else {
            setPos(originalPosition.add(movement));
            applyEffectsFromBlocks();
        }
        if (!isInWater()) {
            applyInertia(getAirDrag());
        }
        if (physicsEnabled && !isInGround()) {
            applyGravity();
        }
        super.tick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return 0.99f;
    }

    private void stepMoveAndHit(final BlockHitResult blockHitResult) {
        while (isAlive()) {
            Vec3 initialPosition = position();
            ArrayList<EntityHitResult> entitiesHit = new ArrayList<>(findHitEntities(initialPosition, blockHitResult.getLocation()));
            entitiesHit.sort(Comparator.comparingDouble(c -> {
                return initialPosition.distanceToSqr(c.getEntity().position());
            }));
            EntityHitResult firstEntityHit = entitiesHit.isEmpty() ? null : (EntityHitResult) entitiesHit.getFirst();
            Vec3 nextLocation = ((HitResult) Objects.requireNonNullElse(firstEntityHit, blockHitResult)).getLocation();
            setPos(nextLocation);
            applyEffectsFromBlocks(initialPosition, nextLocation);
            if (this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
                handlePortal();
            }
            if (entitiesHit.isEmpty()) {
                if (isAlive() && blockHitResult.getType() != HitResult.Type.MISS) {
                    hitTargetOrDeflectSelf(blockHitResult);
                    this.needsSync = true;
                    return;
                }
                return;
            } else if (isAlive() && !this.noPhysics) {
                ProjectileDeflection deflection = hitTargetsOrDeflectSelf(entitiesHit);
                this.needsSync = true;
                if (getPierceLevel() <= 0 || deflection != ProjectileDeflection.NONE) {
                    return;
                }
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:5:0x0010  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private net.minecraft.world.entity.projectile.ProjectileDeflection hitTargetsOrDeflectSelf(final java.util.Collection<net.minecraft.world.phys.EntityHitResult> r4) {
        /*
            r3 = this;
            r0 = r4
            java.util.Iterator r0 = r0.iterator()
            r5 = r0
        L7:
            r0 = r5
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L36
            r0 = r5
            java.lang.Object r0 = r0.next()
            net.minecraft.world.phys.EntityHitResult r0 = (net.minecraft.world.phys.EntityHitResult) r0
            r6 = r0
            r0 = r3
            r1 = r6
            net.minecraft.world.entity.projectile.ProjectileDeflection r0 = r0.hitTargetOrDeflectSelf(r1)
            r7 = r0
            r0 = r3
            boolean r0 = r0.isAlive()
            if (r0 == 0) goto L30
            r0 = r7
            net.minecraft.world.entity.projectile.ProjectileDeflection r1 = net.minecraft.world.entity.projectile.ProjectileDeflection.NONE
            if (r0 == r1) goto L33
        L30:
            r0 = r7
            return r0
        L33:
            goto L7
        L36:
            net.minecraft.world.entity.projectile.ProjectileDeflection r0 = net.minecraft.world.entity.projectile.ProjectileDeflection.NONE
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.projectile.arrow.AbstractArrow.hitTargetsOrDeflectSelf(java.util.Collection):net.minecraft.world.entity.projectile.ProjectileDeflection");
    }

    private void applyInertia(final float inertia) {
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.scale(inertia));
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.05d;
    }

    private boolean shouldFall() {
        return isInGround() && level().noCollision(new AABB(position(), position()).inflate(0.06d));
    }

    private void startFalling() {
        setInGround(false);
        Vec3 deltaMovement = getDeltaMovement();
        setDeltaMovement(deltaMovement.multiply(this.random.nextFloat() * 0.2f, this.random.nextFloat() * 0.2f, this.random.nextFloat() * 0.2f));
        this.life = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isInGround() {
        return ((Boolean) this.entityData.get(IN_GROUND)).booleanValue();
    }

    protected void setInGround(final boolean inGround) {
        this.entityData.set(IN_GROUND, Boolean.valueOf(inGround));
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return !isInGround();
    }

    @Override // net.minecraft.world.entity.Entity
    public void move(final MoverType moverType, final Vec3 delta) {
        super.move(moverType, delta);
        if (moverType != MoverType.SELF && shouldFall()) {
            startFalling();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tickDespawn() {
        this.life++;
        if (this.life >= 1200) {
            discard();
        }
    }

    private void resetPiercedEntities() {
        if (this.piercedAndKilledEntities != null) {
            this.piercedAndKilledEntities.clear();
        }
        if (this.piercingIgnoreEntityIds != null) {
            this.piercingIgnoreEntityIds.clear();
        }
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onItemBreak(final ItemStack item) {
        this.firedFromWeapon = null;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void onAboveBubbleColumn(final boolean dragDown, final BlockPos pos) {
        if (isInGround()) {
            return;
        }
        super.onAboveBubbleColumn(dragDown, pos);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void onInsideBubbleColumn(final boolean dragDown) {
        if (isInGround()) {
            return;
        }
        super.onInsideBubbleColumn(dragDown);
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final double xa, final double ya, final double za) {
        if (isInGround()) {
            return;
        }
        super.push(xa, ya, za);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity entity = hitResult.getEntity();
        float pow = (float) getDeltaMovement().length();
        double arrowDamage = this.baseDamage;
        Entity currentOwner = getOwner();
        DamageSource damageSource = damageSources().arrow(this, currentOwner != null ? currentOwner : this);
        if (getWeaponItem() != null) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                arrowDamage = EnchantmentHelper.modifyDamage(serverLevel, getWeaponItem(), entity, damageSource, (float) arrowDamage);
            }
        }
        int damage = Mth.ceil(Math.clamp(pow * arrowDamage, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.147483647E9d));
        if (getPierceLevel() > 0) {
            if (this.piercingIgnoreEntityIds == null) {
                this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
            }
            if (this.piercedAndKilledEntities == null) {
                this.piercedAndKilledEntities = new ArrayList(5);
            }
            if (this.piercingIgnoreEntityIds.size() < getPierceLevel() + 1) {
                this.piercingIgnoreEntityIds.add(entity.getId());
            } else {
                discard();
                return;
            }
        }
        if (isCritArrow()) {
            long dmgIncrease = this.random.nextInt((damage / 2) + 2);
            damage = (int) Math.min(dmgIncrease + damage, 2147483647L);
        }
        if (currentOwner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity) currentOwner;
            livingOwner.setLastHurtMob(entity);
        }
        int remainingFireTicks = entity.getRemainingFireTicks();
        if (isOnFire()) {
            entity.igniteForSeconds(5.0f);
        }
        if (entity.hurtOrSimulate(damageSource, damage)) {
            if (entity instanceof LivingEntity) {
                LivingEntity mob = (LivingEntity) entity;
                if (!level().isClientSide() && getPierceLevel() <= 0) {
                    mob.setArrowCount(mob.getArrowCount() + 1);
                }
                doKnockback(mob, damageSource);
                Level level2 = level();
                if (level2 instanceof ServerLevel) {
                    ServerLevel serverLevel2 = (ServerLevel) level2;
                    EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel2, mob, damageSource, getWeaponItem());
                }
                doPostHurtEffects(mob);
                if ((mob instanceof Player) && (currentOwner instanceof ServerPlayer)) {
                    ServerPlayer ownerPlayer = (ServerPlayer) currentOwner;
                    if (!isSilent() && mob != ownerPlayer) {
                        ownerPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND, 0.0f));
                    }
                }
                if (!entity.isAlive() && this.piercedAndKilledEntities != null) {
                    this.piercedAndKilledEntities.add(mob);
                }
                if (!level().isClientSide() && (currentOwner instanceof ServerPlayer)) {
                    ServerPlayer player = (ServerPlayer) currentOwner;
                    if (this.piercedAndKilledEntities != null) {
                        CriteriaTriggers.KILLED_BY_ARROW.trigger(player, this.piercedAndKilledEntities, this.firedFromWeapon);
                    } else if (!entity.isAlive()) {
                        CriteriaTriggers.KILLED_BY_ARROW.trigger(player, List.of(entity), this.firedFromWeapon);
                    }
                }
            }
            playSound(this.soundEvent, 1.0f, 1.2f / ((this.random.nextFloat() * 0.2f) + 0.9f));
            if (getPierceLevel() <= 0) {
                discard();
            }
        } else if (entity.projectileReceivesSideEffectsOnHit(false)) {
            entity.setRemainingFireTicks(remainingFireTicks);
            deflect(ProjectileDeflection.REVERSE, entity, this.owner, false, 0.2d);
            Level level3 = level();
            if (level3 instanceof ServerLevel) {
                ServerLevel level4 = (ServerLevel) level3;
                if (getDeltaMovement().lengthSqr() < 1.0E-7d) {
                    if (this.pickup == Pickup.ALLOWED) {
                        spawnAtLocation(level4, getPickupItem(), 0.1f);
                    }
                    discard();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0034  */
    /* JADX WARN: Removed duplicated region for block: B:14:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void doKnockback(final net.minecraft.world.entity.LivingEntity r9, final net.minecraft.world.damagesource.DamageSource r10) {
        /*
            r8 = this;
            r0 = r8
            net.minecraft.world.item.ItemStack r0 = r0.firedFromWeapon
            if (r0 == 0) goto L2b
            r0 = r8
            net.minecraft.world.level.Level r0 = r0.level()
            r14 = r0
            r0 = r14
            boolean r0 = r0 instanceof net.minecraft.server.level.ServerLevel
            if (r0 == 0) goto L2b
            r0 = r14
            net.minecraft.server.level.ServerLevel r0 = (net.minecraft.server.level.ServerLevel) r0
            r13 = r0
            r0 = r13
            r1 = r8
            net.minecraft.world.item.ItemStack r1 = r1.firedFromWeapon
            r2 = r9
            r3 = r10
            r4 = 0
            float r0 = net.minecraft.world.item.enchantment.EnchantmentHelper.modifyKnockback(r0, r1, r2, r3, r4)
            goto L2c
        L2b:
            r0 = 0
        L2c:
            double r0 = (double) r0
            r11 = r0
            r0 = r11
            r1 = 0
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 <= 0) goto L78
            r0 = 0
            r1 = 4607182418800017408(0x3ff0000000000000, double:1.0)
            r2 = r9
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> r3 = net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE
            double r2 = r2.getAttributeValue(r3)
            double r1 = r1 - r2
            double r0 = java.lang.Math.max(r0, r1)
            r13 = r0
            r0 = r8
            net.minecraft.world.phys.Vec3 r0 = r0.getDeltaMovement()
            r1 = 4607182418800017408(0x3ff0000000000000, double:1.0)
            r2 = 0
            r3 = 4607182418800017408(0x3ff0000000000000, double:1.0)
            net.minecraft.world.phys.Vec3 r0 = r0.multiply(r1, r2, r3)
            net.minecraft.world.phys.Vec3 r0 = r0.normalize()
            r1 = r11
            r2 = 4603579539098121011(0x3fe3333333333333, double:0.6)
            double r1 = r1 * r2
            r2 = r13
            double r1 = r1 * r2
            net.minecraft.world.phys.Vec3 r0 = r0.scale(r1)
            r15 = r0
            r0 = r15
            double r0 = r0.lengthSqr()
            r1 = 0
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 <= 0) goto L78
            r0 = r9
            r1 = r15
            double r1 = r1.x
            r2 = 4591870180066957722(0x3fb999999999999a, double:0.1)
            r3 = r15
            double r3 = r3.z
            r0.push(r1, r2, r3)
        L78:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.projectile.arrow.AbstractArrow.doKnockback(net.minecraft.world.entity.LivingEntity, net.minecraft.world.damagesource.DamageSource):void");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        this.lastState = level().getBlockState(hitResult.getBlockPos());
        super.onHitBlock(hitResult);
        ItemStack weaponItem = getWeaponItem();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (weaponItem != null) {
                hitBlockEnchantmentEffects(serverLevel, hitResult, weaponItem);
            }
        }
        Vec3 movement = getDeltaMovement();
        Vec3 offsetDirection = new Vec3(Math.signum(movement.x), Math.signum(movement.y), Math.signum(movement.z));
        Vec3 scaledMovement = offsetDirection.scale(0.05000000074505806d);
        setPos(position().subtract(scaledMovement));
        setDeltaMovement(Vec3.ZERO);
        playSound(getHitGroundSoundEvent(), 1.0f, 1.2f / ((this.random.nextFloat() * 0.2f) + 0.9f));
        setInGround(true);
        this.shakeTime = 7;
        setCritArrow(false);
        setPierceLevel((byte) 0);
        setSoundEvent(SoundEvents.ARROW_HIT);
        resetPiercedEntities();
    }

    protected void hitBlockEnchantmentEffects(final ServerLevel serverLevel, final BlockHitResult hitResult, final ItemStack weapon) {
        LivingEntity livingEntity;
        Vec3 compensatedHitPosition = hitResult.getBlockPos().clampLocationWithin(hitResult.getLocation());
        Entity owner = getOwner();
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity) owner;
            livingEntity = livingOwner;
        } else {
            livingEntity = null;
        }
        EnchantmentHelper.onHitBlock(serverLevel, weapon, livingEntity, this, null, compensatedHitPosition, serverLevel.getBlockState(hitResult.getBlockPos()), item -> {
            this.firedFromWeapon = null;
        });
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getWeaponItem() {
        return this.firedFromWeapon;
    }

    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.ARROW_HIT;
    }

    protected final SoundEvent getHitGroundSoundEvent() {
        return this.soundEvent;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void doPostHurtEffects(final LivingEntity mob) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public EntityHitResult findHitEntity(final Vec3 from, final Vec3 to) {
        return ProjectileUtil.getEntityHitResult(level(), this, from, to, getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0d), this::canHitEntity);
    }

    protected Collection<EntityHitResult> findHitEntities(final Vec3 from, final Vec3 to) {
        return ProjectileUtil.getManyEntityHitResult(level(), this, from, to, getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0d), this::canHitEntity, false, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public boolean canHitEntity(final Entity entity) {
        if (entity instanceof Player) {
            Player playerEntity = (Player) entity;
            Entity owner = getOwner();
            if (owner instanceof Player) {
                Player player = (Player) owner;
                if (!player.canHarmPlayer(playerEntity)) {
                    return false;
                }
            }
        }
        return super.canHitEntity(entity) && (this.piercingIgnoreEntityIds == null || !this.piercingIgnoreEntityIds.contains(entity.getId()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putShort("life", (short) this.life);
        output.storeNullable("inBlockState", BlockState.CODEC, this.lastState);
        output.putByte("shake", (byte) this.shakeTime);
        output.putBoolean("inGround", isInGround());
        output.store("pickup", Pickup.LEGACY_CODEC, this.pickup);
        output.putDouble("damage", this.baseDamage);
        output.putBoolean("crit", isCritArrow());
        output.putByte("PierceLevel", getPierceLevel());
        output.store("SoundEvent", BuiltInRegistries.SOUND_EVENT.byNameCodec(), this.soundEvent);
        output.store(DecoratedPotBlockEntity.TAG_ITEM, ItemStack.CODEC, this.pickupItemStack);
        output.storeNullable("weapon", ItemStack.CODEC, this.firedFromWeapon);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getShortOr("life", (short) 0);
        this.lastState = (BlockState) input.read("inBlockState", BlockState.CODEC).orElse(null);
        this.shakeTime = input.getByteOr("shake", (byte) 0) & 255;
        setInGround(input.getBooleanOr("inGround", false));
        this.baseDamage = input.getDoubleOr("damage", ARROW_BASE_DAMAGE);
        this.pickup = (Pickup) input.read("pickup", Pickup.LEGACY_CODEC).orElse(Pickup.DISALLOWED);
        setCritArrow(input.getBooleanOr("crit", false));
        setPierceLevel(input.getByteOr("PierceLevel", (byte) 0));
        this.soundEvent = (SoundEvent) input.read("SoundEvent", BuiltInRegistries.SOUND_EVENT.byNameCodec()).orElse(getDefaultHitGroundSoundEvent());
        setPickupItemStack((ItemStack) input.read(DecoratedPotBlockEntity.TAG_ITEM, ItemStack.CODEC).orElse(getDefaultPickupItem()));
        this.firedFromWeapon = (ItemStack) input.read("weapon", ItemStack.CODEC).orElse(null);
    }

    @Override // net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        if (level().isClientSide()) {
            return;
        }
        if ((isInGround() || isNoPhysics()) && this.shakeTime <= 0 && tryPickup(player)) {
            player.take(this, 1);
            discard();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean tryPickup(final Player player) {
        switch (this.pickup.ordinal()) {
            case 0:
                return false;
            case 1:
                return player.getInventory().add(getPickupItem());
            case 2:
                return player.hasInfiniteMaterials();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ItemStack getPickupItem() {
        return this.pickupItemStack.copy();
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    public ItemStack getPickupItemStackOrigin() {
        return this.pickupItemStack;
    }

    public void setBaseDamage(final double baseDamage) {
        this.baseDamage = baseDamage;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAttackable() {
        return is((TagKey) EntityTypeTags.REDIRECTABLE_PROJECTILE);
    }

    public void setCritArrow(final boolean critArrow) {
        setFlag(1, critArrow);
    }

    private void setPierceLevel(final byte pieceLevel) {
        this.entityData.set(PIERCE_LEVEL, Byte.valueOf(pieceLevel));
    }

    private void setFlag(final int flag, final boolean value) {
        byte flags = ((Byte) this.entityData.get(ID_FLAGS)).byteValue();
        if (value) {
            this.entityData.set(ID_FLAGS, Byte.valueOf((byte) (flags | flag)));
        } else {
            this.entityData.set(ID_FLAGS, Byte.valueOf((byte) (flags & (flag ^ (-1)))));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setPickupItemStack(final ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            this.pickupItemStack = itemStack;
        } else {
            this.pickupItemStack = getDefaultPickupItem();
        }
    }

    public boolean isCritArrow() {
        byte flags = ((Byte) this.entityData.get(ID_FLAGS)).byteValue();
        return (flags & 1) != 0;
    }

    public byte getPierceLevel() {
        return ((Byte) this.entityData.get(PIERCE_LEVEL)).byteValue();
    }

    public void setBaseDamageFromMob(final float power) {
        setBaseDamage((power * 2.0f) + this.random.triangle(level().getDifficulty().getId() * 0.11d, 0.57425d));
    }

    protected float getWaterInertia() {
        return 0.6f;
    }

    public void setNoPhysics(final boolean noPhysics) {
        this.noPhysics = noPhysics;
        setFlag(2, noPhysics);
    }

    public boolean isNoPhysics() {
        if (level().isClientSide()) {
            return (((Byte) this.entityData.get(ID_FLAGS)).byteValue() & 2) != 0;
        }
        return this.noPhysics;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return super.isPickable() && !isInGround();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        if (slot == 0) {
            return SlotAccess.of(this::getPickupItemStackOrigin, this::setPickupItemStack);
        }
        return super.getSlot(slot);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    protected boolean shouldBounceOnWorldBorder() {
        return true;
    }
}
