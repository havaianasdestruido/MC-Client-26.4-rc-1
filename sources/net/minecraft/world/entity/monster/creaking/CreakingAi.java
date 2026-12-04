package net.minecraft.world.entity.monster.creaking;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/creaking/CreakingAi.class */
public class CreakingAi {
    private static ActivityData<Creaking> initCoreActivity() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new Swim<Creaking>(0.8f) { // from class: net.minecraft.world.entity.monster.creaking.CreakingAi.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // net.minecraft.world.entity.ai.behavior.Swim, net.minecraft.world.entity.ai.behavior.Behavior
            public boolean checkExtraStartConditions(final ServerLevel level, final Creaking body) {
                return body.canMove() && super.checkExtraStartConditions(level, (LivingEntity) body);
            }
        }, new LookAtTargetSink(45, 90), new MoveToTargetSink()));
    }

    private static ActivityData<Creaking> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, 10, ImmutableList.of(StartAttacking.create(level, mob -> {
            return mob.isActive();
        }, level2, mob2 -> {
            return mob2.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
        }), SetEntityLookTargetSometimes.create(8.0f, UniformInt.of(30, 60)), new RunOne(ImmutableList.of(Pair.of(RandomStroll.stroll(0.3f), 2), Pair.of(SetWalkTargetFromLookTarget.create(0.3f, 3), 2), Pair.of(new DoNothing(30, 60), 1)))));
    }

    private static ActivityData<Creaking> initFightActivity(final Creaking body) {
        return ActivityData.create(Activity.FIGHT, 10, ImmutableList.of(SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), MeleeAttack.create((v0) -> {
            return v0.canMove();
        }, 40), StopAttackingIfTargetInvalid.create(serverLevel, target -> {
            return !isAttackTargetStillValid(body, target);
        })), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>) ImmutableSet.of(Pair.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT)));
    }

    private static boolean isAttackTargetStillValid(final Creaking creaking, final LivingEntity target) {
        return ((Boolean) creaking.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS).map(players -> {
            boolean z;
            if (target instanceof Player) {
                Player player = (Player) target;
                if (players.contains(player) && creaking.canAttack(target)) {
                    z = true;
                    return Boolean.valueOf(z);
                }
            }
            z = false;
            return Boolean.valueOf(z);
        }).orElse(false)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static List<ActivityData<Creaking>> getActivities(final Creaking creaking) {
        return List.of(initCoreActivity(), initIdleActivity(), initFightActivity(creaking));
    }

    public static void updateActivity(final Creaking creaking) {
        if (!creaking.canMove()) {
            creaking.getBrain().useDefaultActivity();
        } else {
            creaking.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
        }
    }
}
