package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;

/* loaded from: client (1).jar:net/minecraft/client/model/HeadedModel.class */
public interface HeadedModel {
    ModelPart getHead();

    default float getCustomHeadLayerScale() {
        return 1.0f;
    }

    default void translateToHead(final PoseStack poseStack) {
        getHead().translateAndRotate(poseStack);
    }
}
