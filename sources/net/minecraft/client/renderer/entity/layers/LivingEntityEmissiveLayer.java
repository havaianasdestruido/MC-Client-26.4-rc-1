package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/LivingEntityEmissiveLayer.class */
public class LivingEntityEmissiveLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private final Function<S, Identifier> textureProvider;
    private final AlphaFunction<S> alphaFunction;
    private final M model;
    private final Function<Identifier, RenderType> bufferProvider;
    private final boolean alwaysVisible;

    /* loaded from: client (1).jar:net/minecraft/client/renderer/entity/layers/LivingEntityEmissiveLayer$AlphaFunction.class */
    public interface AlphaFunction<S extends LivingEntityRenderState> {
        float apply(final S state, final float ageInTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.layers.RenderLayer
    public /* bridge */ /* synthetic */ void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final EntityRenderState state, final float yRot, final float xRot) {
        submit(poseStack, submitNodeCollector, lightCoords, (int) ((LivingEntityRenderState) state), yRot, xRot);
    }

    public LivingEntityEmissiveLayer(final RenderLayerParent<S, M> renderer, final Function<S, Identifier> textureProvider, final AlphaFunction<S> alphaFunction, final M model, final Function<Identifier, RenderType> bufferProvider, final boolean alwaysVisible) {
        super(renderer);
        this.textureProvider = textureProvider;
        this.alphaFunction = alphaFunction;
        this.model = model;
        this.bufferProvider = bufferProvider;
        this.alwaysVisible = alwaysVisible;
    }

    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final S state, final float yRot, final float xRot) {
        if (state.isInvisible && !this.alwaysVisible) {
            return;
        }
        float alpha = this.alphaFunction.apply(state, state.ageInTicks);
        if (alpha <= 1.0E-5f) {
            return;
        }
        int color = ARGB.white(alpha);
        RenderType renderType = this.bufferProvider.apply(this.textureProvider.apply(state));
        submitNodeCollector.order(1).submitModel((Model<? super M>) this.model, (M) state, poseStack, renderType, lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0f), color, (UvMapping) null, state.outlineColor);
    }
}
