package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.creaking.CreakingModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.CreakingRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.creaking.Creaking;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/CreakingRenderer.class */
public class CreakingRenderer<T extends Creaking> extends MobRenderer<T, CreakingRenderState, CreakingModel> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/creaking/creaking.png");
    private static final Identifier EYES_TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/creaking/creaking_eyes.png");

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((CreakingRenderer<T>) ((Creaking) entity), (CreakingRenderState) state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((CreakingRenderer<T>) ((Creaking) entity), (CreakingRenderState) state, partialTicks);
    }

    public CreakingRenderer(final EntityRendererProvider.Context context) {
        super(context, new CreakingModel(context.bakeLayer(ModelLayers.CREAKING)), 0.6f);
        addLayer(new LivingEntityEmissiveLayer(this, renderState -> {
            return EYES_TEXTURE_LOCATION;
        }, state, ageInTicks -> {
            return state.eyesGlowing ? 1.0f : 0.0f;
        }, new CreakingModel(context.bakeLayer(ModelLayers.CREAKING_EYES)), RenderTypes::eyes, true));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final CreakingRenderState state) {
        return TEXTURE_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public CreakingRenderState createRenderState() {
        return new CreakingRenderState();
    }

    public void extractRenderState(final T entity, final CreakingRenderState state, final float partialTicks) {
        super.extractRenderState((CreakingRenderer<T>) entity, (T) state, partialTicks);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.invulnerabilityAnimationState.copyFrom(entity.invulnerabilityAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
        if (entity.isTearingDown()) {
            state.deathTime = 0.0f;
            state.hasRedOverlay = false;
            state.eyesGlowing = entity.hasGlowingEyes();
        } else {
            state.eyesGlowing = entity.isActive();
        }
        state.canMove = entity.canMove();
    }
}
