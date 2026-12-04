package net.minecraft.world.phys;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;

/* loaded from: client (1).jar:net/minecraft/world/phys/EntityHitResult.class */
public class EntityHitResult extends HitResult {
    private final Entity entity;

    public EntityHitResult(final Entity entity) {
        this(entity, entity.position());
    }

    public EntityHitResult(final Entity entity, final Vec3 location) {
        super(location);
        this.entity = entity;
    }

    public Entity getEntity() {
        return this.entity;
    }

    @Override // net.minecraft.world.phys.HitResult
    public HitResult.Type getType() {
        return HitResult.Type.ENTITY;
    }
}
