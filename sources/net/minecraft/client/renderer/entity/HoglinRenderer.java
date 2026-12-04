package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/HoglinRenderer.class */
public class HoglinRenderer extends AbstractHoglinRenderer<Hoglin> {
    private static final Identifier HOGLIN_LOCATION = Identifier.withDefaultNamespace("textures/entity/hoglin/hoglin.png");
    private static final Identifier BABY_HOGLIN_LOCATION = Identifier.withDefaultNamespace("textures/entity/hoglin/hoglin_baby.png");

    public HoglinRenderer(final EntityRendererProvider.Context context) {
        super(context, ModelLayers.HOGLIN, ModelLayers.HOGLIN_BABY, 0.7f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final HoglinRenderState state) {
        return state.isBaby ? BABY_HOGLIN_LOCATION : HOGLIN_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.AbstractHoglinRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Hoglin entity, final HoglinRenderState state, final float partialTicks) {
        super.extractRenderState((HoglinRenderer) entity, state, partialTicks);
        state.isConverting = entity.isConverting();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public boolean isShaking(final HoglinRenderState state) {
        return super.isShaking((HoglinRenderer) state) || state.isConverting;
    }
}
