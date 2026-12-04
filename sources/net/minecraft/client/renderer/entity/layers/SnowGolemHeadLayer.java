package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.golem.SnowGolemModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.SnowGolemRenderState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/SnowGolemHeadLayer.class */
public class SnowGolemHeadLayer extends RenderLayer<SnowGolemRenderState, SnowGolemModel> {
    public SnowGolemHeadLayer(final RenderLayerParent<SnowGolemRenderState, SnowGolemModel> renderer) {
        super(renderer);
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final SnowGolemRenderState state, final float yRot, final float xRot) {
        if (state.headBlock.isEmpty()) {
            return;
        }
        if (state.isInvisible && !state.appearsGlowing()) {
            return;
        }
        poseStack.pushPose();
        getParentModel().getHead().translateAndRotate(poseStack);
        poseStack.translate(0.0f, -0.34375f, 0.0f);
        poseStack.rotateDegrees(Axis.YP, 180.0f);
        poseStack.scale(0.625f, -0.625f, -0.625f);
        int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0f);
        poseStack.translate(-0.5f, -0.5f, -0.5f);
        if (state.appearsGlowing() && state.isInvisible) {
            state.headBlock.submitOnlyOutline(poseStack, submitNodeCollector, lightCoords, overlayCoords, state.outlineColor);
        } else {
            state.headBlock.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, state.outlineColor);
        }
        poseStack.popPose();
    }
}
