package net.minecraft.world.entity.projectile.arrow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/arrow/Arrow.class */
public class Arrow extends AbstractArrow {
    private static final int EXPOSED_POTION_DECAY_TIME = 600;
    private static final int NO_EFFECT_COLOR = -1;
    private static final EntityDataAccessor<Integer> ID_EFFECT_COLOR = SynchedEntityData.defineId(Arrow.class, EntityDataSerializers.INT);
    private static final byte EVENT_POTION_PUFF = 0;

    public Arrow(final EntityType<? extends Arrow> type, final Level level) {
        super(type, level);
    }

    public Arrow(final Level level, final double x, final double y, final double z, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        super(EntityTypes.ARROW, x, y, z, level, pickupItemStack, firedFromWeapon);
        updateColor();
    }

    public Arrow(final Level level, final LivingEntity owner, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        super(EntityTypes.ARROW, owner, level, pickupItemStack, firedFromWeapon);
        updateColor();
    }

    private PotionContents getPotionContents() {
        return (PotionContents) getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }

    private float getPotionDurationScale() {
        return ((Float) getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_DURATION_SCALE, Float.valueOf(1.0f))).floatValue();
    }

    private void setPotionContents(final PotionContents potionContents) {
        getPickupItemStackOrigin().set(DataComponents.POTION_CONTENTS, potionContents);
        updateColor();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    public void setPickupItemStack(final ItemStack itemStack) {
        super.setPickupItemStack(itemStack);
        updateColor();
    }

    private void updateColor() {
        PotionContents potionContents = getPotionContents();
        this.entityData.set(ID_EFFECT_COLOR, Integer.valueOf(potionContents.equals(PotionContents.EMPTY) ? -1 : potionContents.getColor()));
    }

    public void addEffect(final MobEffectInstance effect) {
        setPotionContents(getPotionContents().withEffectAdded(effect));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(ID_EFFECT_COLOR, -1);
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow, net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (isInGround()) {
                if (this.inGroundTime % 5 == 0) {
                    makeParticle(1);
                    return;
                }
                return;
            }
            makeParticle(2);
        } else if (isInGround() && this.inGroundTime != 0 && !getPotionContents().equals(PotionContents.EMPTY) && this.inGroundTime >= 600) {
            level().broadcastEntityEvent(this, (byte) 0);
            setPickupItemStack(new ItemStack(Items.ARROW));
        }
    }

    private void makeParticle(final int amount) {
        int colorValue = getColor();
        if (colorValue == -1 || amount <= 0) {
            return;
        }
        for (int i = 0; i < amount; i++) {
            level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, colorValue), getRandomX(0.5d), getRandomY(), getRandomZ(0.5d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    public int getColor() {
        return ((Integer) this.entityData.get(ID_EFFECT_COLOR)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    public void doPostHurtEffects(final LivingEntity mob) {
        super.doPostHurtEffects(mob);
        Entity effectSource = getEffectSource();
        PotionContents potionContents = getPotionContents();
        float durationScale = getPotionDurationScale();
        potionContents.forEachEffect(effect -> {
            mob.addEffect(effect, effectSource);
        }, durationScale);
    }

    @Override // net.minecraft.world.entity.projectile.arrow.AbstractArrow
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 0) {
            int colorValue = getColor();
            if (colorValue != -1) {
                float red = ((colorValue >> 16) & 255) / 255.0f;
                float green = ((colorValue >> 8) & 255) / 255.0f;
                float blue = ((colorValue >> 0) & 255) / 255.0f;
                for (int i = 0; i < 20; i++) {
                    level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, red, green, blue), getRandomX(0.5d), getRandomY(), getRandomZ(0.5d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                return;
            }
            return;
        }
        super.handleEntityEvent(id);
    }
}
