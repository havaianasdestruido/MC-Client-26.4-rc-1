package net.minecraft.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/renderer/LevelTargetBundle.class */
public class LevelTargetBundle implements PostChain.TargetBundle {
    public static final Identifier MAIN_TARGET_ID = PostChain.MAIN_TARGET_ID;
    public static final Identifier ENTITY_OUTLINE_TARGET_ID = Identifier.withDefaultNamespace("entity_outline");
    public static final Set<Identifier> MAIN_TARGETS = Set.of(MAIN_TARGET_ID);
    public static final Set<Identifier> OUTLINE_TARGETS = Set.of(MAIN_TARGET_ID, ENTITY_OUTLINE_TARGET_ID);
    public ResourceHandle<RenderTarget> main = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> sky = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> clouds = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> alwaysOnTopDepth = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> depthBounds = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> depthBoundsCulled = ResourceHandle.invalid();
    public final List<ResourceHandle<RenderTarget>> transmittance = new ArrayList();
    public ResourceHandle<RenderTarget> accumulate = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> waterMask = ResourceHandle.invalid();
    public ResourceHandle<RenderTarget> entityOutline;

    public LevelTargetBundle() {
        for (int i = 0; i < 2; i++) {
            this.transmittance.add(ResourceHandle.invalid());
        }
    }

    @Override // net.minecraft.client.renderer.PostChain.TargetBundle
    public void replace(final Identifier id, final ResourceHandle<RenderTarget> handle) {
        if (id.equals(MAIN_TARGET_ID)) {
            this.main = handle;
        } else if (id.equals(ENTITY_OUTLINE_TARGET_ID)) {
            this.entityOutline = handle;
        } else {
            throw new IllegalArgumentException("No target with id " + String.valueOf(id));
        }
    }

    @Override // net.minecraft.client.renderer.PostChain.TargetBundle
    public ResourceHandle<RenderTarget> get(final Identifier id) {
        if (id.equals(MAIN_TARGET_ID)) {
            return this.main;
        }
        if (id.equals(ENTITY_OUTLINE_TARGET_ID)) {
            return this.entityOutline;
        }
        return null;
    }

    public void clear() {
        this.main = ResourceHandle.invalid();
        this.sky = ResourceHandle.invalid();
        this.clouds = ResourceHandle.invalid();
        this.entityOutline = null;
    }
}
