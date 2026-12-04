package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/DragonSittingScanningPhase.class */
public class DragonSittingScanningPhase extends AbstractDragonSittingPhase {
    private static final int SITTING_SCANNING_IDLE_TICKS = 100;
    private static final int SITTING_ATTACK_Y_VIEW_RANGE = 10;
    private static final int SITTING_ATTACK_VIEW_RANGE = 20;
    private static final int SITTING_CHARGE_VIEW_RANGE = 150;
    private static final TargetingConditions CHARGE_TARGETING = TargetingConditions.forCombat().range(150.0d);
    private final TargetingConditions scanTargeting;
    private int scanningTime;

    public DragonSittingScanningPhase(final EnderDragon dragon) {
        super(dragon);
        this.scanTargeting = TargetingConditions.forCombat().range(20.0d).selector(target, level -> {
            return Math.abs(target.getY() - dragon.getY()) <= 10.0d;
        });
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doServerTick(final ServerLevel level) {
        this.scanningTime++;
        LivingEntity attackTarget = level.getNearestPlayer(this.scanTargeting, this.dragon, this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
        if (attackTarget != null) {
            if (this.scanningTime > 25) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_ATTACKING);
                return;
            }
            Vec3 aim = new Vec3(attackTarget.getX() - this.dragon.getX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, attackTarget.getZ() - this.dragon.getZ()).normalize();
            Vec3 dir = new Vec3(Mth.sin(this.dragon.getYRot() * 0.017453292f), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -Mth.cos(this.dragon.getYRot() * 0.017453292f)).normalize();
            float dot = (float) dir.dot(aim);
            float angle = ((float) (Math.acos(dot) * 57.2957763671875d)) + 0.5f;
            if (angle < 0.0f || angle > 10.0f) {
                double xAttackDist = attackTarget.getX() - this.dragon.head.getX();
                double zAttackDist = attackTarget.getZ() - this.dragon.head.getZ();
                double yRotDelta = Math.clamp(Mth.wrapDegrees((180.0d - (Mth.atan2(xAttackDist, zAttackDist) * 57.2957763671875d)) - this.dragon.getYRot()), -100.0d, 100.0d);
                this.dragon.yRotA *= 0.8f;
                float dist = ((float) Math.sqrt((xAttackDist * xAttackDist) + (zAttackDist * zAttackDist))) + 1.0f;
                if (dist > 40.0f) {
                    dist = 40.0f;
                }
                this.dragon.yRotA += ((float) yRotDelta) * ((0.7f / dist) / dist);
                this.dragon.setYRot(this.dragon.getYRot() + this.dragon.yRotA);
            }
        } else if (this.scanningTime >= 100) {
            LivingEntity attackTarget2 = level.getNearestPlayer(CHARGE_TARGETING, this.dragon, this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            if (attackTarget2 != null) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                ((DragonChargePlayerPhase) this.dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER)).setTarget(new Vec3(attackTarget2.getX(), attackTarget2.getY(), attackTarget2.getZ()));
            }
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void begin() {
        this.scanningTime = 0;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public EnderDragonPhase<DragonSittingScanningPhase> getPhase() {
        return EnderDragonPhase.SITTING_SCANNING;
    }
}
