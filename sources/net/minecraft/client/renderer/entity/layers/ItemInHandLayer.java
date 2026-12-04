package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/ItemInHandLayer.class */
public class ItemInHandLayer<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel<S>> extends RenderLayer<S, M> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public /* bridge */ /* synthetic */ void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final EntityRenderState state, final float yRot, final float xRot) {
        submit(poseStack, submitNodeCollector, lightCoords, (int) ((ArmedEntityRenderState) state), yRot, xRot);
    }

    public ItemInHandLayer(final RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final S state, final float yRot, final float xRot) {
        submitArmWithItem(state, state.rightHandItemState, state.rightHandItemStack, HumanoidArm.RIGHT, poseStack, submitNodeCollector, lightCoords);
        submitArmWithItem(state, state.leftHandItemState, state.leftHandItemStack, HumanoidArm.LEFT, poseStack, submitNodeCollector, lightCoords);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void submitArmWithItem(final S state, final ItemStackRenderState item, final ItemStack itemStack, final HumanoidArm arm, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        if (item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        ((ArmedModel) getParentModel()).translateToHand(state, arm, poseStack);
        poseStack.rotateDegrees(Axis.XP, -90.0f);
        poseStack.rotateDegrees(Axis.YP, 180.0f);
        boolean isLeftHand = arm == HumanoidArm.LEFT;
        float offsetX = useBabyOffset(state) ? 0.0f : 1.0f;
        float offsetY = useBabyOffset(state) ? 1.0f : 2.0f;
        float offsetZ = useBabyOffset(state) ? -4.5f : -10.0f;
        poseStack.translate(((isLeftHand ? -1 : 1) * offsetX) / 16.0f, offsetY / 16.0f, offsetZ / 16.0f);
        if (state.currentSwing != null && state.currentSwing.hand().asArm(state.mainArm) == arm && state.currentSwing.animation().type() == SwingAnimationType.STAB) {
            SpearAnimations.thirdPersonAttackItem(state, poseStack);
        }
        float ticksUsingItem = state.ticksUsingItem(arm);
        if (ticksUsingItem != 0.0f) {
            (arm == HumanoidArm.RIGHT ? state.rightArmPose : state.leftArmPose).animateUseItem(state, poseStack, ticksUsingItem, arm, itemStack);
        }
        item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }

    private boolean useBabyOffset(final S state) {
        return state.isBaby && state.entityType != EntityTypes.ARMOR_STAND;
    }
}
