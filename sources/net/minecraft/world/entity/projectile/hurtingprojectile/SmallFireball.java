package net.minecraft.world.entity.projectile.hurtingprojectile;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/hurtingprojectile/SmallFireball.class */
public class SmallFireball extends Fireball {
    public SmallFireball(final EntityType<? extends SmallFireball> type, final Level level) {
        super(type, level);
    }

    public SmallFireball(final Level level, final LivingEntity mob, final Vec3 direction) {
        super(EntityTypes.SMALL_FIREBALL, mob, direction, level);
    }

    public SmallFireball(final Level level, final double x, final double y, final double z, final Vec3 direction) {
        super(EntityTypes.SMALL_FIREBALL, x, y, z, direction, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Entity entity = hitResult.getEntity();
        Entity owner = getOwner();
        int remainingFireTicks = entity.getRemainingFireTicks();
        entity.igniteForSeconds(5.0f);
        DamageSource damageSource = damageSources().fireball(this, owner);
        if (!entity.hurtServer(serverLevel, damageSource, 5.0f)) {
            entity.setRemainingFireTicks(remainingFireTicks);
        } else {
            EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Entity owner = getOwner();
        if (!(owner instanceof Mob) || ((Boolean) serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
            BlockPos pos = hitResult.getBlockPos().relative(hitResult.getDirection());
            if (level().isEmptyBlock(pos)) {
                level().setBlockAndUpdate(pos, BaseFireBlock.getState(level(), pos));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        if (!level().isClientSide()) {
            discard();
        }
    }
}
