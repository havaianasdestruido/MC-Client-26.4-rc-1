package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/BeaconRenderer.class */
public class BeaconRenderer<T extends BlockEntity & BeaconBeamOwner> implements BlockEntityRenderer<T, BeaconRenderState> {
    public static final Identifier BEAM_LOCATION = Identifier.withDefaultNamespace("textures/entity/beacon/beacon_beam.png");
    public static final int MAX_RENDER_Y = 2048;
    private static final float BEAM_SCALE_THRESHOLD = 96.0f;
    public static final float SOLID_BEAM_RADIUS = 0.2f;
    public static final float BEAM_GLOW_RADIUS = 0.25f;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final BlockEntity blockEntity, final BeaconRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        extractRenderState2((BeaconRenderer<T>) blockEntity, state, partialTicks, cameraPosition, breakProgress);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public BeaconRenderState createRenderState() {
        return new BeaconRenderState();
    }

    /* renamed from: extractRenderState  reason: avoid collision after fix types in other method */
    public void extractRenderState2(final T blockEntity, final BeaconRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((BeaconRenderer<T>) blockEntity, (T) state, partialTicks, cameraPosition, breakProgress);
        extract(blockEntity, state, partialTicks, cameraPosition);
    }

    public static <T extends BlockEntity & BeaconBeamOwner> void extract(final T blockEntity, final BeaconRenderState state, final float partialTicks, final Vec3 cameraPosition) {
        state.animationTime = blockEntity.getLevel() != null ? Math.floorMod(blockEntity.getLevel().getGameTime(), 40) + partialTicks : 0.0f;
        state.sections = blockEntity.getBeamSections().stream().map(section -> {
            return new BeaconRenderState.Section(section.getColor(), section.getHeight());
        }).toList();
        float distanceToBeacon = (float) cameraPosition.subtract(Vec3.atCenterOf(state.blockPos)).horizontalDistance();
        LocalPlayer player = Minecraft.getInstance().player;
        state.beamRadiusScale = (player == null || !player.isScoping()) ? Math.max(1.0f, distanceToBeacon / BEAM_SCALE_THRESHOLD) : 1.0f;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final BeaconRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        int beamStart = 0;
        int i = 0;
        while (i < state.sections.size()) {
            BeaconRenderState.Section beamSection = state.sections.get(i);
            submitBeaconBeam(poseStack, submitNodeCollector, state.beamRadiusScale, state.animationTime, beamStart, i == state.sections.size() - 1 ? 2048 : beamSection.height(), beamSection.color());
            beamStart += beamSection.height();
            i++;
        }
    }

    private static void submitBeaconBeam(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final float beamRadiusScale, final float animationTime, final int beamStart, final int height, final int color) {
        submitBeaconBeam(poseStack, submitNodeCollector, BEAM_LOCATION, 1.0f, animationTime, beamStart, height, color, 0.2f * beamRadiusScale, 0.25f * beamRadiusScale);
    }

    public static void submitBeaconBeam(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final Identifier beamLocation, final float scale, final float animationTime, final int beamStart, final int height, final int color, final float solidBeamRadius, final float beamGlowRadius) {
        int beamEnd = beamStart + height;
        poseStack.pushPose();
        poseStack.translate(0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
        float scroll = height < 0 ? animationTime : -animationTime;
        float texVOff = Mth.frac((scroll * 0.2f) - Mth.floor(scroll * 0.1f));
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, (animationTime * 2.25f) - 45.0f);
        float wsx = -solidBeamRadius;
        float esz = -solidBeamRadius;
        float vv2 = (-1.0f) + texVOff;
        float vv1 = (height * scale * (0.5f / solidBeamRadius)) + vv2;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(beamLocation, false), pose, buffer -> {
            renderPart(pose, buffer, color, beamStart, beamEnd, 0.0f, solidBeamRadius, solidBeamRadius, 0.0f, wsx, 0.0f, 0.0f, esz, 0.0f, 1.0f, vv1, vv2);
        });
        poseStack.popPose();
        float wnx = -beamGlowRadius;
        float wnz = -beamGlowRadius;
        float enz = -beamGlowRadius;
        float wsx2 = -beamGlowRadius;
        float vv22 = (-1.0f) + texVOff;
        float vv12 = (height * scale) + vv22;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(beamLocation, true), pose2, buffer2 -> {
            renderPart(pose2, buffer2, ARGB.color(32, color), beamStart, beamEnd, wnx, wnz, beamGlowRadius, enz, wsx2, beamGlowRadius, beamGlowRadius, beamGlowRadius, 0.0f, 1.0f, vv12, vv22);
        });
        poseStack.popPose();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void renderPart(final PoseStack.Pose pose, final VertexConsumer builder, final int color, final int beamStart, final int beamEnd, final float wnx, final float wnz, final float enx, final float enz, final float wsx, final float wsz, final float esx, final float esz, final float uu1, final float uu2, final float vv1, final float vv2) {
        renderQuad(pose, builder, color, beamStart, beamEnd, wnx, wnz, enx, enz, uu1, uu2, vv1, vv2);
        renderQuad(pose, builder, color, beamStart, beamEnd, esx, esz, wsx, wsz, uu1, uu2, vv1, vv2);
        renderQuad(pose, builder, color, beamStart, beamEnd, enx, enz, esx, esz, uu1, uu2, vv1, vv2);
        renderQuad(pose, builder, color, beamStart, beamEnd, wsx, wsz, wnx, wnz, uu1, uu2, vv1, vv2);
    }

    private static void renderQuad(final PoseStack.Pose pose, final VertexConsumer builder, final int color, final int beamStart, final int beamEnd, final float wnx, final float wnz, final float enx, final float enz, final float uu1, final float uu2, final float vv1, final float vv2) {
        addVertex(pose, builder, color, beamEnd, wnx, wnz, uu2, vv1);
        addVertex(pose, builder, color, beamStart, wnx, wnz, uu2, vv2);
        addVertex(pose, builder, color, beamStart, enx, enz, uu1, vv2);
        addVertex(pose, builder, color, beamEnd, enx, enz, uu1, vv1);
    }

    private static void addVertex(final PoseStack.Pose pose, final VertexConsumer builder, final int color, final int y, final float x, final float z, final float u, final float v) {
        builder.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public int getViewDistance() {
        return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public boolean shouldRender(final T blockEntity, final Vec3 cameraPosition) {
        return Vec3.atCenterOf(blockEntity.getBlockPos()).multiply(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d).closerThan(cameraPosition.multiply(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d), getViewDistance());
    }
}
