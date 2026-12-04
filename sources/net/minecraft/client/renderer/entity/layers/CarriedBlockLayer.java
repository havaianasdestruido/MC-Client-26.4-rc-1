package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/CarriedBlockLayer.class */
public class CarriedBlockLayer extends RenderLayer<EndermanRenderState, EndermanModel<EndermanRenderState>> {
    public CarriedBlockLayer(final RenderLayerParent<EndermanRenderState, EndermanModel<EndermanRenderState>> renderer) {
        super(renderer);
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final EndermanRenderState state, final float yRot, final float xRot) {
        BlockModelRenderState carriedBlock = state.carriedBlock;
        if (carriedBlock.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.6875f, -0.75f);
        poseStack.rotateDegrees(Axis.XP, 20.0f);
        poseStack.rotateDegrees(Axis.YP, 45.0f);
        poseStack.translate(0.25f, 0.1875f, 0.25f);
        poseStack.scale(-0.5f, -0.5f, 0.5f);
        poseStack.rotateDegrees(Axis.YP, 90.0f);
        carriedBlock.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
