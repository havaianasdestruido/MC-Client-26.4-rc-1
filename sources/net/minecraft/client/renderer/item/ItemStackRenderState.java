package net.minecraft.client.renderer.item;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/ItemStackRenderState.class */
public class ItemStackRenderState {
    private int activeLayerCount;
    private boolean animated;
    private boolean oversizedInGui;
    private AABB cachedModelBoundingBox;
    ItemDisplayContext displayContext = ItemDisplayContext.NONE;
    private LayerRenderState[] layers = {new LayerRenderState(this)};

    /* loaded from: client (1).jar:net/minecraft/client/renderer/item/ItemStackRenderState$FoilType.class */
    public enum FoilType {
        NONE,
        STANDARD,
        SPECIAL
    }

    public void ensureCapacity(final int requestedCount) {
        int currentCapacity = this.layers.length;
        int requiredNewCapacity = this.activeLayerCount + requestedCount;
        if (requiredNewCapacity > currentCapacity) {
            this.layers = (LayerRenderState[]) Arrays.copyOf(this.layers, requiredNewCapacity);
            for (int i = currentCapacity; i < requiredNewCapacity; i++) {
                this.layers[i] = new LayerRenderState(this);
            }
        }
    }

    public LayerRenderState newLayer() {
        ensureCapacity(1);
        LayerRenderState[] layerRenderStateArr = this.layers;
        int i = this.activeLayerCount;
        this.activeLayerCount = i + 1;
        return layerRenderStateArr[i];
    }

    public void clear() {
        this.displayContext = ItemDisplayContext.NONE;
        for (int i = 0; i < this.activeLayerCount; i++) {
            this.layers[i].clear();
        }
        this.activeLayerCount = 0;
        this.animated = false;
        this.oversizedInGui = false;
        this.cachedModelBoundingBox = null;
    }

    public void setAnimated() {
        this.animated = true;
    }

    public boolean isAnimated() {
        return this.animated;
    }

    public void appendModelIdentityElement(final Object element) {
    }

    private LayerRenderState firstLayer() {
        return this.layers[0];
    }

    public boolean isEmpty() {
        return this.activeLayerCount == 0;
    }

    public boolean usesBlockLight() {
        return firstLayer().usesBlockLight;
    }

    public Material.Baked pickParticleMaterial(final RandomSource randomSource) {
        if (this.activeLayerCount == 0) {
            return null;
        }
        return this.layers[randomSource.nextInt(this.activeLayerCount)].particleMaterial;
    }

    public void visitExtents(final Consumer<Vector3fc> output) {
        Vector3f scratch = new Vector3f();
        PoseStack.Pose pose = new PoseStack.Pose();
        for (int i = 0; i < this.activeLayerCount; i++) {
            LayerRenderState layer = this.layers[i];
            layer.applyTransform(pose);
            Matrix4f poseTransform = pose.pose();
            Vector3fc[] layerExtents = layer.extents.get();
            for (Vector3fc extent : layerExtents) {
                output.accept(scratch.set(extent).mulPosition(poseTransform));
            }
            pose.setIdentity();
        }
    }

    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final int overlayCoords, final int outlineColor) {
        for (int i = 0; i < this.activeLayerCount; i++) {
            this.layers[i].submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
        }
    }

    public AABB getModelBoundingBox() {
        if (this.cachedModelBoundingBox != null) {
            return this.cachedModelBoundingBox;
        }
        AABB.Builder collector = new AABB.Builder();
        Objects.requireNonNull(collector);
        visitExtents(this::include);
        AABB aabb = collector.isDefined() ? collector.build() : AABB.ofSize(Vec3.ZERO, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.cachedModelBoundingBox = aabb;
        return aabb;
    }

    public void setOversizedInGui(final boolean oversizedInGui) {
        this.oversizedInGui = oversizedInGui;
    }

    public boolean isOversizedInGui() {
        return this.oversizedInGui;
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState.class */
    public class LayerRenderState {
        private static final Vector3fc[] NO_EXTENTS = new Vector3fc[0];
        public static final Supplier<Vector3fc[]> NO_EXTENTS_SUPPLIER = () -> {
            return NO_EXTENTS;
        };
        public static final int[] EMPTY_TINTS = new int[0];
        private ItemQuads quads;
        private boolean usesBlockLight;
        private Material.Baked particleMaterial;
        private ItemTransform itemTransform;
        private final Matrix4f localTransform;
        private FoilType foilType;
        private IntList tintLayers;
        private SpecialModelRenderer<Object> specialRenderer;
        private Object argumentForSpecialRendering;
        private Supplier<Vector3fc[]> extents;
        final /* synthetic */ ItemStackRenderState this$0;

        public LayerRenderState(final ItemStackRenderState this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.quads = ItemQuads.EMPTY;
            this.itemTransform = ItemTransform.NO_TRANSFORM;
            this.localTransform = new Matrix4f();
            this.foilType = FoilType.NONE;
            this.extents = NO_EXTENTS_SUPPLIER;
        }

        public void clear() {
            this.quads = ItemQuads.EMPTY;
            this.foilType = FoilType.NONE;
            this.specialRenderer = null;
            this.argumentForSpecialRendering = null;
            if (this.tintLayers != null) {
                this.tintLayers.clear();
            }
            this.usesBlockLight = false;
            this.particleMaterial = null;
            this.itemTransform = ItemTransform.NO_TRANSFORM;
            this.localTransform.identity();
            this.extents = NO_EXTENTS_SUPPLIER;
        }

        public void setQuads(final ItemQuads quads) {
            this.quads = quads;
        }

        public void setUsesBlockLight(final boolean usesBlockLight) {
            this.usesBlockLight = usesBlockLight;
        }

        public void setExtents(final Supplier<Vector3fc[]> extents) {
            this.extents = extents;
        }

        public void setParticleMaterial(final Material.Baked particleMaterial) {
            this.particleMaterial = particleMaterial;
        }

        public void setItemTransform(final ItemTransform transform) {
            this.itemTransform = transform;
        }

        public void setLocalTransform(final Matrix4fc transform) {
            this.localTransform.set(transform);
        }

        public <T> void setupSpecialModel(final SpecialModelRenderer<T> renderer, final T argument) {
            this.specialRenderer = eraseSpecialRenderer(renderer);
            this.argumentForSpecialRendering = argument;
        }

        private static SpecialModelRenderer<Object> eraseSpecialRenderer(final SpecialModelRenderer<?> renderer) {
            return renderer;
        }

        public void setFoilType(final FoilType foilType) {
            this.foilType = foilType;
        }

        public IntList tintLayers() {
            if (this.tintLayers == null) {
                this.tintLayers = new IntArrayList();
            }
            return this.tintLayers;
        }

        private void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final int overlayCoords, final int outlineColor) {
            poseStack.pushPose();
            applyTransform(poseStack.last());
            if (this.specialRenderer != null) {
                this.specialRenderer.submit(this.argumentForSpecialRendering, poseStack, submitNodeCollector, lightCoords, overlayCoords, this.foilType != FoilType.NONE, outlineColor);
            } else {
                int[] tints = this.tintLayers != null ? this.tintLayers.toArray(EMPTY_TINTS) : EMPTY_TINTS;
                submitNodeCollector.submitItem(poseStack, this.this$0.displayContext, lightCoords, overlayCoords, outlineColor, tints, this.quads, this.foilType);
            }
            poseStack.popPose();
        }

        private void applyTransform(final PoseStack.Pose localPose) {
            this.itemTransform.apply(this.this$0.displayContext.leftHand(), localPose);
            localPose.mulPose((Matrix4fc) this.localTransform);
        }
    }
}
