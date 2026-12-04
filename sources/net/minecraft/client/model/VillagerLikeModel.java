package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/VillagerLikeModel.class */
public interface VillagerLikeModel<T extends EntityRenderState> {
    void translateToArms(final T state, PoseStack outputPoseStack);
}
