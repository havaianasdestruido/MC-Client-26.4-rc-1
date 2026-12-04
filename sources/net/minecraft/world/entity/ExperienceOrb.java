package net.minecraft.world.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/ExperienceOrb.class */
public class ExperienceOrb extends Entity {
    protected static final EntityDataAccessor<Integer> DATA_VALUE = SynchedEntityData.defineId(ExperienceOrb.class, EntityDataSerializers.INT);
    private static final int LIFETIME = 6000;
    private static final int ENTITY_SCAN_PERIOD = 20;
    private static final int MAX_FOLLOW_DIST = 8;
    private static final int ORB_GROUPS_PER_AREA = 40;
    private static final double ORB_MERGE_DISTANCE = 0.5d;
    private static final short DEFAULT_HEALTH = 5;
    private static final short DEFAULT_AGE = 0;
    private static final short DEFAULT_VALUE = 0;
    private static final int DEFAULT_COUNT = 1;
    private int age;
    private int health;
    private int count;
    private Player followingPlayer;
    private final RandomSource synchronizedRandom;

    public ExperienceOrb(final Level level, final double x, final double y, final double z, final int value) {
        this(level, new Vec3(x, y, z), Vec3.ZERO, value);
    }

    public ExperienceOrb(final Level level, final Vec3 pos, final Vec3 roughly, final int value) {
        this(EntityTypes.EXPERIENCE_ORB, level);
        setPos(pos);
        if (!level.isClientSide()) {
            setYRot(this.random.nextFloat() * 360.0f);
            Vec3 randomMovement = new Vec3(((this.random.nextDouble() * 0.2d) - 0.1d) * 2.0d, this.random.nextDouble() * 0.2d * 2.0d, ((this.random.nextDouble() * 0.2d) - 0.1d) * 2.0d);
            if (roughly.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && roughly.dot(randomMovement) < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                randomMovement = randomMovement.scale(-1.0d);
            }
            double size = getBoundingBox().getSize();
            setPos(pos.add(roughly.normalize().scale(size * 0.5d)));
            setDeltaMovement(randomMovement);
            if (!level.noCollision(getBoundingBox())) {
                unstuckIfPossible(size);
            }
        }
        setValue(value);
    }

    public ExperienceOrb(final EntityType<? extends ExperienceOrb> type, final Level level) {
        super(type, level);
        this.age = 0;
        this.health = 5;
        this.count = 1;
        this.synchronizedRandom = RandomSource.create(0L);
    }

    protected void unstuckIfPossible(final double maxDistance) {
        Vec3 center = position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getBbHeight() / 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        VoxelShape allowedCenters = Shapes.create(AABB.ofSize(center, maxDistance, maxDistance, maxDistance));
        level().findFreePosition(this, allowedCenters, center, getBbWidth(), getBbHeight(), getBbWidth()).ifPresent(pos -> {
            setPos(pos.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-getBbHeight()) / 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        });
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_VALUE, 0);
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.03d;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        if (this.firstTick && level().isClientSide()) {
            this.firstTick = false;
            return;
        }
        super.tick();
        boolean colliding = !level().noCollision(getBoundingBox());
        if (isEyeInFluid(FluidTags.WATER)) {
            setUnderwaterMovement();
        } else if (!colliding) {
            applyGravity();
        }
        if (level().getFluidState(blockPosition()).is((TagKey) FluidTags.LAVA)) {
            setSynchronizedRandomSeed(this.synchronizedRandom);
            setDeltaMovement((this.synchronizedRandom.nextFloat() - this.synchronizedRandom.nextFloat()) * 0.2f, 0.20000000298023224d, (this.synchronizedRandom.nextFloat() - this.synchronizedRandom.nextFloat()) * 0.2f);
            this.needsSync = true;
        }
        if (this.tickCount % 20 == 1) {
            scanForMerges();
        }
        followNearbyPlayer();
        if (this.followingPlayer == null && !level().isClientSide() && colliding) {
            boolean nextColliding = !level().noCollision(getBoundingBox().move(getDeltaMovement()));
            if (nextColliding) {
                moveTowardsClosestSpace(getX(), (getBoundingBox().minY + getBoundingBox().maxY) / 2.0d, getZ());
                this.needsSync = true;
            }
        }
        double fallSpeed = getDeltaMovement().y;
        move(MoverType.SELF, getDeltaMovement());
        applyEffectsFromBlocks();
        float friction = getAirDrag();
        if (onGround()) {
            friction *= level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction();
        }
        setDeltaMovement(getDeltaMovement().scale(friction));
        if (this.verticalCollisionBelow && fallSpeed < (-getGravity())) {
            setDeltaMovement(new Vec3(getDeltaMovement().x, (-fallSpeed) * 0.4d, getDeltaMovement().z));
        }
        this.age++;
        if (this.age >= LIFETIME) {
            discard();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return 0.98f;
    }

    private void followNearbyPlayer() {
        if (this.followingPlayer == null || this.followingPlayer.isRemoved() || this.followingPlayer.isSpectator() || this.followingPlayer.distanceToSqr(this) > 64.0d) {
            Player nearestPlayer = level().getNearestPlayer(this, 8.0d);
            if (nearestPlayer != null && !nearestPlayer.isSpectator() && !nearestPlayer.isDeadOrDying()) {
                this.followingPlayer = nearestPlayer;
            } else {
                this.followingPlayer = null;
            }
        }
        if (this.followingPlayer != null) {
            Vec3 delta = new Vec3(this.followingPlayer.getX() - getX(), (this.followingPlayer.getY() + (this.followingPlayer.getEyeHeight() / 2.0d)) - getY(), this.followingPlayer.getZ() - getZ());
            double length = delta.lengthSqr();
            double power = 1.0d - (Math.sqrt(length) / 8.0d);
            addDeltaMovement(delta.normalize().scale(power * power * 0.1d));
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return getOnPos(0.999999f);
    }

    private void scanForMerges() {
        if (level() instanceof ServerLevel) {
            List<ExperienceOrb> orbs = level().getEntities(EntityTypeTest.forClass(ExperienceOrb.class), getBoundingBox().inflate(0.5d), this::canMerge);
            for (ExperienceOrb orb : orbs) {
                merge(orb);
            }
        }
    }

    public static void award(final ServerLevel level, final Vec3 pos, final int amount) {
        awardWithDirection(level, pos, Vec3.ZERO, amount);
    }

    public static void awardWithDirection(final ServerLevel level, final Vec3 pos, final Vec3 roughDirection, int amount) {
        while (amount > 0) {
            int newCount = getExperienceValue(amount);
            amount -= newCount;
            if (!tryMergeToExisting(level, pos, newCount)) {
                level.addFreshEntity(new ExperienceOrb(level, pos, roughDirection, newCount));
            }
        }
    }

    private static boolean tryMergeToExisting(final ServerLevel level, final Vec3 pos, final int value) {
        AABB box = AABB.ofSize(pos, 1.0d, 1.0d, 1.0d);
        int id = level.getRandom().nextInt(40);
        List<ExperienceOrb> orbs = level.getEntities(EntityTypeTest.forClass(ExperienceOrb.class), box, orb -> {
            return canMerge(orb, id, value);
        });
        if (!orbs.isEmpty()) {
            ExperienceOrb orb2 = orbs.get(0);
            orb2.count++;
            orb2.age = 0;
            return true;
        }
        return false;
    }

    private boolean canMerge(final ExperienceOrb orb) {
        return orb != this && canMerge(orb, getId(), getValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean canMerge(final ExperienceOrb orb, final int id, final int value) {
        return !orb.isRemoved() && (orb.getId() - id) % 40 == 0 && orb.getValue() == value;
    }

    private void merge(final ExperienceOrb orb) {
        this.count += orb.count;
        this.age = Math.min(this.age, orb.age);
        orb.discard();
    }

    private void setUnderwaterMovement() {
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x * 0.9900000095367432d, Math.min(movement.y + 5.000000237487257E-4d, 0.05999999865889549d), movement.z * 0.9900000095367432d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void onEnterFluid(final Holder<Fluid> fluid) {
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtClient(final DamageSource source) {
        return !isInvulnerableToBase(source);
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableToBase(source)) {
            return false;
        }
        markHurt();
        this.health = (int) (this.health - damage);
        if (this.health <= 0) {
            discard();
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putShort(LivingEntity.TAG_HEALTH, (short) this.health);
        output.putShort("Age", (short) this.age);
        output.putShort("Value", (short) getValue());
        output.putInt("Count", this.count);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        this.health = input.getShortOr(LivingEntity.TAG_HEALTH, (short) 5);
        this.age = input.getShortOr("Age", (short) 0);
        setValue(input.getShortOr("Value", (short) 0));
        this.count = ((Integer) input.read("Count", ExtraCodecs.POSITIVE_INT).orElse(1)).intValue();
    }

    @Override // net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (player.takeXpDelay == 0) {
            player.takeXpDelay = 2;
            player.take(this, 1);
            int remaining = repairPlayerItems(serverPlayer, getValue());
            if (remaining > 0) {
                player.giveExperiencePoints(remaining);
            }
            this.count--;
            if (this.count == 0) {
                discard();
            }
        }
    }

    private int repairPlayerItems(final ServerPlayer player, final int amount) {
        int remaining;
        Optional<EnchantedItemInUse> selected = EnchantmentHelper.getRandomItemWith(EnchantmentEffectComponents.REPAIR_WITH_XP, player, (v0) -> {
            return v0.isDamaged();
        });
        if (selected.isPresent()) {
            ItemStack itemStack = selected.get().itemStack();
            int toRepairFromXpAmount = EnchantmentHelper.modifyDurabilityToRepairFromXp(player.level(), itemStack, amount);
            int repair = Math.min(toRepairFromXpAmount, itemStack.getDamageValue());
            itemStack.setDamageValue(itemStack.getDamageValue() - repair);
            if (repair > 0 && (remaining = amount - ((repair * amount) / toRepairFromXpAmount)) > 0) {
                return repairPlayerItems(player, remaining);
            }
            return 0;
        }
        return amount;
    }

    public int getValue() {
        return ((Integer) this.entityData.get(DATA_VALUE)).intValue();
    }

    private void setValue(final int value) {
        this.entityData.set(DATA_VALUE, Integer.valueOf(value));
    }

    public int getIcon() {
        int value = getValue();
        if (value >= 2477) {
            return 10;
        }
        if (value >= 1237) {
            return 9;
        }
        if (value >= 617) {
            return 8;
        }
        if (value >= 307) {
            return 7;
        }
        if (value >= 149) {
            return 6;
        }
        if (value >= 73) {
            return 5;
        }
        if (value >= 37) {
            return 4;
        }
        if (value >= 17) {
            return 3;
        }
        if (value >= 7) {
            return 2;
        }
        if (value >= 3) {
            return 1;
        }
        return 0;
    }

    public static int getExperienceValue(final int maxValue) {
        if (maxValue >= 2477) {
            return 2477;
        }
        if (maxValue >= 1237) {
            return 1237;
        }
        if (maxValue >= 617) {
            return 617;
        }
        if (maxValue >= 307) {
            return 307;
        }
        if (maxValue >= 149) {
            return 149;
        }
        if (maxValue >= 73) {
            return 73;
        }
        if (maxValue >= 37) {
            return 37;
        }
        if (maxValue >= 17) {
            return 17;
        }
        if (maxValue >= 7) {
            return 7;
        }
        if (maxValue >= 3) {
            return 3;
        }
        return 1;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAttackable() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.AMBIENT;
    }

    @Override // net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this);
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }
}
