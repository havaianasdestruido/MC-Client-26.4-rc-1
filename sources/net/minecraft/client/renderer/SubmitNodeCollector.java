package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/* loaded from: client (1).jar:net/minecraft/client/renderer/SubmitNodeCollector.class */
public interface SubmitNodeCollector extends OrderedSubmitNodeCollector {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer.class */
    public interface CustomGeometryRenderer {
        void render(PoseStack.Pose pose, VertexConsumer buffer);
    }

    OrderedSubmitNodeCollector order(int order);
}
