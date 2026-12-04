package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Silverfish.class */
public class Silverfish extends Monster {
    private SilverfishWakeUpFriendsGoal friendsGoal;

    public Silverfish(final EntityType<? extends Silverfish> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.friendsGoal = new SilverfishWakeUpFriendsGoal(this);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, level()));
        this.goalSelector.addGoal(3, this.friendsGoal);
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0d, false));
        this.goalSelector.addGoal(5, new SilverfishMergeWithStoneGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0d).add(Attributes.MOVEMENT_SPEED, 0.25d).add(Attributes.ATTACK_DAMAGE, 1.0d);
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.SILVERFISH_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        if ((source.getEntity() != null || source.is(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH)) && this.friendsGoal != null) {
            this.friendsGoal.notifyHurt();
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.yBodyRot = getYRot();
        super.tick();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void setYBodyRot(final float yBodyRot) {
        setYRot(yBodyRot);
        super.setYBodyRot(yBodyRot);
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (InfestedBlock.isCompatibleHostBlock(level.getBlockState(pos.below()))) {
            return 10.0f;
        }
        return super.getWalkTargetValue(pos, level);
    }

    public static boolean checkSilverfishSpawnRules(final EntityType<Silverfish> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (!checkAnyLightMonsterSpawnRules(type, level, spawnReason, pos, random)) {
            return false;
        }
        if (EntitySpawnReason.isSpawner(spawnReason)) {
            return true;
        }
        Player nearestPlayer = level.getNearestPlayer(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, 5.0d, true);
        return nearestPlayer == null;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Silverfish$SilverfishWakeUpFriendsGoal.class */
    private static class SilverfishWakeUpFriendsGoal extends Goal {
        private final Silverfish silverfish;
        private int lookForFriends;

        public SilverfishWakeUpFriendsGoal(final Silverfish silverfish) {
            this.silverfish = silverfish;
        }

        public void notifyHurt() {
            if (this.lookForFriends == 0) {
                this.lookForFriends = adjustedTickDelay(20);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.lookForFriends > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.lookForFriends--;
            if (this.lookForFriends <= 0) {
                Level level = this.silverfish.level();
                RandomSource random = this.silverfish.getRandom();
                BlockPos basePos = this.silverfish.blockPosition();
                int i = 0;
                while (true) {
                    int yOff = i;
                    if (yOff <= 5 && yOff >= -5) {
                        int i2 = 0;
                        while (true) {
                            int xOff = i2;
                            if (xOff > 10 || xOff < -10) {
                                break;
                            }
                            int i3 = 0;
                            while (true) {
                                int zOff = i3;
                                if (zOff > 10 || zOff < -10) {
                                    break;
                                }
                                BlockPos testPos = basePos.offset(xOff, yOff, zOff);
                                BlockState blockState = level.getBlockState(testPos);
                                Block block = blockState.getBlock();
                                if (block instanceof InfestedBlock) {
                                    InfestedBlock infestedBlock = (InfestedBlock) block;
                                    if (((Boolean) getServerLevel(level).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                                        level.destroyBlock(testPos, true, this.silverfish);
                                    } else {
                                        level.setBlockAndUpdate(testPos, infestedBlock.hostStateByInfested(level.getBlockState(testPos)));
                                    }
                                    if (random.nextBoolean()) {
                                        return;
                                    }
                                }
                                i3 = (zOff <= 0 ? 1 : 0) - zOff;
                            }
                            i2 = (xOff <= 0 ? 1 : 0) - xOff;
                        }
                        i = (yOff <= 0 ? 1 : 0) - yOff;
                    } else {
                        return;
                    }
                }
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Silverfish$SilverfishMergeWithStoneGoal.class */
    private static class SilverfishMergeWithStoneGoal extends RandomStrollGoal {
        private Direction selectedDirection;
        private boolean doMerge;

        public SilverfishMergeWithStoneGoal(final Silverfish silverfish) {
            super(silverfish, 1.0d, 10);
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.RandomStrollGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.mob.getTarget() != null || !this.mob.getNavigation().isDone()) {
                return false;
            }
            RandomSource random = this.mob.getRandom();
            if (((Boolean) getServerLevel(this.mob).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && random.nextInt(reducedTickDelay(10)) == 0) {
                this.selectedDirection = Direction.getRandom(random);
                BlockPos pos = BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5d, this.mob.getZ()).relative(this.selectedDirection);
                BlockState blockState = this.mob.level().getBlockState(pos);
                if (InfestedBlock.isCompatibleHostBlock(blockState)) {
                    this.doMerge = true;
                    return true;
                }
            }
            this.doMerge = false;
            return super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.RandomStrollGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (this.doMerge) {
                return false;
            }
            return super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.RandomStrollGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            if (!this.doMerge) {
                super.start();
                return;
            }
            LevelAccessor level = this.mob.level();
            BlockPos pos = BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5d, this.mob.getZ()).relative(this.selectedDirection);
            BlockState blockState = level.getBlockState(pos);
            if (InfestedBlock.isCompatibleHostBlock(blockState)) {
                level.setBlockAndUpdate(pos, InfestedBlock.infestedStateByHost(blockState));
                this.mob.spawnAnim();
                this.mob.discard();
            }
        }
    }
}
