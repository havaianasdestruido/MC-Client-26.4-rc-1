package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.warden.WardenModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.WardenRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.warden.Warden;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/WardenRenderer.class */
public class WardenRenderer extends MobRenderer<Warden, WardenRenderState, WardenModel> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/warden/warden.png");
    private static final Identifier BIOLUMINESCENT_LAYER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/warden/warden_bioluminescent_layer.png");
    private static final Identifier HEART_TEXTURE = Identifier.withDefaultNamespace("textures/entity/warden/warden_heart.png");
    private static final Identifier PULSATING_SPOTS_TEXTURE_1 = Identifier.withDefaultNamespace("textures/entity/warden/warden_pulsating_spots_1.png");
    private static final Identifier PULSATING_SPOTS_TEXTURE_2 = Identifier.withDefaultNamespace("textures/entity/warden/warden_pulsating_spots_2.png");

    public WardenRenderer(final EntityRendererProvider.Context context) {
        super(context, new WardenModel(context.bakeLayer(ModelLayers.WARDEN)), 0.9f);
        WardenModel bioluminescentModel = new WardenModel(context.bakeLayer(ModelLayers.WARDEN_BIOLUMINESCENT));
        WardenModel pulsatingSpotsModel = new WardenModel(context.bakeLayer(ModelLayers.WARDEN_PULSATING_SPOTS));
        WardenModel tendrilsModel = new WardenModel(context.bakeLayer(ModelLayers.WARDEN_TENDRILS));
        WardenModel heartModel = new WardenModel(context.bakeLayer(ModelLayers.WARDEN_HEART));
        addLayer(new LivingEntityEmissiveLayer(this, renderState -> {
            return BIOLUMINESCENT_LAYER_TEXTURE;
        }, warden, ageInTicks -> {
            return 1.0f;
        }, bioluminescentModel, RenderTypes::entityTranslucentEmissive, false));
        addLayer(new LivingEntityEmissiveLayer(this, renderState2 -> {
            return PULSATING_SPOTS_TEXTURE_1;
        }, warden2, ageInTicks2 -> {
            return Math.max(0.0f, Mth.cos(ageInTicks2 * 0.045f) * 0.25f);
        }, pulsatingSpotsModel, RenderTypes::entityTranslucentEmissive, false));
        addLayer(new LivingEntityEmissiveLayer(this, renderState3 -> {
            return PULSATING_SPOTS_TEXTURE_2;
        }, warden3, ageInTicks3 -> {
            return Math.max(0.0f, Mth.cos((ageInTicks3 * 0.045f) + 3.1415927f) * 0.25f);
        }, pulsatingSpotsModel, RenderTypes::entityTranslucentEmissive, false));
        addLayer(new LivingEntityEmissiveLayer(this, renderState4 -> {
            return TEXTURE;
        }, warden4, ageInTicks4 -> {
            return warden4.tendrilAnimation;
        }, tendrilsModel, RenderTypes::entityTranslucentEmissive, false));
        addLayer(new LivingEntityEmissiveLayer(this, renderState5 -> {
            return HEART_TEXTURE;
        }, warden5, ageInTicks5 -> {
            return warden5.heartAnimation;
        }, heartModel, RenderTypes::entityTranslucentEmissive, false));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final WardenRenderState state) {
        return TEXTURE;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public WardenRenderState createRenderState() {
        return new WardenRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Warden entity, final WardenRenderState state, final float partialTicks) {
        super.extractRenderState((WardenRenderer) entity, (Warden) state, partialTicks);
        state.tendrilAnimation = entity.getTendrilAnimation(partialTicks);
        state.heartAnimation = entity.getHeartAnimation(partialTicks);
        state.roarAnimationState.copyFrom(entity.roarAnimationState);
        state.sniffAnimationState.copyFrom(entity.sniffAnimationState);
        state.emergeAnimationState.copyFrom(entity.emergeAnimationState);
        state.diggingAnimationState.copyFrom(entity.diggingAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.sonicBoomAnimationState.copyFrom(entity.sonicBoomAnimationState);
    }
}
