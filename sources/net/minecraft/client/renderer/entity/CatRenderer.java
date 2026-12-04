package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.model.animal.feline.AdultCatModel;
import net.minecraft.client.model.animal.feline.BabyCatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.feline.Cat;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/CatRenderer.class */
public class CatRenderer extends AgeableMobRenderer<Cat, CatRenderState, AbstractFelineModel<CatRenderState>> {
    public CatRenderer(final EntityRendererProvider.Context context) {
        super(context, new AdultCatModel(context.bakeLayer(ModelLayers.CAT)), new BabyCatModel(context.bakeLayer(ModelLayers.CAT_BABY)), 0.4f);
        addLayer(new CatCollarLayer(this, context.getModelSet()));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final CatRenderState state) {
        return state.texture;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public CatRenderState createRenderState() {
        return new CatRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Cat entity, final CatRenderState state, final float partialTicks) {
        super.extractRenderState((CatRenderer) entity, (Cat) state, partialTicks);
        state.texture = entity.getVariant().value().assetInfo(state.isBaby).texturePath();
        state.isCrouching = entity.isCrouching();
        state.isSprinting = entity.isSprinting();
        state.isSitting = entity.isInSittingPose();
        state.lieDownAmount = entity.getLieDownAmount(partialTicks);
        state.lieDownAmountTail = entity.getLieDownAmountTail(partialTicks);
        state.relaxStateOneAmount = entity.getRelaxStateOneAmount(partialTicks);
        state.isLyingOnTopOfSleepingPlayer = entity.isLyingOnTopOfSleepingPlayer();
        state.collarColor = entity.isTame() ? entity.getCollarColor() : null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final CatRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((CatRenderer) state, poseStack, bodyRot, entityScale);
        float lieDownAmount = state.lieDownAmount;
        if (lieDownAmount > 0.0f) {
            poseStack.translate(0.4f * lieDownAmount, 0.15f * lieDownAmount, 0.1f * lieDownAmount);
            poseStack.rotateDegrees(Axis.ZP, Mth.rotLerp(lieDownAmount, 0.0f, 90.0f));
            if (state.isLyingOnTopOfSleepingPlayer) {
                poseStack.translate(0.15f * lieDownAmount, 0.0f, 0.0f);
            }
        }
    }
}
