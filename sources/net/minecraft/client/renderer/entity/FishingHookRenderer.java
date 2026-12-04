package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/FishingHookRenderer.class */
public class FishingHookRenderer extends EntityRenderer<FishingHook, FishingHookRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/fishing/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEXTURE_LOCATION);
    private static final double VIEW_BOBBING_SCALE = 960.0d;

    public FishingHookRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean shouldRender(final FishingHook entity, final Frustum culler, final double camX, final double camY, final double camZ, final float partialTicks) {
        return super.shouldRender((FishingHookRenderer) entity, culler, camX, camY, camZ, partialTicks) && entity.getPlayerOwner() != null;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final FishingHookRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.rotate(camera.orientation);
        submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, pose, buffer -> {
            vertex(buffer, pose, state.lightCoords, 0.0f, 0, 0, 1);
            vertex(buffer, pose, state.lightCoords, 1.0f, 0, 1, 1);
            vertex(buffer, pose, state.lightCoords, 1.0f, 1, 1, 0);
            vertex(buffer, pose, state.lightCoords, 0.0f, 1, 0, 0);
        });
        poseStack.popPose();
        float xa = (float) state.lineOriginOffset.x;
        float ya = (float) state.lineOriginOffset.y;
        float za = (float) state.lineOriginOffset.z;
        float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), pose2, buffer2 -> {
            for (int i = 0; i < 16; i++) {
                float a0 = fraction(i, 16);
                float a1 = fraction(i + 1, 16);
                stringVertex(xa, ya, za, buffer2, pose2, a0, a1, width);
                stringVertex(xa, ya, za, buffer2, pose2, a1, a0, width);
            }
        });
        poseStack.popPose();
        super.submit((FishingHookRenderer) state, poseStack, submitNodeCollector, camera);
    }

    public static HumanoidArm getHoldingArm(final Player owner) {
        if (owner.getMainHandItem().getItem() instanceof FishingRodItem) {
            return owner.getMainArm();
        }
        return owner.getMainArm().getOpposite();
    }

    private Vec3 getPlayerHandPos(final Player owner, final float swing, final float partialTicks) {
        int invert = getHoldingArm(owner) == HumanoidArm.RIGHT ? 1 : -1;
        if (!this.entityRenderDispatcher.options.getCameraType().isFirstPerson() || owner != Minecraft.getInstance().player) {
            float ownerYRot = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * 0.017453292f;
            double sin = Mth.sin(ownerYRot);
            double cos = Mth.cos(ownerYRot);
            float playerScale = owner.getScale();
            double rightOffset = invert * 0.35d * playerScale;
            double forwardOffset = 0.8d * playerScale;
            float yOffset = owner.isCrouching() ? -0.1875f : 0.0f;
            return owner.getEyePosition(partialTicks).add(((-cos) * rightOffset) - (sin * forwardOffset), yOffset - (0.45d * playerScale), ((-sin) * rightOffset) + (cos * forwardOffset));
        }
        float fov = this.entityRenderDispatcher.options.fov().get().intValue();
        double viewBobbingScale = VIEW_BOBBING_SCALE / fov;
        Vec3 viewVec = this.entityRenderDispatcher.camera.getNearPlane(fov).getPointOnPlane(invert * 0.525f, -0.1f).scale(viewBobbingScale).yRot(swing * 0.5f).xRot((-swing) * 0.7f);
        return owner.getEyePosition(partialTicks).add(viewVec);
    }

    private static float fraction(final int i, final int steps) {
        return i / steps;
    }

    private static void vertex(final VertexConsumer builder, final PoseStack.Pose pose, final int lightCoords, final float x, final int y, final int u, final int v) {
        builder.addVertex(pose, x - 0.5f, y - 0.5f, 0.0f).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    private static void stringVertex(final float xa, final float ya, final float za, final VertexConsumer stringBuffer, final PoseStack.Pose stringPose, final float aa, final float nexta, final float width) {
        float x = xa * aa;
        float y = (ya * ((aa * aa) + aa) * 0.5f) + 0.25f;
        float z = za * aa;
        float nx = (xa * nexta) - x;
        float ny = (((ya * ((nexta * nexta) + nexta)) * 0.5f) + 0.25f) - y;
        float nz = (za * nexta) - z;
        float length = Mth.sqrt((nx * nx) + (ny * ny) + (nz * nz));
        stringBuffer.addVertex(stringPose, x, y, z).setColor(-16777216).setNormal(stringPose, nx / length, ny / length, nz / length).setLineWidth(width);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public FishingHookRenderState createRenderState() {
        return new FishingHookRenderState();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final FishingHook entity, final FishingHookRenderState state, final float partialTicks) {
        super.extractRenderState((FishingHookRenderer) entity, (FishingHook) state, partialTicks);
        Player owner = entity.getPlayerOwner();
        if (owner == null) {
            state.lineOriginOffset = Vec3.ZERO;
            return;
        }
        float swing = owner.getSwingAnimation(partialTicks);
        float swing2 = Mth.sin(Mth.sqrt(swing) * 3.1415927f);
        Vec3 playerPos = getPlayerHandPos(owner, swing2, partialTicks);
        Vec3 hookPos = entity.getPosition(partialTicks).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.25d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        state.lineOriginOffset = playerPos.subtract(hookPos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public boolean affectedByCulling(final FishingHook entity) {
        return false;
    }
}
