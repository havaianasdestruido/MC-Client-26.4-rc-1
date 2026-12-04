package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/EnergySwirlLayer.class */
public abstract class EnergySwirlLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    protected abstract boolean isPowered(S state);

    protected abstract float xOffset(final float t);

    protected abstract Identifier getTextureLocation();

    protected abstract M model();

    public EnergySwirlLayer(final RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final S state, final float yRot, final float xRot) {
        if (!isPowered(state)) {
            return;
        }
        float t = state.ageInTicks;
        M model = model();
        submitNodeCollector.order(1).submitModel((Model<? super M>) model, (M) state, poseStack, RenderTypes.energySwirl(getTextureLocation(), xOffset(t) % 1.0f, (t * 0.01f) % 1.0f), lightCoords, OverlayTexture.NO_OVERLAY, CommonColors.GRAY, (UvMapping) null, state.outlineColor);
    }
}
