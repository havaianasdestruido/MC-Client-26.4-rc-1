package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.animal.frog.FrogModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FrogRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.frog.Frog;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/FrogRenderer.class */
public class FrogRenderer extends MobRenderer<Frog, FrogRenderState, FrogModel> {
    public FrogRenderer(final EntityRendererProvider.Context context) {
        super(context, new FrogModel(context.bakeLayer(ModelLayers.FROG)), 0.3f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final FrogRenderState state) {
        return state.texture;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public FrogRenderState createRenderState() {
        return new FrogRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Frog entity, final FrogRenderState state, final float partialTicks) {
        super.extractRenderState((FrogRenderer) entity, (Frog) state, partialTicks);
        state.isSwimming = entity.isInWater();
        state.jumpAnimationState.copyFrom(entity.jumpAnimationState);
        state.croakAnimationState.copyFrom(entity.croakAnimationState);
        state.tongueAnimationState.copyFrom(entity.tongueAnimationState);
        state.swimIdleAnimationState.copyFrom(entity.swimIdleAnimationState);
        state.texture = entity.getVariant().value().assetInfo().texturePath();
    }
}
