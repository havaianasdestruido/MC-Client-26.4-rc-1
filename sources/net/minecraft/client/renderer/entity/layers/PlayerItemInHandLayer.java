package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/PlayerItemInHandLayer.class */
public class PlayerItemInHandLayer<S extends AvatarRenderState, M extends EntityModel<S> & ArmedModel<S> & HeadedModel> extends ItemInHandLayer<S, M> {
    private static final float X_ROT_MIN = -0.5235988f;
    private static final float X_ROT_MAX = 1.5707964f;

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.layers.ItemInHandLayer
    public /* bridge */ /* synthetic */ void submitArmWithItem(final ArmedEntityRenderState state, final ItemStackRenderState item, final ItemStack itemStack, final HumanoidArm arm, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        submitArmWithItem((PlayerItemInHandLayer<S, M>) ((AvatarRenderState) state), item, itemStack, arm, poseStack, submitNodeCollector, lightCoords);
    }

    public PlayerItemInHandLayer(final RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    protected void submitArmWithItem(final S state, final ItemStackRenderState item, final ItemStack itemStack, final HumanoidArm arm, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        if (item.isEmpty()) {
            return;
        }
        if (state.isUsingItem && state.useItemHand.asArm(state.mainArm) == arm && state.swingAnimation < 1.0E-5f && !state.heldOnHead.isEmpty()) {
            renderItemHeldToEye(state, arm, poseStack, submitNodeCollector, lightCoords);
        } else {
            super.submitArmWithItem((PlayerItemInHandLayer<S, M>) state, item, itemStack, arm, poseStack, submitNodeCollector, lightCoords);
        }
    }

    /* JADX WARN: Type inference failed for: r0v2, types: [net.minecraft.client.model.EntityModel] */
    private void renderItemHeldToEye(final S state, final HumanoidArm arm, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        poseStack.pushPose();
        getParentModel().root().translateAndRotate(poseStack);
        ModelPart head = ((HeadedModel) getParentModel()).getHead();
        float previousXRot = head.xRot;
        head.xRot = Math.clamp(head.xRot, X_ROT_MIN, 1.5707964f);
        head.translateAndRotate(poseStack);
        head.xRot = previousXRot;
        CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
        boolean isLeftHand = arm == HumanoidArm.LEFT;
        poseStack.translate((isLeftHand ? -2.5f : 2.5f) / 16.0f, -0.0625f, 0.0f);
        state.heldOnHead.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
