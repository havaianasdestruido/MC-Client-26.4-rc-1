package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.skeleton.Skeleton;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SkeletonRenderer.class */
public class SkeletonRenderer extends AbstractSkeletonRenderer<Skeleton, SkeletonRenderState> {
    private static final Identifier SKELETON_LOCATION = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");

    public SkeletonRenderer(final EntityRendererProvider.Context context) {
        super(context, ModelLayers.SKELETON, ModelLayers.SKELETON_ARMOR);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SkeletonRenderState state) {
        return SKELETON_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }
}
