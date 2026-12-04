package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.EndGatewayRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/TheEndGatewayRenderer.class */
public class TheEndGatewayRenderer extends AbstractEndPortalRenderer<TheEndGatewayBlockEntity, EndGatewayRenderState> {
    private static final Identifier BEAM_LOCATION = Identifier.withDefaultNamespace("textures/entity/end_portal/end_gateway_beam.png");
    private static final ColorCollection<Integer> BEAM_TINTS = CommonColors.TEXTURE_TINT_COLORS;

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public EndGatewayRenderState createRenderState() {
        return new EndGatewayRenderState();
    }

    @Override // net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer, net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void extractRenderState(final TheEndGatewayBlockEntity blockEntity, final EndGatewayRenderState state, final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState((TheEndGatewayRenderer) blockEntity, (TheEndGatewayBlockEntity) state, partialTicks, cameraPosition, breakProgress);
        Level level = blockEntity.getLevel();
        if (blockEntity.isSpawning() || (blockEntity.isCoolingDown() && level != null)) {
            state.scale = blockEntity.isSpawning() ? blockEntity.getSpawnPercent(partialTicks) : blockEntity.getCooldownPercent(partialTicks);
            double beamDistance = blockEntity.isSpawning() ? blockEntity.getLevel().getMaxY() : 50.0d;
            state.scale = Mth.sin(state.scale * 3.1415927f);
            state.height = Mth.floor(state.scale * beamDistance);
            state.color = (blockEntity.isSpawning() ? BEAM_TINTS.magenta() : BEAM_TINTS.purple()).intValue();
            state.animationTime = blockEntity.getLevel() != null ? Math.floorMod(blockEntity.getLevel().getGameTime(), 40) + partialTicks : 0.0f;
            return;
        }
        state.height = 0;
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public void submit(final EndGatewayRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (state.height > 0) {
            BeaconRenderer.submitBeaconBeam(poseStack, submitNodeCollector, BEAM_LOCATION, state.scale, state.animationTime, -state.height, state.height * 2, state.color, 0.15f, 0.175f);
        }
        submitCube(state.facesToShow, RenderTypes.endGateway(), poseStack, submitNodeCollector);
    }

    @Override // net.minecraft.client.renderer.blockentity.BlockEntityRenderer
    public int getViewDistance() {
        return 256;
    }
}
