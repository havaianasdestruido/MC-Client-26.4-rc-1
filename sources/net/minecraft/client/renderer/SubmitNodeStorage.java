package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/renderer/SubmitNodeStorage.class */
public class SubmitNodeStorage implements SubmitNodeCollector {
    private final Int2ObjectAVLTreeMap<SubmitNodeCollection> submitsPerOrder = new Int2ObjectAVLTreeMap<>();
    private final TranslucentFeatureRenderPhase seeThrough = new TranslucentFeatureRenderPhase();
    private boolean useImprovedTransparency;

    public void setUseImprovedTransparency(final boolean useImprovedTransparency) {
        if (this.useImprovedTransparency != useImprovedTransparency) {
            ObjectIterator it = this.submitsPerOrder.values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                for (FeatureRenderPhase<?> phase : collection.allPhases()) {
                    if (!phase.isEmpty()) {
                        throw new IllegalStateException("Storage is not empty. Improved transparency is likely toggled in a wrong place.");
                    }
                }
            }
            this.submitsPerOrder.clear();
            this.useImprovedTransparency = useImprovedTransparency;
        }
    }

    @Override // net.minecraft.client.renderer.SubmitNodeCollector
    public SubmitNodeCollection order(final int order) {
        return (SubmitNodeCollection) this.submitsPerOrder.computeIfAbsent(order, i -> {
            return new SubmitNodeCollection(this.useImprovedTransparency, this.seeThrough);
        });
    }

    public TranslucentFeatureRenderPhase seeThrough() {
        return this.seeThrough;
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitShadow(final PoseStack poseStack, final float radius, final List<EntityRenderState.ShadowPiece> pieces) {
        order(0).submitShadow(poseStack, radius, pieces);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitNameTag(final PoseStack poseStack, final Vec3 nameTagAttachment, final int offset, final Component name, final boolean seeThrough, final int lightCoords, final CameraRenderState camera) {
        order(0).submitNameTag(poseStack, nameTagAttachment, offset, name, seeThrough, lightCoords, camera);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitText(final PoseStack poseStack, final float x, final float y, final FormattedCharSequence string, final boolean dropShadow, final Font.DisplayMode displayMode, final int lightCoords, final int color, final int backgroundColor, final int outlineColor) {
        order(0).submitText(poseStack, x, y, string, dropShadow, displayMode, lightCoords, color, backgroundColor, outlineColor);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitTextBackground(final PoseStack poseStack, final float x0, final float y0, final float x1, final float y1, final int color, final Font.DisplayMode displayMode, final int lightCoords) {
        order(0).submitTextBackground(poseStack, x0, y0, x1, y1, color, displayMode, lightCoords);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitFlame(final PoseStack poseStack, final EntityRenderState renderState, final Quaternionf rotation) {
        order(0).submitFlame(poseStack, renderState, rotation);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitLeash(final PoseStack poseStack, final EntityRenderState.LeashState leashState) {
        order(0).submitLeash(poseStack, leashState);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public <S> void submitModel(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType, final int lightCoords, final int overlayCoords, final int tintedColor, final UvMapping uvMapping, final int outlineColor) {
        order(0).submitModel((Model<? super Model<? super S>>) model, (Model<? super S>) state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, uvMapping, outlineColor);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public <S> void submitCrumblingOverlay(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType, final int lightCoords, final int overlayCoords, final int tintedColor, final ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        order(0).submitCrumblingOverlay(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, crumblingOverlay);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitMovingBlock(final PoseStack poseStack, final MovingBlockRenderState movingBlockRenderState, final int outlineColor) {
        order(0).submitMovingBlock(poseStack, movingBlockRenderState, outlineColor);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitBlockModel(final PoseStack poseStack, final RenderType renderType, final List<BlockStateModelPart> modelParts, final int[] tintLayers, final int lightCoords, final int overlayCoords, final int outlineColor) {
        order(0).submitBlockModel(poseStack, renderType, modelParts, tintLayers, lightCoords, overlayCoords, outlineColor);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitBreakingBlockModel(final PoseStack poseStack, final List<BlockStateModelPart> parts, final int progress, final boolean isBlockTranslucent) {
        order(0).submitBreakingBlockModel(poseStack, parts, progress, isBlockTranslucent);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitShapeOutline(final PoseStack poseStack, final VoxelShape shape, final RenderType renderType, final int color, final float width, final boolean afterTerrain) {
        order(0).submitShapeOutline(poseStack, shape, renderType, color, width, afterTerrain);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitItem(final PoseStack poseStack, final ItemDisplayContext displayContext, final int lightCoords, final int overlayCoords, final int outlineColor, final int[] tintLayers, final ItemQuads quads, final ItemStackRenderState.FoilType foilType) {
        order(0).submitItem(poseStack, displayContext, lightCoords, overlayCoords, outlineColor, tintLayers, quads, foilType);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitCustomGeometry(final PoseStack poseStack, final RenderType renderType, final SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        order(0).submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitQuadParticleGroup(final QuadParticleRenderState particles) {
        order(0).submitQuadParticleGroup(particles);
    }

    @Override // net.minecraft.client.renderer.OrderedSubmitNodeCollector
    public void submitGizmoPrimitives(final DrawableGizmoPrimitives.Group group, final CameraRenderState camera, final boolean onTop) {
        order(0).submitGizmoPrimitives(group, camera, onTop);
    }

    public Int2ObjectAVLTreeMap<SubmitNodeCollection> getSubmitsPerOrder() {
        return this.submitsPerOrder;
    }

    public void drainPhases(final Consumer<FeatureRenderPhase<?>> consumer) {
        this.submitsPerOrder.values().removeIf(collection -> {
            boolean empty = true;
            for (FeatureRenderPhase<?> phase : collection.allPhases()) {
                if (!phase.isEmpty()) {
                    consumer.accept(phase);
                    empty = false;
                }
            }
            return empty;
        });
        if (!this.seeThrough.isEmpty()) {
            consumer.accept(this.seeThrough);
        }
    }
}
