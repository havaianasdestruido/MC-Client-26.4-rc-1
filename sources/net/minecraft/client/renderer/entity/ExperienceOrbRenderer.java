package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ExperienceOrbRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ExperienceOrbRenderer.class */
public class ExperienceOrbRenderer extends EntityRenderer<ExperienceOrb, ExperienceOrbRenderState> {
    private static final Identifier EXPERIENCE_ORB_LOCATION = Identifier.withDefaultNamespace("textures/entity/experience/experience_orb.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(EXPERIENCE_ORB_LOCATION);

    public ExperienceOrbRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15f;
        this.shadowStrength = 0.75f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public int getBlockLightLevel(final ExperienceOrb entity, final BlockPos blockPos) {
        return Math.clamp(super.getBlockLightLevel((ExperienceOrbRenderer) entity, blockPos) + 7, 0, 15);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final ExperienceOrbRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        int icon = state.icon;
        float u0 = (((icon % 4) * 16) + 0) / 64.0f;
        float u1 = (((icon % 4) * 16) + 16) / 64.0f;
        float v0 = (((icon / 4) * 16) + 0) / 64.0f;
        float v1 = (((icon / 4) * 16) + 16) / 64.0f;
        float rr = state.ageInTicks / 2.0f;
        int rc = (int) ((Mth.sin(rr + 0.0f) + 1.0f) * 0.5f * 255.0f);
        int bc = (int) ((Mth.sin(rr + 4.1887903f) + 1.0f) * 0.1f * 255.0f);
        poseStack.translate(0.0f, 0.1f, 0.0f);
        poseStack.rotate(camera.orientation);
        poseStack.scale(0.3f, 0.3f, 0.3f);
        submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, pose, buffer -> {
            vertex(buffer, pose, -0.5f, -0.25f, rc, 255, bc, u0, v1, state.lightCoords);
            vertex(buffer, pose, 0.5f, -0.25f, rc, 255, bc, u1, v1, state.lightCoords);
            vertex(buffer, pose, 0.5f, 0.75f, rc, 255, bc, u1, v0, state.lightCoords);
            vertex(buffer, pose, -0.5f, 0.75f, rc, 255, bc, u0, v0, state.lightCoords);
        });
        poseStack.popPose();
        super.submit((ExperienceOrbRenderer) state, poseStack, submitNodeCollector, camera);
    }

    private static void vertex(final VertexConsumer buffer, final PoseStack.Pose pose, final float x, final float y, final int r, final int g, final int b, final float u, final float v, final int lightCoords) {
        buffer.addVertex(pose, x, y, 0.0f).setColor(r, g, b, 128).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ExperienceOrbRenderState createRenderState() {
        return new ExperienceOrbRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final ExperienceOrb entity, final ExperienceOrbRenderState state, final float partialTicks) {
        super.extractRenderState((ExperienceOrbRenderer) entity, (ExperienceOrb) state, partialTicks);
        state.icon = entity.getIcon();
    }
}
