package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.HumanoidArm;

/* loaded from: client (1).jar:net/minecraft/client/model/ArmedModel.class */
public interface ArmedModel<T extends EntityRenderState> {
    void translateToHand(final T state, final HumanoidArm arm, final PoseStack poseStack);
}
