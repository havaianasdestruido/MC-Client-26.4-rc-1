package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/AbstractDragonSittingPhase.class */
public abstract class AbstractDragonSittingPhase extends AbstractDragonPhaseInstance {
    public AbstractDragonSittingPhase(final EnderDragon dragon) {
        super(dragon);
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public boolean isSitting() {
        return true;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public float onHurt(final DamageSource source, final float damage) {
        if (source.is(DamageTypeTags.CANNOT_HURT_PERCHING_ENDER_DRAGON)) {
            if (source.getDirectEntity() != null) {
                source.getDirectEntity().igniteForSeconds(1.0f);
                return 0.0f;
            }
            return 0.0f;
        }
        return super.onHurt(source, damage);
    }
}
