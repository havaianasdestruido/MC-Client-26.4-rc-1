package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/ScreenEffectRenderer.class */
public class ScreenEffectRenderer {
    private static final Identifier UNDERWATER_LOCATION = Identifier.withDefaultNamespace("textures/misc/underwater.png");
    private final GameRenderer gameRenderer;
    private final SpriteGetter sprites;

    public ScreenEffectRenderer(final GameRenderer gameRenderer, final SpriteGetter sprites) {
        this.gameRenderer = gameRenderer;
        this.sprites = sprites;
    }

    public void submit(final float partialTicks, final SubmitNodeCollector submitNodeCollector, final PlayerRenderState playerRenderState, final CameraRenderState cameraRenderState, final boolean hideGui) {
        PoseStack poseStack = new PoseStack();
        AvatarRenderState avatarRenderState = playerRenderState.avatarRenderState;
        if (!cameraRenderState.entityRenderState.isSleeping && playerRenderState.hasPlayer && avatarRenderState != null) {
            if (playerRenderState.blockOverlay != null) {
                submitBlockSprite(playerRenderState.blockOverlay.atlasLocation(), playerRenderState.blockOverlay.u0(), playerRenderState.blockOverlay.v0(), playerRenderState.blockOverlay.u1(), playerRenderState.blockOverlay.v1(), poseStack, submitNodeCollector, -15132391);
            }
            if (cameraRenderState.isFirstPerson && !avatarRenderState.isSpectator) {
                if (playerRenderState.waterOverlay != null) {
                    submitWater(playerRenderState.waterOverlay, poseStack, submitNodeCollector);
                }
                if (playerRenderState.isOnFire) {
                    TextureAtlasSprite fireSprite = this.sprites.get(ModelBakery.FIRE_1);
                    submitFire(poseStack, submitNodeCollector, fireSprite);
                }
            }
        }
        if (!hideGui) {
            renderItemActivationAnimation(playerRenderState, poseStack, partialTicks, submitNodeCollector);
        }
    }

    private void renderItemActivationAnimation(final PlayerRenderState playerRenderState, final PoseStack poseStack, final float partialTicks, final SubmitNodeCollector submitNodeCollector) {
        PlayerRenderState.ItemActivationRenderState itemActivation = playerRenderState.itemActivation;
        if (itemActivation == null) {
            return;
        }
        int tick = 40 - itemActivation.ticks;
        float scale = (tick + partialTicks) / 40.0f;
        float ts = scale * scale;
        float tc = scale * ts;
        float smoothScale = (((((10.25f * tc) * ts) - ((24.95f * ts) * ts)) + (25.5f * tc)) - (13.8f * ts)) + (4.0f * scale);
        float piScale = smoothScale * 3.1415927f;
        WindowRenderState windowState = this.gameRenderer.gameRenderState().windowRenderState;
        float aspectRatio = windowState.width / windowState.height;
        float offX = itemActivation.offX * 0.3f * aspectRatio;
        float offY = itemActivation.offY * 0.3f;
        poseStack.pushPose();
        poseStack.translate(offX * Mth.abs(Mth.sin(piScale * 2.0f)), offY * Mth.abs(Mth.sin(piScale * 2.0f)), (-10.0f) + (9.0f * Mth.sin(piScale)));
        poseStack.scale(0.8f, 0.8f, 0.8f);
        poseStack.rotateDegrees(Axis.YP, 900.0f * Mth.abs(Mth.sin(piScale)));
        poseStack.rotateDegrees(Axis.XP, 6.0f * Mth.cos(scale * 8.0f));
        poseStack.rotateDegrees(Axis.ZP, 6.0f * Mth.cos(scale * 8.0f));
        this.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
        itemActivation.itemState.submit(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static void submitBlockSprite(final Identifier atlasLocation, final float u0, final float v0, final float u1, final float v1, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int color) {
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect(atlasLocation), pose, builder -> {
            buildQuad(builder, pose.pose(), -1.0f, -1.0f, 1.0f, 1.0f, -0.5f, u1, v1, u0, v0, color);
        });
    }

    private static void submitWater(final PlayerRenderState.WaterOverlay waterOverlay, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect(UNDERWATER_LOCATION), pose, builder -> {
            buildQuad(builder, pose.pose(), -1.0f, -1.0f, 1.0f, 1.0f, -0.5f, waterOverlay.uOffset() + 4.0f, waterOverlay.vOffset() + 4.0f, waterOverlay.uOffset(), waterOverlay.vOffset(), waterOverlay.color());
        });
    }

    private static void submitFire(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final TextureAtlasSprite sprite) {
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.fireScreenEffect(sprite.atlasLocation()), basePose, builder -> {
            Matrix4f pose = new Matrix4f();
            pose.set(basePose.pose());
            pose.translate(0.24f, -0.3f, 0.0f);
            pose.rotateY(-0.17453292f);
            buildFireQuad(sprite, builder, pose);
            pose.set(basePose.pose());
            pose.translate(-0.24f, -0.3f, 0.0f);
            pose.rotateY(0.17453292f);
            buildFireQuad(sprite, builder, pose);
        });
    }

    private static void buildFireQuad(final TextureAtlasSprite sprite, final VertexConsumer builder, final Matrix4f pose) {
        buildSpriteQuad(builder, pose, sprite, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, -436207617);
    }

    private static void buildSpriteQuad(final VertexConsumer builder, final Matrix4f pose, final TextureAtlasSprite sprite, final float x0, final float y0, final float x1, final float y1, final float z, final int color) {
        buildQuad(builder, pose, x0, y0, x1, y1, z, sprite.getU1(), sprite.getV1(), sprite.getU0(), sprite.getV0(), color);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void buildQuad(final VertexConsumer builder, final Matrix4f pose, final float x0, final float y0, final float x1, final float y1, final float z, final float u0, final float v0, final float u1, final float v1, final int color) {
        builder.addVertex((Matrix4fc) pose, x0, y0, z).setUv(u0, v0).setColor(color);
        builder.addVertex((Matrix4fc) pose, x1, y0, z).setUv(u1, v0).setColor(color);
        builder.addVertex((Matrix4fc) pose, x1, y1, z).setUv(u1, v1).setColor(color);
        builder.addVertex((Matrix4fc) pose, x0, y1, z).setUv(u0, v1).setColor(color);
    }
}
