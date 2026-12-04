package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Unit;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/BoatRenderer.class */
public class BoatRenderer extends AbstractBoatRenderer {
    private final Model.Simple waterPatchModel;
    private final EntityModel<BoatRenderState> model;

    public BoatRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation modelId) {
        super(context, modelId.model().withPath(p -> {
            return "textures/entity/" + p + ".png";
        }));
        this.waterPatchModel = new Model.Simple(context.bakeLayer(ModelLayers.BOAT_WATER_PATCH), t -> {
            return RenderTypes.waterMask();
        });
        this.model = new BoatModel(context.bakeLayer(modelId));
    }

    @Override // net.minecraft.client.renderer.entity.AbstractBoatRenderer
    protected EntityModel<BoatRenderState> model() {
        return this.model;
    }

    @Override // net.minecraft.client.renderer.entity.AbstractBoatRenderer
    protected void submitTypeAdditions(final BoatRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        if (!state.isUnderWater) {
            submitNodeCollector.submitModel((Model<? super Model.Simple>) this.waterPatchModel, (Model.Simple) Unit.INSTANCE, poseStack, this.texture, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}
