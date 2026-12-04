package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractBoatRenderer.class */
public abstract class AbstractBoatRenderer extends EntityRenderer<AbstractBoat, BoatRenderState> {
    protected final Identifier texture;

    protected abstract EntityModel<BoatRenderState> model();

    public AbstractBoatRenderer(final EntityRendererProvider.Context context, final Identifier texture) {
        super(context);
        this.texture = texture;
        this.shadowRadius = 0.8f;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final BoatRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.375f, 0.0f);
        poseStack.rotateDegrees(Axis.YP, 180.0f - state.yRot);
        float hurt = state.hurtTime;
        if (hurt > 0.0f) {
            poseStack.rotateDegrees(Axis.XP, (((Mth.sin(hurt) * hurt) * state.damageTime) / 10.0f) * state.hurtDir);
        }
        if (!state.isUnderWater && !Mth.equal(state.bubbleAngle, 0.0f)) {
            poseStack.rotate(new Quaternionf().setAngleAxis(state.bubbleAngle * 0.017453292f, 1.0f, 0.0f, 1.0f));
        }
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.rotateDegrees(Axis.YP, 90.0f);
        submitNodeCollector.submitModel(model(), (EntityModel<BoatRenderState>) state, poseStack, this.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        submitTypeAdditions(state, poseStack, submitNodeCollector, state.lightCoords);
        poseStack.popPose();
        super.submit((AbstractBoatRenderer) state, poseStack, submitNodeCollector, camera);
    }

    protected void submitTypeAdditions(final BoatRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public BoatRenderState createRenderState() {
        return new BoatRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final AbstractBoat entity, final BoatRenderState state, final float partialTicks) {
        super.extractRenderState((AbstractBoatRenderer) entity, (AbstractBoat) state, partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        state.hurtTime = entity.getHurtTime() - partialTicks;
        state.hurtDir = entity.getHurtDir();
        state.damageTime = Math.max(entity.getDamage() - partialTicks, 0.0f);
        state.bubbleAngle = entity.getBubbleAngle(partialTicks);
        state.isUnderWater = entity.isUnderWater();
        state.rowingTimeLeft = entity.getRowingTime(0, partialTicks);
        state.rowingTimeRight = entity.getRowingTime(1, partialTicks);
    }
}
