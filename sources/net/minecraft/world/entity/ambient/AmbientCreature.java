package net.minecraft.world.entity.ambient;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/ambient/AmbientCreature.class */
public abstract class AmbientCreature extends Mob {
    /* JADX INFO: Access modifiers changed from: protected */
    public AmbientCreature(final EntityType<? extends AmbientCreature> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return false;
    }
}
