package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.breeze.BreezeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/BreezeWindLayer.class */
public class BreezeWindLayer extends RenderLayer<BreezeRenderState, BreezeModel> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/entity/breeze/breeze_wind.png");
    private final BreezeModel model;

    public BreezeWindLayer(final RenderLayerParent<BreezeRenderState, BreezeModel> renderer, final EntityModelSet modelSet) {
        super(renderer);
        this.model = new BreezeModel(modelSet.bakeLayer(ModelLayers.BREEZE_WIND));
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final BreezeRenderState state, final float yRot, final float xRot) {
        RenderType renderType = RenderTypes.breezeWind(TEXTURE_LOCATION, xOffset(state.ageInTicks) % 1.0f, 0.0f);
        submitNodeCollector.order(1).submitModel((Model<? super BreezeModel>) this.model, (BreezeModel) state, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }

    private float xOffset(final float t) {
        return t * 0.02f;
    }
}
