package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EndCrystalRenderer.class */
public class EndCrystalRenderer extends EntityRenderer<EndCrystal, EndCrystalRenderState> {
    private static final Identifier END_CRYSTAL_LOCATION = Identifier.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png");
    private final EndCrystalModel model;

    public EndCrystalRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5f;
        this.model = new EndCrystalModel(context.bakeLayer(ModelLayers.END_CRYSTAL));
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final EndCrystalRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(2.0f, 2.0f, 2.0f);
        poseStack.translate(0.0f, -0.5f, 0.0f);
        submitNodeCollector.submitModel((Model<? super EndCrystalModel>) this.model, (EndCrystalModel) state, poseStack, END_CRYSTAL_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        Vec3 beamOffset = state.beamOffset;
        if (beamOffset != null) {
            float crystalY = getY(state.ageInTicks);
            float deltaX = (float) beamOffset.x;
            float deltaY = (float) beamOffset.y;
            float deltaZ = (float) beamOffset.z;
            poseStack.translate(beamOffset);
            EnderDragonRenderer.submitCrystalBeams(-deltaX, (-deltaY) + crystalY, -deltaZ, state.ageInTicks, poseStack, submitNodeCollector, state.lightCoords);
        }
        super.submit((EndCrystalRenderer) state, poseStack, submitNodeCollector, camera);
    }

    public static float getY(final float timeInTicks) {
        float hh = (Mth.sin(timeInTicks * 0.2f) / 2.0f) + 0.5f;
        return (((hh * hh) + hh) * 0.4f) - 1.4f;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public EndCrystalRenderState createRenderState() {
        return new EndCrystalRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final EndCrystal entity, final EndCrystalRenderState state, final float partialTicks) {
        super.extractRenderState((EndCrystalRenderer) entity, (EndCrystal) state, partialTicks);
        state.ageInTicks = entity.time + partialTicks;
        state.showsBottom = entity.showsBottom();
        BlockPos beamTarget = entity.getBeamTarget();
        if (beamTarget != null) {
            state.beamOffset = Vec3.atCenterOf(beamTarget).subtract(entity.getPosition(partialTicks));
        } else {
            state.beamOffset = null;
        }
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean shouldRender(final EndCrystal entity, final Frustum culler, final double camX, final double camY, final double camZ, final float partialTicks) {
        return super.shouldRender((EndCrystalRenderer) entity, culler, camX, camY, camZ, partialTicks) || entity.getBeamTarget() != null;
    }
}
