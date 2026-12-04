package net.minecraft.world.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/EntityAttachment.class */
public enum EntityAttachment {
    PASSENGER(Fallback.AT_HEIGHT),
    VEHICLE(Fallback.AT_FEET),
    NAME_TAG(Fallback.AT_HEIGHT),
    WARDEN_CHEST(Fallback.AT_CENTER);
    
    private final Fallback fallback;

    /* loaded from: client (1).jar:net/minecraft/world/entity/EntityAttachment$Fallback.class */
    public interface Fallback {
        public static final List<Vec3> ZERO = List.of(Vec3.ZERO);
        public static final Fallback AT_FEET = width, height -> {
            return ZERO;
        };
        public static final Fallback AT_HEIGHT = width, height -> {
            return List.of(new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, height, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        };
        public static final Fallback AT_CENTER = width, height -> {
            return List.of(new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, height / 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        };

        List<Vec3> create(float width, float height);
    }

    EntityAttachment(final Fallback fallback) {
        this.fallback = fallback;
    }

    public List<Vec3> createFallbackPoints(final float width, final float height) {
        return this.fallback.create(width, height);
    }
}
