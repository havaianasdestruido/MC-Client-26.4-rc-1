package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/FogEnvironment.class */
public abstract class FogEnvironment {
    private static final Vector3fc WHITE = ARGB.vector3fFromRGB24(-1);

    public abstract void setupFog(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker deltaTracker);

    public abstract boolean isApplicable(FogType fogType, Entity entity);

    public boolean providesColor() {
        return true;
    }

    public Vector3fc getBaseColor(final ClientLevel level, final Camera camera, final int renderDistance, final float partialTicks) {
        return WHITE;
    }

    public boolean modifiesDarkness() {
        return false;
    }

    public float getModifiedDarkness(final LivingEntity entity, final float darkness, final float partialTickTime) {
        return darkness;
    }
}
