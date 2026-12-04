package net.minecraft.world.entity.animal.fish;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/Cod.class */
public class Cod extends AbstractSchoolingFish {
    public Cod(final EntityType<? extends Cod> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.COD_BUCKET);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.COD_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish
    protected SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }
}
