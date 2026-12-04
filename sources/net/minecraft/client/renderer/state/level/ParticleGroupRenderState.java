package net.minecraft.client.renderer.state.level;

import net.minecraft.client.renderer.SubmitNodeCollector;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/ParticleGroupRenderState.class */
public interface ParticleGroupRenderState {
    void submit(SubmitNodeCollector submitNodeCollector, final CameraRenderState camera);

    default void clear() {
    }
}
