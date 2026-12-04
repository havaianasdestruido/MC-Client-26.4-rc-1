package net.minecraft.world.entity;

import java.util.function.Consumer;
import net.minecraft.world.level.block.BaseFireBlock;

/* loaded from: client (1).jar:net/minecraft/world/entity/InsideBlockEffectType.class */
public enum InsideBlockEffectType {
    FREEZE(entity -> {
        entity.setIsInPowderSnow(true);
        entity.freezeForTicks(1);
    }),
    CLEAR_FREEZE((v0) -> {
        v0.clearFreeze();
    }),
    FIRE_IGNITE(BaseFireBlock::fireIgnite),
    LAVA_IGNITE((v0) -> {
        v0.lavaIgnite();
    }),
    EXTINGUISH((v0) -> {
        v0.clearFire();
    });
    
    private final Consumer<Entity> effect;

    InsideBlockEffectType(final Consumer effect) {
        this.effect = effect;
    }

    public Consumer<Entity> effect() {
        return this.effect;
    }
}
