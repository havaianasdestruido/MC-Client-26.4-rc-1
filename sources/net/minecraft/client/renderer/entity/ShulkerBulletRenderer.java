package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.ShulkerBulletModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.ShulkerBullet;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ShulkerBulletRenderer.class */
public class ShulkerBulletRenderer extends EntityRenderer<ShulkerBullet, ShulkerBulletRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/shulker/spark.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(TEXTURE_LOCATION);
    private final ShulkerBulletModel model;

    public ShulkerBulletRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.model = new ShulkerBulletModel(context.bakeLayer(ModelLayers.SHULKER_BULLET));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public int getBlockLightLevel(final ShulkerBullet entity, final BlockPos blockPos) {
        return 15;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final ShulkerBulletRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        float tc = state.ageInTicks;
        poseStack.translate(0.0f, 0.15f, 0.0f);
        poseStack.rotateDegrees(Axis.YP, Mth.sin(tc * 0.1f) * 180.0f);
        poseStack.rotateDegrees(Axis.XP, Mth.cos(tc * 0.1f) * 180.0f);
        poseStack.rotateDegrees(Axis.ZP, Mth.sin(tc * 0.15f) * 360.0f);
        poseStack.scale(-0.5f, -0.5f, 0.5f);
        submitNodeCollector.submitModel((Model<? super ShulkerBulletModel>) this.model, (ShulkerBulletModel) state, poseStack, TEXTURE_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.scale(1.5f, 1.5f, 1.5f);
        submitNodeCollector.order(1).submitModel((Model<? super ShulkerBulletModel>) this.model, (ShulkerBulletModel) state, poseStack, RENDER_TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY, 654311423, (UvMapping) null, state.outlineColor);
        poseStack.popPose();
        super.submit((ShulkerBulletRenderer) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ShulkerBulletRenderState createRenderState() {
        return new ShulkerBulletRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final ShulkerBullet entity, final ShulkerBulletRenderState state, final float partialTicks) {
        super.extractRenderState((ShulkerBulletRenderer) entity, (ShulkerBullet) state, partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        state.xRot = entity.getXRot(partialTicks);
    }
}
