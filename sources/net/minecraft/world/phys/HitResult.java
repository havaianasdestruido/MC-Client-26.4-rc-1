package net.minecraft.world.phys;

import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/world/phys/HitResult.class */
public abstract class HitResult {
    protected final Vec3 location;

    /* loaded from: client (1).jar:net/minecraft/world/phys/HitResult$Type.class */
    public enum Type {
        MISS,
        BLOCK,
        ENTITY
    }

    public abstract Type getType();

    /* JADX INFO: Access modifiers changed from: protected */
    public HitResult(final Vec3 location) {
        this.location = location;
    }

    public double distanceTo(final Entity entity) {
        double xd = this.location.x - entity.getX();
        double yd = this.location.y - entity.getY();
        double zd = this.location.z - entity.getZ();
        return (xd * xd) + (yd * yd) + (zd * zd);
    }

    public Vec3 getLocation() {
        return this.location;
    }
}
