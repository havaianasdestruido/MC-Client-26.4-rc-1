package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.skeleton.Parched;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ParchedRenderer.class */
public class ParchedRenderer extends AbstractSkeletonRenderer<Parched, SkeletonRenderState> {
    private static final Identifier PARCHED_SKELETON_LOCATION = Identifier.withDefaultNamespace("textures/entity/skeleton/parched.png");

    public ParchedRenderer(final EntityRendererProvider.Context context) {
        super(context, ModelLayers.PARCHED, ModelLayers.PARCHED_ARMOR);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SkeletonRenderState state) {
        return PARCHED_SKELETON_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }
}
