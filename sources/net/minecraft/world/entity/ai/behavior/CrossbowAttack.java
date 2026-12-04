package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/CrossbowAttack.class */
public class CrossbowAttack<E extends Mob & CrossbowAttackMob, T extends LivingEntity> extends Behavior<E> {
    private static final int TIMEOUT = 1200;
    private int attackDelay;
    private CrossbowState crossbowState;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/CrossbowAttack$CrossbowState.class */
    public enum CrossbowState {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY_TO_ATTACK
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected /* bridge */ /* synthetic */ boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity body) {
        return checkExtraStartConditions(level, (ServerLevel) ((Mob) body));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected /* bridge */ /* synthetic */ boolean canStillUse(final ServerLevel level, final LivingEntity body, final long timestamp) {
        return canStillUse(level, (ServerLevel) ((Mob) body), timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void stop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        stop(level, (ServerLevel) ((Mob) body), timestamp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void tick(final ServerLevel level, final LivingEntity body, final long timestamp) {
        tick(level, (ServerLevel) ((Mob) body), timestamp);
    }

    public CrossbowAttack() {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), 1200);
        this.crossbowState = CrossbowState.UNCHARGED;
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected boolean checkExtraStartConditions(final ServerLevel level, final E body) {
        LivingEntity attackTarget = getAttackTarget(body);
        return body.isHolding(Items.CROSSBOW) && BehaviorUtils.canSee(body, attackTarget) && BehaviorUtils.isWithinAttackRange(body, attackTarget, 0);
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected boolean canStillUse(final ServerLevel level, final E body, final long timestamp) {
        return body.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && checkExtraStartConditions(level, (ServerLevel) body);
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected void tick(final ServerLevel level, final E body, final long timestamp) {
        LivingEntity target = getAttackTarget(body);
        lookAtTarget(body, target);
        crossbowAttack(body, target);
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected void stop(final ServerLevel level, final E body, final long timestamp) {
        if (body.isUsingItem()) {
            body.stopUsingItem();
        }
        if (body.isHolding(Items.CROSSBOW)) {
            body.setChargingCrossbow(false);
            body.getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void crossbowAttack(final E body, final LivingEntity target) {
        if (this.crossbowState == CrossbowState.UNCHARGED) {
            body.startUsingItem(ProjectileUtil.getWeaponHoldingHand(body, Items.CROSSBOW));
            this.crossbowState = CrossbowState.CHARGING;
            body.setChargingCrossbow(true);
        } else if (this.crossbowState == CrossbowState.CHARGING) {
            if (!body.isUsingItem()) {
                this.crossbowState = CrossbowState.UNCHARGED;
            }
            int pullTime = body.getTicksUsingItem();
            ItemStack useItem = body.getUseItem();
            if (pullTime >= CrossbowItem.getChargeDuration(useItem, body)) {
                body.releaseUsingItem();
                this.crossbowState = CrossbowState.CHARGED;
                this.attackDelay = 20 + body.getRandom().nextInt(20);
                body.setChargingCrossbow(false);
            }
        } else if (this.crossbowState == CrossbowState.CHARGED) {
            this.attackDelay--;
            if (this.attackDelay == 0) {
                this.crossbowState = CrossbowState.READY_TO_ATTACK;
            }
        } else if (this.crossbowState == CrossbowState.READY_TO_ATTACK) {
            ((RangedAttackMob) body).performRangedAttack(target, 1.0f);
            this.crossbowState = CrossbowState.UNCHARGED;
        }
    }

    private void lookAtTarget(final Mob body, final LivingEntity target) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new EntityTracker(target, true));
    }

    private static LivingEntity getAttackTarget(final LivingEntity body) {
        return (LivingEntity) body.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
    }
}
