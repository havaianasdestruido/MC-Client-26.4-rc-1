package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.effects.EvokerFangsModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.EvokerFangs;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EvokerFangsRenderer.class */
public class EvokerFangsRenderer extends EntityRenderer<EvokerFangs, EvokerFangsRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/illager/evoker_fangs.png");
    private final EvokerFangsModel model;

    public EvokerFangsRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.model = new EvokerFangsModel(context.bakeLayer(ModelLayers.EVOKER_FANGS));
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final EvokerFangsRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        float biteProgress = state.biteProgress;
        if (biteProgress == 0.0f) {
            return;
        }
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 90.0f - state.yRot);
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.translate(0.0f, -1.501f, 0.0f);
        submitNodeCollector.submitModel((Model<? super EvokerFangsModel>) this.model, (EvokerFangsModel) state, poseStack, TEXTURE_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit((EvokerFangsRenderer) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EvokerFangsRenderState createRenderState() {
        return new EvokerFangsRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final EvokerFangs entity, final EvokerFangsRenderState state, final float partialTicks) {
        super.extractRenderState((EvokerFangsRenderer) entity, (EvokerFangs) state, partialTicks);
        state.yRot = entity.getYRot();
        state.biteProgress = entity.getAnimationProgress(partialTicks);
    }
}
