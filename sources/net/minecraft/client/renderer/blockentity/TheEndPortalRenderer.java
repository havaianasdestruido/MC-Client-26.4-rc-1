package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.EndPortalRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/TheEndPortalRenderer.class */
public class TheEndPortalRenderer extends AbstractEndPortalRenderer<TheEndPortalBlockEntity, EndPortalRenderState> {
    private static final float TOP = 0.75f;
    private static final float BOTTOM = 0.375f;
    public static final Transformation TRANSFORMATION = new Transformation(new Vector3f(0.0f, (float) BOTTOM, 0.0f), null, new Vector3f(1.0f, (float) BOTTOM, 1.0f), null);

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public EndPortalRenderState createRenderState() {
        return new EndPortalRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final EndPortalRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(TRANSFORMATION);
        submitCube(state.facesToShow, RenderTypes.endPortal(), poseStack, submitNodeCollector);
        poseStack.popPose();
    }
}
