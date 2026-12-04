package net.minecraft.world.entity.projectile.throwableitemprojectile;

import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.PotionTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/throwableitemprojectile/AbstractThrownPotion.class */
public abstract class AbstractThrownPotion extends ThrowableItemProjectile {
    public static final double SPLASH_RANGE = 4.0d;
    protected static final double SPLASH_RANGE_SQ = 16.0d;
    public static final Predicate<LivingEntity> WATER_SENSITIVE_OR_ON_FIRE = livingEntity -> {
        return livingEntity.isSensitiveToWater() || livingEntity.isOnFire();
    };

    protected abstract void onHitAsPotion(ServerLevel level, ItemStack potionItem, HitResult hitResult);

    public AbstractThrownPotion(final EntityType<? extends AbstractThrownPotion> type, final Level level) {
        super(type, level);
    }

    public AbstractThrownPotion(final EntityType<? extends AbstractThrownPotion> type, final Level level, final LivingEntity owner, final ItemStack itemStack) {
        super(type, owner, level, itemStack);
    }

    public AbstractThrownPotion(final EntityType<? extends AbstractThrownPotion> type, final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
        super(type, x, y, z, level, itemStack);
    }

    @Override // net.minecraft.world.entity.projectile.ThrowableProjectile, net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.05d;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (level().isClientSide()) {
            return;
        }
        ItemStack potionItemStack = getItem();
        Direction hitDirection = hitResult.getDirection();
        BlockPos blockHitPos = hitResult.getBlockPos();
        BlockPos blockEffectPos = blockHitPos.relative(hitDirection);
        PotionContents potion = (PotionContents) potionItemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        if (potion.is(PotionTags.DOUSES_FIRE)) {
            douseFire(blockEffectPos);
            douseFire(blockEffectPos.relative(hitDirection.getOpposite()));
            Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
            while (it.hasNext()) {
                Direction direction = it.next();
                douseFire(blockEffectPos.relative(direction));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHit(final HitResult hitResult) {
        super.onHit(hitResult);
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel) level;
        ItemStack potionItemStack = getItem();
        PotionContents potion = (PotionContents) potionItemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        affectEntitiesAround(level2, potion);
        if (potion.hasEffects()) {
            onHitAsPotion(level2, potionItemStack, hitResult);
        }
        if (potion.potion().isPresent() && potion.potion().get().value().hasInstantEffects()) {
            level2.levelEvent(LevelEvent.PARTICLES_INSTANT_POTION_SPLASH, blockPosition(), potion.getColor());
            if (!isSilent()) {
                level2.levelEvent(LevelEvent.SOUND_INSTANT_POTION_SPLASH, blockPosition(), 0);
            }
        } else {
            level2.levelEvent(LevelEvent.PARTICLES_SPELL_POTION_SPLASH, blockPosition(), potion.getColor());
            if (!isSilent()) {
                level2.levelEvent(LevelEvent.SOUND_SPELL_POTION_SPLASH, blockPosition(), 0);
            }
        }
        discard();
    }

    private void affectEntitiesAround(final ServerLevel level, final PotionContents potion) {
        boolean hurtsWaterSensitiveEntities = potion.is(PotionTags.HURTS_WATER_SENSITIVE_ENTITIES);
        boolean extinguishesEntities = potion.is(PotionTags.EXTINGUISHES_ENTITIES);
        AABB aabb = getBoundingBox().inflate(4.0d, 2.0d, 4.0d);
        if (hurtsWaterSensitiveEntities || extinguishesEntities) {
            List<LivingEntity> burningOrWaterSensitiveEntities = level().getEntitiesOfClass(LivingEntity.class, aabb, WATER_SENSITIVE_OR_ON_FIRE);
            for (LivingEntity entity : burningOrWaterSensitiveEntities) {
                double dist = distanceToSqr(entity);
                if (dist < 16.0d) {
                    if (hurtsWaterSensitiveEntities && entity.isSensitiveToWater()) {
                        entity.hurtServer(level, damageSources().indirectMagic(this, getOwner()), 1.0f);
                    }
                    if (extinguishesEntities && entity.isOnFire() && entity.isAlive()) {
                        entity.extinguishFire();
                    }
                }
            }
        }
        if (potion.is(PotionTags.REHYDRATES_AXOLOTLS)) {
            List<Axolotl> axolotlEntities = level().getEntitiesOfClass(Axolotl.class, aabb);
            for (Axolotl axolotl : axolotlEntities) {
                axolotl.rehydrate();
            }
        }
    }

    private void douseFire(final BlockPos pos) {
        BlockState blockState = level().getBlockState(pos);
        if (blockState.is((TagKey) BlockTags.FIRE)) {
            level().destroyBlock(pos, false, this);
        } else if (AbstractCandleBlock.isLit(blockState)) {
            AbstractCandleBlock.extinguish(null, blockState, level(), pos);
        } else if (CampfireBlock.isLitCampfire(blockState)) {
            level().levelEvent(null, LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
            CampfireBlock.douse(getOwner(), level(), pos, blockState);
            level().setBlockAndUpdate(pos, blockState.setValue(CampfireBlock.LIT, false));
        }
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(final LivingEntity hurtEntity, final DamageSource damageSource) {
        double dx = hurtEntity.position().x - position().x;
        double dz = hurtEntity.position().z - position().z;
        return DoubleDoubleImmutablePair.of(dx, dz);
    }
}
