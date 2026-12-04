package net.minecraft.world.entity.animal.fish;

import java.util.List;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/Pufferfish.class */
public class Pufferfish extends AbstractFish {
    private int inflateCounter;
    private int deflateTimer;
    public static final int STATE_SMALL = 0;
    public static final int STATE_MID = 1;
    public static final int STATE_FULL = 2;
    private static final int DEFAULT_PUFF_STATE = 0;
    private static final EntityDataAccessor<Integer> PUFF_STATE = SynchedEntityData.defineId(Pufferfish.class, EntityDataSerializers.INT);
    private static final TargetingConditions.Selector SCARY_MOB = target, level -> {
        if (target instanceof Player) {
            Player player = (Player) target;
            if (player.isCreative()) {
                return false;
            }
        }
        return !target.is((TagKey) EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH);
    };
    private static final TargetingConditions TARGETING_CONDITIONS = TargetingConditions.forNonCombat().ignoreInvisibilityTesting().ignoreLineOfSight().selector(SCARY_MOB);

    public Pufferfish(final EntityType<? extends Pufferfish> type, final Level level) {
        super(type, level);
        refreshDimensions();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(PUFF_STATE, 0);
    }

    public int getPuffState() {
        return ((Integer) this.entityData.get(PUFF_STATE)).intValue();
    }

    public void setPuffState(final int state) {
        this.entityData.set(PUFF_STATE, Integer.valueOf(state));
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (PUFF_STATE.equals(accessor)) {
            refreshDimensions();
        }
        super.onSyncedDataUpdated(accessor);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("PuffState", getPuffState());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setPuffState(Math.min(input.getIntOr("PuffState", 0), 2));
    }

    @Override // net.minecraft.world.entity.Bucketable
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.PUFFERFISH_BUCKET);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new PufferfishPuffGoal(this));
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        if (!level().isClientSide() && isAlive() && isEffectiveAi()) {
            if (this.inflateCounter > 0) {
                if (getPuffState() == 0) {
                    makeSound(SoundEvents.PUFFER_FISH_BLOW_UP);
                    setPuffState(1);
                } else if (this.inflateCounter > 40 && getPuffState() == 1) {
                    makeSound(SoundEvents.PUFFER_FISH_BLOW_UP);
                    setPuffState(2);
                }
                this.inflateCounter++;
            } else if (getPuffState() != 0) {
                if (this.deflateTimer > 60 && getPuffState() == 2) {
                    makeSound(SoundEvents.PUFFER_FISH_BLOW_OUT);
                    setPuffState(1);
                } else if (this.deflateTimer > 100 && getPuffState() == 1) {
                    makeSound(SoundEvents.PUFFER_FISH_BLOW_OUT);
                    setPuffState(0);
                }
                this.deflateTimer++;
            }
        }
        super.tick();
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (isAlive() && getPuffState() > 0) {
                List<Mob> mobs = level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(0.3d), target -> {
                    return TARGETING_CONDITIONS.test(level2, this, target);
                });
                for (Mob mob : mobs) {
                    if (mob.isAlive()) {
                        touch(level2, mob);
                    }
                }
            }
        }
    }

    private void touch(final ServerLevel level, final Mob mob) {
        if (doTeamsAllowDamage(mob)) {
            int puffState = getPuffState();
            if (mob.hurtServer(level, damageSources().mobAttack(this), 1 + puffState)) {
                mob.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this);
                playSound(SoundEvents.PUFFER_FISH_STING);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        if (doTeamsAllowDamage(player)) {
            int puffState = getPuffState();
            if (player instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) player;
                if (puffState > 0 && player.hurtServer(serverPlayer.level(), damageSources().mobAttack(this), 1 + puffState)) {
                    if (!isSilent()) {
                        serverPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PUFFER_FISH_STING, 0.0f));
                    }
                    player.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this);
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.PUFFER_FISH_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.PUFFER_FISH_HURT;
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish
    protected SoundEvent getFlopSound() {
        return SoundEvents.PUFFER_FISH_FLOP;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return super.getDefaultDimensions(pose).scale(getScale(getPuffState()));
    }

    private static float getScale(final int state) {
        switch (state) {
            case 0:
                return 0.5f;
            case 1:
                return 0.7f;
            default:
                return 1.0f;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/Pufferfish$PufferfishPuffGoal.class */
    private static class PufferfishPuffGoal extends Goal {
        private final Pufferfish fish;

        public PufferfishPuffGoal(final Pufferfish fish) {
            this.fish = fish;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            List<LivingEntity> entities = this.fish.level().getEntitiesOfClass(LivingEntity.class, this.fish.getBoundingBox().inflate(2.0d), target -> {
                return Pufferfish.TARGETING_CONDITIONS.test(getServerLevel(this.fish), this.fish, target);
            });
            return !entities.isEmpty();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.fish.inflateCounter = 1;
            this.fish.deflateTimer = 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.fish.inflateCounter = 0;
        }
    }
}
