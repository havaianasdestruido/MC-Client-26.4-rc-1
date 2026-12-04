package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WitchRenderState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/WitchItemLayer.class */
public class WitchItemLayer extends CrossedArmsItemLayer<WitchRenderState, WitchModel> {
    public WitchItemLayer(final RenderLayerParent<WitchRenderState, WitchModel> renderer) {
        super(renderer);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer
    public void applyTranslation(final WitchRenderState state, final PoseStack poseStack) {
        if (state.isHoldingPotion) {
            ((WitchModel) getParentModel()).root().translateAndRotate(poseStack);
            ((WitchModel) getParentModel()).translateToHead(poseStack);
            ((WitchModel) getParentModel()).getNose().translateAndRotate(poseStack);
            poseStack.translate(0.0625f, 0.25f, 0.0f);
            poseStack.rotateDegrees(Axis.ZP, 180.0f);
            poseStack.rotateDegrees(Axis.XP, 140.0f);
            poseStack.rotateDegrees(Axis.ZP, 10.0f);
            poseStack.rotateDegrees(Axis.XP, 180.0f);
            return;
        }
        super.applyTranslation((WitchItemLayer) state, poseStack);
    }
}
