package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ambient.BatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ambient.Bat;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/BatRenderer.class */
public class BatRenderer extends MobRenderer<Bat, BatRenderState, BatModel> {
    private static final Identifier BAT_LOCATION = Identifier.withDefaultNamespace("textures/entity/bat/bat.png");

    public BatRenderer(final EntityRendererProvider.Context context) {
        super(context, new BatModel(context.bakeLayer(ModelLayers.BAT)), 0.25f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final BatRenderState state) {
        return BAT_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public BatRenderState createRenderState() {
        return new BatRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Bat entity, final BatRenderState state, final float partialTicks) {
        super.extractRenderState((BatRenderer) entity, (Bat) state, partialTicks);
        state.isResting = entity.isResting();
        state.flyAnimationState.copyFrom(entity.flyAnimationState);
        state.restAnimationState.copyFrom(entity.restAnimationState);
    }
}
