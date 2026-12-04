package net.minecraft.world.entity;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/NeutralMob.class */
public interface NeutralMob {
    public static final String TAG_ANGER_END_TIME = "anger_end_time";
    public static final String TAG_ANGRY_AT = "angry_at";
    public static final long NO_ANGER_END_TIME = -1;

    long getPersistentAngerEndTime();

    void setPersistentAngerEndTime(long endTime);

    EntityReference<LivingEntity> getPersistentAngerTarget();

    void setPersistentAngerTarget(final EntityReference<LivingEntity> persistentAngerTarget);

    void startPersistentAngerTimer();

    Level level();

    LivingEntity getLastHurtByMob();

    void setLastHurtByMob(final LivingEntity hurtBy);

    void setTarget(final LivingEntity target);

    boolean canAttack(final LivingEntity target);

    LivingEntity getTarget();

    LivingEntity getTargetUnchecked();

    default void setTimeToRemainAngry(final long remainingTime) {
        setPersistentAngerEndTime(level().getGameTime() + remainingTime);
    }

    default void addPersistentAngerSaveData(final ValueOutput output) {
        output.putLong(TAG_ANGER_END_TIME, getPersistentAngerEndTime());
        output.storeNullable(TAG_ANGRY_AT, EntityReference.codec(), getPersistentAngerTarget());
    }

    default void readPersistentAngerSaveData(final Level level, final ValueInput input) {
        Optional<Long> endTime = input.getLong(TAG_ANGER_END_TIME);
        if (endTime.isPresent()) {
            setPersistentAngerEndTime(endTime.get().longValue());
        } else {
            Optional<Integer> angerTime = input.getInt("AngerTime");
            if (angerTime.isPresent()) {
                setTimeToRemainAngry(angerTime.get().intValue());
            } else {
                setPersistentAngerEndTime(-1L);
            }
        }
        if (!(level instanceof ServerLevel)) {
            return;
        }
        setPersistentAngerTarget(EntityReference.read(input, TAG_ANGRY_AT));
        setTarget(EntityReference.getLivingEntity(getPersistentAngerTarget(), level));
    }

    default void updatePersistentAnger(final ServerLevel level, final boolean stayAngryIfTargetPresent) {
        LivingEntity previousTarget = getTargetUnchecked();
        EntityReference<LivingEntity> persistentAngerTarget = getPersistentAngerTarget();
        if (previousTarget != null && previousTarget.isDeadOrDying() && persistentAngerTarget != null && persistentAngerTarget.matches(previousTarget) && (previousTarget instanceof Mob)) {
            stopBeingAngry();
            return;
        }
        LivingEntity target = getTarget();
        if (target != null) {
            boolean newTarget = persistentAngerTarget == null || !persistentAngerTarget.matches(target);
            if (newTarget) {
                setPersistentAngerTarget(EntityReference.of(target));
            }
            if (newTarget || stayAngryIfTargetPresent) {
                startPersistentAngerTimer();
            }
        }
        if (persistentAngerTarget != null && !isAngry() && (target == null || !isValidPlayerTarget(target) || !stayAngryIfTargetPresent)) {
            stopBeingAngry();
        }
        LivingEntity persistentTarget = EntityReference.getLivingEntity(persistentAngerTarget, level);
        if (persistentTarget instanceof Player) {
            Player player = (Player) persistentTarget;
            if (player.isCreative() || player.isSpectator() || level.getDifficulty() == Difficulty.PEACEFUL) {
                stopBeingAngry();
            }
        }
    }

    private static boolean isValidPlayerTarget(final LivingEntity target) {
        if (target instanceof Player) {
            Player player = (Player) target;
            if (!player.isCreative() && !player.isSpectator() && player.level().getDifficulty() != Difficulty.PEACEFUL) {
                return true;
            }
        }
        return false;
    }

    default boolean isAngryAt(final LivingEntity entity, final ServerLevel level) {
        if (!canAttack(entity)) {
            return false;
        }
        if (isValidPlayerTarget(entity) && isAngryAtAllPlayers(level)) {
            return true;
        }
        EntityReference<LivingEntity> persistentAngerTarget = getPersistentAngerTarget();
        return persistentAngerTarget != null && persistentAngerTarget.matches(entity);
    }

    default boolean isAngryAtAllPlayers(final ServerLevel level) {
        return ((Boolean) level.getGameRules().get(GameRules.UNIVERSAL_ANGER)).booleanValue() && isAngry() && getPersistentAngerTarget() == null;
    }

    default boolean isAngry() {
        long endTime = getPersistentAngerEndTime();
        if (endTime > 0) {
            long remaining = endTime - level().getGameTime();
            return remaining > 0;
        }
        return false;
    }

    default void playerDied(final ServerLevel level, final Player player) {
        EntityReference<LivingEntity> persistentAngerTarget;
        if (!((Boolean) level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)).booleanValue() || (persistentAngerTarget = getPersistentAngerTarget()) == null || !persistentAngerTarget.matches(player)) {
            return;
        }
        stopBeingAngry();
    }

    default void forgetCurrentTargetAndRefreshUniversalAnger() {
        stopBeingAngry();
        startPersistentAngerTimer();
    }

    default void stopBeingAngry() {
        setLastHurtByMob(null);
        setPersistentAngerTarget(null);
        setTarget(null);
        setPersistentAngerEndTime(-1L);
    }
}
