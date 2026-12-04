package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.EnumMap;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.cushion.CushionModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.CushionRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.DyeColor;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/CushionRenderer.class */
public class CushionRenderer extends EntityRenderer<Cushion, CushionRenderState> {
    private static final EnumMap<DyeColor, Identifier> TEXTURES_BY_COLOR = (EnumMap) Util.make(new EnumMap(DyeColor.class), textures -> {
        DyeColor[] arr$ = DyeColor.values();
        for (DyeColor color : arr$) {
            textures.put((EnumMap) color, (DyeColor) Identifier.withDefaultNamespace("textures/entity/cushion/" + color.getName() + "_cushion.png"));
        }
    });
    private final CushionModel model;

    public CushionRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.model = new CushionModel(context.bakeLayer(ModelLayers.CUSHION));
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void extractRenderState(final Cushion cushion, final CushionRenderState state, final float partialTicks) {
        super.extractRenderState((CushionRenderer) cushion, (Cushion) state, partialTicks);
        state.direction = Direction.fromYRot(cushion.getYRot());
        state.texture = TEXTURES_BY_COLOR.get(cushion.getColor());
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final CushionRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 180.0f - state.direction.toYRot());
        poseStack.rotateDegrees(Axis.XP, 180.0f);
        poseStack.translate(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.25d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        submitNodeCollector.submitModel((Model<? super CushionModel>) this.model, (CushionModel) state, poseStack, this.model.renderType(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit((CushionRenderer) state, poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public CushionRenderState createRenderState() {
        return new CushionRenderState();
    }
}
