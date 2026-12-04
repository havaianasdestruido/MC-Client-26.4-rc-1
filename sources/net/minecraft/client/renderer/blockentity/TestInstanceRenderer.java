package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityWithBoundingBoxRenderState;
import net.minecraft.client.renderer.blockentity.state.TestInstanceRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/TestInstanceRenderer.class */
public class TestInstanceRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, TestInstanceRenderState> {
    private static final float ERROR_PADDING = 0.02f;
    private final BeaconRenderer<TestInstanceBlockEntity> beacon = new BeaconRenderer<>();
    private final BlockEntityWithBoundingBoxRenderer<TestInstanceBlockEntity> box = new BlockEntityWithBoundingBoxRenderer<>();

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public TestInstanceRenderState createRenderState() {
        return new TestInstanceRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final TestInstanceBlockEntity blockEntity, final TestInstanceRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((TestInstanceRenderer) blockEntity, (TestInstanceBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        state.beaconRenderState = new BeaconRenderState();
        BlockEntityRenderState.extractBase(blockEntity, state.beaconRenderState, breakProgress);
        BeaconRenderer.extract(blockEntity, state.beaconRenderState, partialTicks, cameraPosition);
        state.blockEntityWithBoundingBoxRenderState = new BlockEntityWithBoundingBoxRenderState();
        BlockEntityRenderState.extractBase(blockEntity, state.blockEntityWithBoundingBoxRenderState, breakProgress);
        BlockEntityWithBoundingBoxRenderer.extract(blockEntity, state.blockEntityWithBoundingBoxRenderState);
        state.errorMarkers.clear();
        for (TestInstanceBlockEntity.ErrorMarker marker : blockEntity.getErrorMarkers()) {
            state.errorMarkers.add(new TestInstanceBlockEntity.ErrorMarker(marker.pos(), marker.text()));
        }
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final TestInstanceRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        this.beacon.submit(state.beaconRenderState, poseStack, submitNodeCollector, camera);
        this.box.submit(state.blockEntityWithBoundingBoxRenderState, poseStack, submitNodeCollector, camera);
        for (TestInstanceBlockEntity.ErrorMarker error : state.errorMarkers) {
            submitErrorMarker(error);
        }
    }

    private void submitErrorMarker(final TestInstanceBlockEntity.ErrorMarker error) {
        BlockPos pos = error.pos();
        Gizmos.cuboid(new AABB(pos).inflate(0.019999999552965164d), GizmoStyle.fill(ARGB.colorFromFloat(0.375f, 1.0f, 0.0f, 0.0f)));
        String text = error.text().getString();
        Gizmos.billboardText(text, Vec3.atLowerCornerWithOffset(pos, 0.5d, 1.2d, 0.5d), TextGizmo.Style.whiteAndCentered().withScale(0.16f)).setAlwaysOnTop();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public boolean shouldRenderOffScreen() {
        return this.beacon.shouldRenderOffScreen() || this.box.shouldRenderOffScreen();
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public int getViewDistance() {
        return Math.max(this.beacon.getViewDistance(), this.box.getViewDistance());
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public boolean shouldRender(final TestInstanceBlockEntity blockEntity, final Vec3 cameraPosition) {
        return this.beacon.shouldRender(blockEntity, cameraPosition) || this.box.shouldRender(blockEntity, cameraPosition);
    }
}
