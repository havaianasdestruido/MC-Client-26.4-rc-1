package net.minecraft.world.entity.monster.spider;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/spider/CaveSpider.class */
public class CaveSpider extends Spider {
    public CaveSpider(final EntityType<? extends CaveSpider> type, final Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createCaveSpider() {
        return Spider.createAttributes().add(Attributes.MAX_HEALTH, 12.0d);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (super.doHurtTarget(level, target)) {
            if (target instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) target;
                int poisonTime = 0;
                if (level().getDifficulty() == Difficulty.NORMAL) {
                    poisonTime = 7;
                } else if (level().getDifficulty() == Difficulty.HARD) {
                    poisonTime = 15;
                }
                if (poisonTime > 0) {
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTime * 20, 0), this);
                    return true;
                }
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.monster.spider.Spider, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        return groupData;
    }

    @Override // net.minecraft.world.entity.monster.spider.Spider, net.minecraft.world.entity.Entity
    public Vec3 getVehicleAttachmentPoint(final Entity vehicle) {
        if (vehicle.getBbWidth() <= getBbWidth()) {
            return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.21875d * getScale(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }
}
