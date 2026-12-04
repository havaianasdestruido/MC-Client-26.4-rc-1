package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.panda.PandaModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/PandaHoldsItemLayer.class */
public class PandaHoldsItemLayer extends RenderLayer<PandaRenderState, PandaModel> {
    public PandaHoldsItemLayer(final RenderLayerParent<PandaRenderState, PandaModel> renderer) {
        super(renderer);
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final PandaRenderState state, final float yRot, final float xRot) {
        ItemStackRenderState item = state.heldItem;
        if (item.isEmpty() || !state.isSitting || state.isScared) {
            return;
        }
        float z = -0.6f;
        float y = 1.4f;
        if (state.isEating) {
            z = (-0.6f) - ((0.2f * Mth.sin(state.ageInTicks * 0.6f)) + 0.2f);
            y = 1.4f - (0.09f * Mth.sin(state.ageInTicks * 0.6f));
        }
        poseStack.pushPose();
        poseStack.translate(0.1f, y, z);
        item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
