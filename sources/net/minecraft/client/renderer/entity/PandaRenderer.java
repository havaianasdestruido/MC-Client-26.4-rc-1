package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.animal.panda.BabyPandaModel;
import net.minecraft.client.model.animal.panda.PandaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.panda.Panda;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/PandaRenderer.class */
public class PandaRenderer extends AgeableMobRenderer<Panda, PandaRenderState, PandaModel> {
    private static final Map<Panda.Gene, Identifier> TEXTURES = new EnumMap(Map.of(Panda.Gene.NORMAL, Identifier.withDefaultNamespace("textures/entity/panda/panda.png"), Panda.Gene.LAZY, Identifier.withDefaultNamespace("textures/entity/panda/panda_lazy.png"), Panda.Gene.WORRIED, Identifier.withDefaultNamespace("textures/entity/panda/panda_worried.png"), Panda.Gene.PLAYFUL, Identifier.withDefaultNamespace("textures/entity/panda/panda_playful.png"), Panda.Gene.BROWN, Identifier.withDefaultNamespace("textures/entity/panda/panda_brown.png"), Panda.Gene.WEAK, Identifier.withDefaultNamespace("textures/entity/panda/panda_weak.png"), Panda.Gene.AGGRESSIVE, Identifier.withDefaultNamespace("textures/entity/panda/panda_aggressive.png")));
    private static final Map<Panda.Gene, Identifier> BABY_TEXTURES = new EnumMap(Map.of(Panda.Gene.NORMAL, Identifier.withDefaultNamespace("textures/entity/panda/panda_baby.png"), Panda.Gene.LAZY, Identifier.withDefaultNamespace("textures/entity/panda/lazy_panda_baby.png"), Panda.Gene.WORRIED, Identifier.withDefaultNamespace("textures/entity/panda/worried_panda_baby.png"), Panda.Gene.PLAYFUL, Identifier.withDefaultNamespace("textures/entity/panda/playful_panda_baby.png"), Panda.Gene.BROWN, Identifier.withDefaultNamespace("textures/entity/panda/brown_panda_baby.png"), Panda.Gene.WEAK, Identifier.withDefaultNamespace("textures/entity/panda/weak_panda_baby.png"), Panda.Gene.AGGRESSIVE, Identifier.withDefaultNamespace("textures/entity/panda/aggressive_panda_baby.png")));

    public PandaRenderer(final EntityRendererProvider.Context context) {
        super(context, new PandaModel(context.bakeLayer(ModelLayers.PANDA)), new BabyPandaModel(context.bakeLayer(ModelLayers.PANDA_BABY)), 0.9f);
        addLayer(new PandaHoldsItemLayer(this));
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final PandaRenderState state) {
        Map<Panda.Gene, Identifier> textures = state.isBaby ? BABY_TEXTURES : TEXTURES;
        return textures.getOrDefault(state.variant, textures.get(Panda.Gene.NORMAL));
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public PandaRenderState createRenderState() {
        return new PandaRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Panda entity, final PandaRenderState state, final float partialTicks) {
        super.extractRenderState((PandaRenderer) entity, (Panda) state, partialTicks);
        HoldingEntityRenderState.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
        state.variant = entity.getVariant();
        state.isUnhappy = entity.getUnhappyCounter() > 0;
        state.isSneezing = entity.isSneezing();
        state.sneezeTime = entity.getSneezeCounter();
        state.isEating = entity.isEating();
        state.isScared = entity.isScared();
        state.isSitting = entity.isSitting();
        state.sitAmount = entity.getSitAmount(partialTicks);
        state.lieOnBackAmount = entity.getLieOnBackAmount(partialTicks);
        state.rollAmount = entity.isBaby() ? 0.0f : entity.getRollAmount(partialTicks);
        state.rollTime = entity.rollCounter > 0 ? entity.rollCounter + partialTicks : 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final PandaRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations((PandaRenderer) state, poseStack, bodyRot, entityScale);
        if (state.rollTime > 0.0f) {
            float rollTransitionTime = Mth.frac(state.rollTime);
            int rollPos = Mth.floor(state.rollTime);
            int nextRollPos = rollPos + 1;
            float y = state.isBaby ? 0.3f : 0.8f;
            if (rollPos < 8.0f) {
                float thisAngle = (90.0f * rollPos) / 7.0f;
                float nextAngle = (90.0f * nextRollPos) / 7.0f;
                float angle = getAngle(thisAngle, nextAngle, nextRollPos, rollTransitionTime, 8.0f);
                poseStack.translate(0.0f, (y + 0.2f) * (angle / 90.0f), 0.0f);
                poseStack.rotateDegrees(Axis.XP, -angle);
            } else if (rollPos < 16.0f) {
                float internalRollCounter = (rollPos - 8.0f) / 7.0f;
                float thisAngle2 = 90.0f + (90.0f * internalRollCounter);
                float nextAngle2 = 90.0f + ((90.0f * (nextRollPos - 8.0f)) / 7.0f);
                float angle2 = getAngle(thisAngle2, nextAngle2, nextRollPos, rollTransitionTime, 16.0f);
                poseStack.translate(0.0f, y + 0.2f + (((y - 0.2f) * (angle2 - 90.0f)) / 90.0f), 0.0f);
                poseStack.rotateDegrees(Axis.XP, -angle2);
            } else if (rollPos < 24.0f) {
                float internalRollCounter2 = (rollPos - 16.0f) / 7.0f;
                float thisAngle3 = 180.0f + (90.0f * internalRollCounter2);
                float nextAngle3 = 180.0f + ((90.0f * (nextRollPos - 16.0f)) / 7.0f);
                float angle3 = getAngle(thisAngle3, nextAngle3, nextRollPos, rollTransitionTime, 24.0f);
                poseStack.translate(0.0f, y + ((y * (270.0f - angle3)) / 90.0f), 0.0f);
                poseStack.rotateDegrees(Axis.XP, -angle3);
            } else if (rollPos < 32) {
                float internalRollCounter3 = (rollPos - 24.0f) / 7.0f;
                float thisAngle4 = 270.0f + (90.0f * internalRollCounter3);
                float nextAngle4 = 270.0f + ((90.0f * (nextRollPos - 24.0f)) / 7.0f);
                float angle4 = getAngle(thisAngle4, nextAngle4, nextRollPos, rollTransitionTime, 32.0f);
                poseStack.translate(0.0f, y * ((360.0f - angle4) / 90.0f), 0.0f);
                poseStack.rotateDegrees(Axis.XP, -angle4);
            }
        }
        float sitAmount = state.sitAmount;
        if (sitAmount > 0.0f) {
            poseStack.translate(0.0f, 0.8f * sitAmount, 0.0f);
            poseStack.rotateDegrees(Axis.XP, Mth.lerp(sitAmount, state.xRot, state.xRot + 90.0f));
            poseStack.translate(0.0f, (-1.0f) * sitAmount, 0.0f);
            if (state.isScared) {
                float shakeRot = (float) (Math.cos(state.ageInTicks * 1.25f) * 3.141592653589793d * 0.05000000074505806d);
                poseStack.rotateDegrees(Axis.YP, shakeRot);
                if (state.isBaby) {
                    poseStack.translate(0.0f, 0.8f, 0.55f);
                }
            }
        }
        float lieOnBackAmount = state.lieOnBackAmount;
        if (lieOnBackAmount > 0.0f) {
            poseStack.translate(0.0f, (state.isBaby ? 0.5f : 1.3f) * lieOnBackAmount, 0.0f);
            poseStack.rotateDegrees(Axis.XP, Mth.lerp(lieOnBackAmount, state.xRot, state.xRot + 180.0f));
        }
    }

    private float getAngle(final float thisAngle, final float nextAngle, final int nextRollPos, final float rollTransitionTime, final float threshold) {
        if (nextRollPos < threshold) {
            return Mth.lerp(rollTransitionTime, thisAngle, nextAngle);
        }
        return thisAngle;
    }
}
