package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.BoggedModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.client.renderer.entity.state.BoggedRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.skeleton.Bogged;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/BoggedRenderer.class */
public class BoggedRenderer extends AbstractSkeletonRenderer<Bogged, BoggedRenderState> {
    private static final Identifier BOGGED_SKELETON_LOCATION = Identifier.withDefaultNamespace("textures/entity/skeleton/bogged.png");
    private static final Identifier BOGGED_OUTER_LAYER_LOCATION = Identifier.withDefaultNamespace("textures/entity/skeleton/bogged_overlay.png");

    public BoggedRenderer(final EntityRendererProvider.Context context) {
        super(context, ModelLayers.BOGGED_ARMOR, new BoggedModel(context.bakeLayer(ModelLayers.BOGGED)));
        addLayer(new SkeletonClothingLayer(this, context.getModelSet(), ModelLayers.BOGGED_OUTER_LAYER, BOGGED_OUTER_LAYER_LOCATION));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final BoggedRenderState state) {
        return BOGGED_SKELETON_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public BoggedRenderState createRenderState() {
        return new BoggedRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.AbstractSkeletonRenderer, net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Bogged entity, final BoggedRenderState state, final float partialTicks) {
        super.extractRenderState((BoggedRenderer) entity, (Bogged) state, partialTicks);
        state.isSheared = entity.isSheared();
    }
}
