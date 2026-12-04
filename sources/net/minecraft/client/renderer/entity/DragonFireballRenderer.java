package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/DragonFireballRenderer.class */
public class DragonFireballRenderer extends EntityRenderer<DragonFireball, EntityRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_fireball.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE_LOCATION);

    public DragonFireballRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public int getBlockLightLevel(final DragonFireball entity, final BlockPos blockPos) {
        return 15;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(2.0f, 2.0f, 2.0f);
        poseStack.rotate(camera.orientation);
        submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, pose, buffer -> {
            buildQuad(state, pose, buffer, -1);
        });
        if (state.outlineColor != 0 && RENDER_TYPE.outline().isPresent()) {
            submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE.outline().get(), pose2, buffer2 -> {
                buildQuad(state, pose2, buffer2, state.outlineColor);
            });
        }
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void buildQuad(final EntityRenderState state, final PoseStack.Pose pose, final VertexConsumer buffer, final int color) {
        vertex(buffer, pose, state.lightCoords, 0.0f, 0, 0, 1, color);
        vertex(buffer, pose, state.lightCoords, 1.0f, 0, 1, 1, color);
        vertex(buffer, pose, state.lightCoords, 1.0f, 1, 1, 0, color);
        vertex(buffer, pose, state.lightCoords, 0.0f, 1, 0, 0, color);
    }

    private static void vertex(final VertexConsumer builder, final PoseStack.Pose pose, final int lightCoords, final float x, final int y, final int u, final int v, final int color) {
        builder.addVertex(pose, x - 0.5f, y - 0.25f, 0.0f).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
