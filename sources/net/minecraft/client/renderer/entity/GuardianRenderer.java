package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.guardian.GuardianModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/GuardianRenderer.class */
public class GuardianRenderer extends MobRenderer<Guardian, GuardianRenderState, GuardianModel> {
    private static final Identifier GUARDIAN_LOCATION = Identifier.withDefaultNamespace("textures/entity/guardian/guardian.png");
    private static final Identifier GUARDIAN_BEAM_LOCATION = Identifier.withDefaultNamespace("textures/entity/guardian/guardian_beam.png");
    private static final RenderType BEAM_RENDER_TYPE = RenderTypes.entityCutout(GUARDIAN_BEAM_LOCATION);

    public GuardianRenderer(final EntityRendererProvider.Context context) {
        this(context, 0.5f, ModelLayers.GUARDIAN);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GuardianRenderer(final EntityRendererProvider.Context context, final float shadow, final ModelLayerLocation modelId) {
        super(context, new GuardianModel(context.bakeLayer(modelId)), shadow);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean shouldRender(final Guardian entity, final Frustum culler, final double camX, final double camY, final double camZ, final float partialTicks) {
        LivingEntity lookAtEntity;
        if (super.shouldRender((GuardianRenderer) entity, culler, camX, camY, camZ, partialTicks)) {
            return true;
        }
        if (entity.hasActiveAttackTarget() && (lookAtEntity = entity.getActiveAttackTarget()) != null) {
            Vec3 targetPos = getPosition(lookAtEntity, lookAtEntity.getBbHeight() * 0.5d, 1.0f);
            Vec3 startPos = getPosition(entity, entity.getEyeHeight(), 1.0f);
            return culler.isVisible(new AABB(startPos.x, startPos.y, startPos.z, targetPos.x, targetPos.y, targetPos.z));
        }
        return false;
    }

    private Vec3 getPosition(final LivingEntity entity, final double yOffset, final float partialTicks) {
        double sx = Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double sy = Mth.lerp(partialTicks, entity.yOld, entity.getY()) + yOffset;
        double sz = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        return new Vec3(sx, sy, sz);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final GuardianRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        super.submit((GuardianRenderer) state, poseStack, submitNodeCollector, camera);
        Vec3 targetPosition = state.attackTargetPosition;
        if (targetPosition != null) {
            float texVOff = (state.attackTime * 0.5f) % 1.0f;
            poseStack.pushPose();
            poseStack.translate(0.0f, state.eyeHeight, 0.0f);
            renderBeam(poseStack, submitNodeCollector, targetPosition.subtract(state.eyePosition), state.attackTime, state.attackScale, texVOff);
            poseStack.popPose();
        }
    }

    private static void renderBeam(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, Vec3 beamVector, final float timeInTicks, final float scale, final float texVOff) {
        float length = (float) (beamVector.length() + 1.0d);
        Vec3 beamVector2 = beamVector.normalize();
        float xRot = (float) Math.acos(beamVector2.y);
        float yRot = 1.5707964f - ((float) Math.atan2(beamVector2.z, beamVector2.x));
        poseStack.rotateDegrees(Axis.YP, yRot * 57.295776f);
        poseStack.rotateDegrees(Axis.XP, xRot * 57.295776f);
        float rot = timeInTicks * 0.05f * (-1.5f);
        float colorScale = scale * scale;
        int red = 64 + ((int) (colorScale * 191.0f));
        int green = 32 + ((int) (colorScale * 191.0f));
        int blue = 128 - ((int) (colorScale * 64.0f));
        float wnx = Mth.cos(rot + 2.3561945f) * 0.282f;
        float wnz = Mth.sin(rot + 2.3561945f) * 0.282f;
        float enx = Mth.cos(rot + 0.7853982f) * 0.282f;
        float enz = Mth.sin(rot + 0.7853982f) * 0.282f;
        float wsx = Mth.cos(rot + 3.926991f) * 0.282f;
        float wsz = Mth.sin(rot + 3.926991f) * 0.282f;
        float esx = Mth.cos(rot + 5.4977875f) * 0.282f;
        float esz = Mth.sin(rot + 5.4977875f) * 0.282f;
        float wx = Mth.cos(rot + 3.1415927f) * 0.2f;
        float wz = Mth.sin(rot + 3.1415927f) * 0.2f;
        float ex = Mth.cos(rot + 0.0f) * 0.2f;
        float ez = Mth.sin(rot + 0.0f) * 0.2f;
        float nx = Mth.cos(rot + 1.5707964f) * 0.2f;
        float nz = Mth.sin(rot + 1.5707964f) * 0.2f;
        float sx = Mth.cos(rot + 4.712389f) * 0.2f;
        float sz = Mth.sin(rot + 4.712389f) * 0.2f;
        float minV = (-1.0f) + texVOff;
        float maxV = minV + (length * 2.5f);
        submitNodeCollector.submitCustomGeometry(poseStack, BEAM_RENDER_TYPE, pose, buffer -> {
            vertex(buffer, pose, wx, length, wz, red, green, blue, 0.4999f, maxV);
            vertex(buffer, pose, wx, 0.0f, wz, red, green, blue, 0.4999f, minV);
            vertex(buffer, pose, ex, 0.0f, ez, red, green, blue, 0.0f, minV);
            vertex(buffer, pose, ex, length, ez, red, green, blue, 0.0f, maxV);
            vertex(buffer, pose, nx, length, nz, red, green, blue, 0.4999f, maxV);
            vertex(buffer, pose, nx, 0.0f, nz, red, green, blue, 0.4999f, minV);
            vertex(buffer, pose, sx, 0.0f, sz, red, green, blue, 0.0f, minV);
            vertex(buffer, pose, sx, length, sz, red, green, blue, 0.0f, maxV);
            float vBase = Mth.floor(timeInTicks) % 2 == 0 ? 0.5f : 0.0f;
            vertex(buffer, pose, wnx, length, wnz, red, green, blue, 0.5f, vBase + 0.5f);
            vertex(buffer, pose, enx, length, enz, red, green, blue, 1.0f, vBase + 0.5f);
            vertex(buffer, pose, esx, length, esz, red, green, blue, 1.0f, vBase);
            vertex(buffer, pose, wsx, length, wsz, red, green, blue, 0.5f, vBase);
        });
    }

    private static void vertex(final VertexConsumer builder, final PoseStack.Pose pose, final float x, final float y, final float z, final int red, final int green, final int blue, final float u, final float v) {
        builder.addVertex(pose, x, y, z).setColor(red, green, blue, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final GuardianRenderState state) {
        return GUARDIAN_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public GuardianRenderState createRenderState() {
        return new GuardianRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Guardian entity, final GuardianRenderState state, final float partialTicks) {
        super.extractRenderState((GuardianRenderer) entity, (Guardian) state, partialTicks);
        state.spikesAnimation = entity.getSpikesAnimation(partialTicks);
        state.tailAnimation = entity.getTailAnimation(partialTicks);
        state.eyePosition = entity.getEyePosition(partialTicks);
        Entity lookAtEntity = getEntityToLookAt(entity);
        if (lookAtEntity != null) {
            state.lookDirection = entity.getViewVector(partialTicks);
            state.lookAtPosition = lookAtEntity.getEyePosition(partialTicks);
        } else {
            state.lookDirection = null;
            state.lookAtPosition = null;
        }
        LivingEntity targetEntity = entity.getActiveAttackTarget();
        if (targetEntity != null) {
            state.attackScale = entity.getAttackAnimationScale(partialTicks);
            state.attackTime = entity.getClientSideAttackTime() + partialTicks;
            state.attackTargetPosition = getPosition(targetEntity, targetEntity.getBbHeight() * 0.5d, partialTicks);
            return;
        }
        state.attackTargetPosition = null;
    }

    private static Entity getEntityToLookAt(final Guardian entity) {
        Entity lookAtEntity = Minecraft.getInstance().getCameraEntity();
        if (entity.hasActiveAttackTarget()) {
            return entity.getActiveAttackTarget();
        }
        return lookAtEntity;
    }
}
