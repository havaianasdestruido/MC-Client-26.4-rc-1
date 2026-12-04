package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/NoopRenderer.class */
public class NoopRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
    public NoopRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
