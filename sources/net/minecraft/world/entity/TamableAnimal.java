package net.minecraft.world.entity;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.scores.PlayerTeam;

/* loaded from: client (1).jar:net/minecraft/world/entity/TamableAnimal.class */
public abstract class TamableAnimal extends Animal implements OwnableEntity {
    public static final int TELEPORT_WHEN_DISTANCE_IS_SQ = 144;
    private static final int MIN_HORIZONTAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 2;
    private static final int MAX_HORIZONTAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 3;
    private static final int MAX_VERTICAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 1;
    private static final boolean DEFAULT_ORDERED_TO_SIT = false;
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNERUUID_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private boolean orderedToSit;

    /* JADX INFO: Access modifiers changed from: protected */
    public TamableAnimal(final EntityType<? extends TamableAnimal> type, final Level level) {
        super(type, level);
        this.orderedToSit = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS_ID, (byte) 0);
        entityData.define(DATA_OWNERUUID_ID, Optional.empty());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        EntityReference<LivingEntity> owner = getOwnerReference();
        EntityReference.store(owner, output, "Owner");
        output.putBoolean("Sitting", this.orderedToSit);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        EntityReference<LivingEntity> owner = EntityReference.readWithOldOwnerConversion(input, "Owner", level());
        if (owner != null) {
            try {
                this.entityData.set(DATA_OWNERUUID_ID, Optional.of(owner));
                setTame(true, false);
            } catch (Throwable th) {
                setTame(false, true);
            }
        } else {
            this.entityData.set(DATA_OWNERUUID_ID, Optional.empty());
            setTame(false, true);
        }
        this.orderedToSit = input.getBooleanOr("Sitting", false);
        setInSittingPose(this.orderedToSit);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return true;
    }

    protected void spawnTamingParticles(final boolean success) {
        ParticleOptions particle = ParticleTypes.HEART;
        if (!success) {
            particle = ParticleTypes.SMOKE;
        }
        for (int i = 0; i < 7; i++) {
            double xa = this.random.nextGaussian() * 0.02d;
            double ya = this.random.nextGaussian() * 0.02d;
            double za = this.random.nextGaussian() * 0.02d;
            level().addParticle(particle, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), xa, ya, za);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 7) {
            spawnTamingParticles(true);
        } else if (id == 6) {
            spawnTamingParticles(false);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public boolean isTame() {
        return (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & 4) != 0;
    }

    public void setTame(final boolean isTame, final boolean includeSideEffects) {
        byte current = ((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue();
        if (isTame) {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (current | 4)));
        } else {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (current & (-5))));
        }
        if (includeSideEffects) {
            applyTamingSideEffects();
        }
    }

    protected void applyTamingSideEffects() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void feed(final Player player, final InteractionHand hand, final ItemStack itemStack, final float healingFactor, final float defaultHeal) {
        FoodProperties foodProperties = (FoodProperties) itemStack.get(DataComponents.FOOD);
        usePlayerItem(player, hand, itemStack);
        healNaturally(foodProperties != null ? healingFactor * foodProperties.nutrition() : defaultHeal);
        playEatingSound();
    }

    public boolean isInSittingPose() {
        return (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & 1) != 0;
    }

    public void setInSittingPose(final boolean value) {
        byte current = ((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue();
        if (value) {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (current | 1)));
        } else {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (current & (-2))));
        }
    }

    @Override // net.minecraft.world.entity.OwnableEntity
    public EntityReference<LivingEntity> getOwnerReference() {
        return (EntityReference) ((Optional) this.entityData.get(DATA_OWNERUUID_ID)).orElse(null);
    }

    public void setOwner(final LivingEntity owner) {
        this.entityData.set(DATA_OWNERUUID_ID, Optional.ofNullable(owner).map((v0) -> {
            return EntityReference.of(v0);
        }));
    }

    public void setOwnerReference(final EntityReference<LivingEntity> owner) {
        this.entityData.set(DATA_OWNERUUID_ID, Optional.ofNullable(owner));
    }

    public void tame(final Player player) {
        setTame(true, true);
        setOwner(player);
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            CriteriaTriggers.TAME_ANIMAL.trigger(serverPlayer, this);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        if (isOwnedBy(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    public boolean isOwnedBy(final LivingEntity entity) {
        return entity == getOwner();
    }

    public boolean wantsToAttack(final LivingEntity target, final LivingEntity owner) {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public PlayerTeam getTeam() {
        LivingEntity owner;
        PlayerTeam ownTeam = super.getTeam();
        if (ownTeam != null) {
            return ownTeam;
        }
        if (isTame() && (owner = getRootOwner()) != null) {
            return owner.getTeam();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean considersEntityAsAlly(final Entity other) {
        if (isTame()) {
            LivingEntity owner = getRootOwner();
            if (other == owner) {
                return true;
            }
            if (owner != null) {
                return owner.considersEntityAsAlly(other);
            }
        }
        return super.considersEntityAsAlly(other);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (((Boolean) serverLevel.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)).booleanValue()) {
                LivingEntity owner = getOwner();
                if (owner instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) owner;
                    serverPlayer.sendSystemMessage(getCombatTracker().getDeathMessage());
                }
            }
        }
        super.die(source);
    }

    public boolean isOrderedToSit() {
        return this.orderedToSit;
    }

    public void setOrderedToSit(final boolean orderedToSit) {
        this.orderedToSit = orderedToSit;
    }

    public void tryToTeleportToOwner() {
        LivingEntity owner = getOwner();
        if (owner != null) {
            teleportToAroundBlockPos(owner.blockPosition());
        }
    }

    public boolean shouldTryTeleportToOwner() {
        LivingEntity owner = getOwner();
        return owner != null && distanceToSqr(getOwner()) >= 144.0d && owner.level().dimension().equals(level().dimension());
    }

    private void teleportToAroundBlockPos(final BlockPos targetPos) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int xd = this.random.nextIntBetweenInclusive(-3, 3);
            int zd = this.random.nextIntBetweenInclusive(-3, 3);
            if (Math.abs(xd) >= 2 || Math.abs(zd) >= 2) {
                int yd = this.random.nextIntBetweenInclusive(-1, 1);
                if (maybeTeleportTo(targetPos.getX() + xd, targetPos.getY() + yd, targetPos.getZ() + zd)) {
                    return;
                }
            }
        }
    }

    private boolean maybeTeleportTo(final int x, final int y, final int z) {
        if (!canTeleportTo(new BlockPos(x, y, z))) {
            return false;
        }
        snapTo(x + 0.5d, y, z + 0.5d, getYRot(), getXRot());
        this.navigation.stop();
        return true;
    }

    private boolean canTeleportTo(final BlockPos pos) {
        PathType pathType = WalkNodeEvaluator.getPathTypeStatic(this, pos);
        if (pathType != PathType.WALKABLE) {
            return false;
        }
        BlockState blockStateBelow = level().getBlockState(pos.below());
        if (!canFlyToOwner() && (blockStateBelow.getBlock() instanceof LeavesBlock)) {
            return false;
        }
        BlockPos delta = pos.subtract((Vec3i) blockPosition());
        return level().noCollision(this, getBoundingBox().move(delta));
    }

    public final boolean unableToMoveToOwner() {
        return isOrderedToSit() || isPassenger() || mayBeLeashed() || (getOwner() != null && getOwner().isSpectator());
    }

    protected boolean canFlyToOwner() {
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/TamableAnimal$TamableAnimalPanicGoal.class */
    public class TamableAnimalPanicGoal extends PanicGoal {
        final /* synthetic */ TamableAnimal this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TamableAnimalPanicGoal(final TamableAnimal this$0, final double speedModifier, final TagKey<DamageType> panicCausingDamageTypes) {
            super(this$0, speedModifier, panicCausingDamageTypes);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TamableAnimalPanicGoal(final TamableAnimal this$0, final double speedModifier) {
            super(this$0, speedModifier);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (!this.this$0.unableToMoveToOwner() && this.this$0.shouldTryTeleportToOwner()) {
                this.this$0.tryToTeleportToOwner();
            }
            super.tick();
        }
    }
}
