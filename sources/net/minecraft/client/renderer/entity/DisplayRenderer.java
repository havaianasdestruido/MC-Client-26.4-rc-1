package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BlockDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/DisplayRenderer.class */
public abstract class DisplayRenderer<T extends Display, S, ST extends DisplayEntityRenderState> extends EntityRenderer<T, ST> {
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    private final EntityRenderDispatcher entityRenderDispatcher;
    protected final BlockModelResolver blockModelResolver;

    protected abstract void submitInner(final ST state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float interpolationProgress);

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((DisplayRenderer<T, S, ST>) ((Display) entity), (Display) ((DisplayEntityRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ float getShadowStrength(final EntityRenderState state) {
        return getShadowStrength((DisplayRenderer<T, S, ST>) ((DisplayEntityRenderState) state));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ float getShadowRadius(final EntityRenderState state) {
        return getShadowRadius((DisplayRenderer<T, S, ST>) ((DisplayEntityRenderState) state));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        submit((DisplayRenderer<T, S, ST>) ((DisplayEntityRenderState) state), poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ boolean affectedByCulling(final Entity entity) {
        return affectedByCulling((DisplayRenderer<T, S, ST>) ((Display) entity));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ AABB getBoundingBoxForCulling(final Entity entity, final float partialTicks) {
        return getBoundingBoxForCulling((DisplayRenderer<T, S, ST>) ((Display) entity), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ int getBlockLightLevel(final Entity entity, final BlockPos blockPos) {
        return getBlockLightLevel((DisplayRenderer<T, S, ST>) ((Display) entity), blockPos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ int getSkyLightLevel(final Entity entity, final BlockPos blockPos) {
        return getSkyLightLevel((DisplayRenderer<T, S, ST>) ((Display) entity), blockPos);
    }

    protected DisplayRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
        this.blockModelResolver = context.getBlockModelResolver();
    }

    protected AABB getBoundingBoxForCulling(final T entity, final float partialTicks) {
        return entity.getInterpolatedBoundingBox(partialTicks);
    }

    protected boolean affectedByCulling(final T entity) {
        return entity.affectedByCulling();
    }

    private static int getBrightnessOverride(final Display entity) {
        Display.RenderState renderState = entity.renderState();
        if (renderState != null) {
            return renderState.brightnessOverride();
        }
        return -1;
    }

    protected int getSkyLightLevel(final T entity, final BlockPos blockPos) {
        int packedBrightnessOverride = getBrightnessOverride(entity);
        if (packedBrightnessOverride != -1) {
            return LightCoordsUtil.sky(packedBrightnessOverride);
        }
        return super.getSkyLightLevel((DisplayRenderer<T, S, ST>) entity, blockPos);
    }

    protected int getBlockLightLevel(final T entity, final BlockPos blockPos) {
        int packedBrightnessOverride = getBrightnessOverride(entity);
        if (packedBrightnessOverride != -1) {
            return LightCoordsUtil.block(packedBrightnessOverride);
        }
        return super.getBlockLightLevel((DisplayRenderer<T, S, ST>) entity, blockPos);
    }

    protected float getShadowRadius(final ST state) {
        Display.RenderState renderState = state.renderState;
        if (renderState == null) {
            return 0.0f;
        }
        return renderState.shadowRadius().get(state.interpolationProgress);
    }

    protected float getShadowStrength(final ST state) {
        Display.RenderState renderState = state.renderState;
        if (renderState == null) {
            return 0.0f;
        }
        return renderState.shadowStrength().get(state.interpolationProgress);
    }

    public void submit(final ST state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        Display.RenderState renderState = state.renderState;
        if (renderState == null || !state.hasSubState()) {
            return;
        }
        float interpolationProgress = state.interpolationProgress;
        super.submit((DisplayRenderer<T, S, ST>) state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        poseStack.rotate(calculateOrientation(renderState, state, new Quaternionf()));
        Transformation transformation = renderState.transformation().get(interpolationProgress);
        poseStack.mulPose(transformation);
        submitInner(state, poseStack, submitNodeCollector, state.lightCoords, interpolationProgress);
        poseStack.popPose();
    }

    private Quaternionf calculateOrientation(final Display.RenderState renderState, final ST state, final Quaternionf output) {
        switch (renderState.billboardConstraints()) {
            case FIXED:
                return output.rotationYXZ((-0.017453292f) * state.entityYRot, 0.017453292f * state.entityXRot, 0.0f);
            case HORIZONTAL:
                return output.rotationYXZ((-0.017453292f) * state.entityYRot, 0.017453292f * transformXRot(state.cameraXRot), 0.0f);
            case VERTICAL:
                return output.rotationYXZ((-0.017453292f) * transformYRot(state.cameraYRot), 0.017453292f * state.entityXRot, 0.0f);
            case CENTER:
                return output.rotationYXZ((-0.017453292f) * transformYRot(state.cameraYRot), 0.017453292f * transformXRot(state.cameraXRot), 0.0f);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private static float transformYRot(final float cameraYRot) {
        return cameraYRot - 180.0f;
    }

    private static float transformXRot(final float cameraXRot) {
        return -cameraXRot;
    }

    private static <T extends Display> float entityYRot(final T entity, final float partialTicks) {
        return entity.getYRot(partialTicks);
    }

    private static <T extends Display> float entityXRot(final T entity, final float partialTicks) {
        return entity.getXRot(partialTicks);
    }

    public void extractRenderState(final T entity, final ST state, final float partialTicks) {
        super.extractRenderState((DisplayRenderer<T, S, ST>) entity, (T) state, partialTicks);
        state.renderState = entity.renderState();
        state.interpolationProgress = entity.calculateInterpolationProgress(partialTicks);
        state.entityYRot = entityYRot(entity, partialTicks);
        state.entityXRot = entityXRot(entity, partialTicks);
        Camera camera = this.entityRenderDispatcher.camera;
        state.cameraXRot = camera.xRot();
        state.cameraYRot = camera.yRot();
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/entity/DisplayRenderer$BlockDisplayRenderer.class */
    public static class BlockDisplayRenderer extends DisplayRenderer<Display.BlockDisplay, Display.BlockDisplay.BlockRenderState, BlockDisplayEntityRenderState> {
        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ float getShadowStrength(final EntityRenderState state) {
            return super.getShadowStrength((BlockDisplayRenderer) ((DisplayEntityRenderState) state));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ float getShadowRadius(final EntityRenderState state) {
            return super.getShadowRadius((BlockDisplayRenderer) ((DisplayEntityRenderState) state));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        public /* bridge */ /* synthetic */ void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
            super.submit((BlockDisplayRenderer) ((DisplayEntityRenderState) state), poseStack, submitNodeCollector, camera);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ boolean affectedByCulling(final Entity entity) {
            return super.affectedByCulling((BlockDisplayRenderer) ((Display) entity));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ AABB getBoundingBoxForCulling(final Entity entity, final float partialTicks) {
            return super.getBoundingBoxForCulling((BlockDisplayRenderer) ((Display) entity), partialTicks);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ int getBlockLightLevel(final Entity entity, final BlockPos blockPos) {
            return super.getBlockLightLevel((BlockDisplayRenderer) ((Display) entity), blockPos);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ int getSkyLightLevel(final Entity entity, final BlockPos blockPos) {
            return super.getSkyLightLevel((BlockDisplayRenderer) ((Display) entity), blockPos);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public BlockDisplayRenderer(final EntityRendererProvider.Context context) {
            super(context);
        }

        @Override // net.minecraft.client.renderer.entity.EntityRenderer
        public BlockDisplayEntityRenderState createRenderState() {
            return new BlockDisplayEntityRenderState();
        }

        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        public void extractRenderState(final Display.BlockDisplay entity, final BlockDisplayEntityRenderState state, final float partialTicks) {
            super.extractRenderState((BlockDisplayRenderer) entity, (Display.BlockDisplay) state, partialTicks);
            Display.BlockDisplay.BlockRenderState blockRenderState = entity.blockRenderState();
            if (blockRenderState != null) {
                this.blockModelResolver.update(state.blockModel, blockRenderState.blockState(), BLOCK_DISPLAY_CONTEXT);
            } else {
                state.blockModel.clear();
            }
        }

        @Override // net.minecraft.client.renderer.entity.DisplayRenderer
        public void submitInner(final BlockDisplayEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float interpolationProgress) {
            state.blockModel.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/entity/DisplayRenderer$ItemDisplayRenderer.class */
    public static class ItemDisplayRenderer extends DisplayRenderer<Display.ItemDisplay, Display.ItemDisplay.ItemRenderState, ItemDisplayEntityRenderState> {
        private final ItemModelResolver itemModelResolver;

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ float getShadowStrength(final EntityRenderState state) {
            return super.getShadowStrength((ItemDisplayRenderer) ((DisplayEntityRenderState) state));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ float getShadowRadius(final EntityRenderState state) {
            return super.getShadowRadius((ItemDisplayRenderer) ((DisplayEntityRenderState) state));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        public /* bridge */ /* synthetic */ void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
            super.submit((ItemDisplayRenderer) ((DisplayEntityRenderState) state), poseStack, submitNodeCollector, camera);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ boolean affectedByCulling(final Entity entity) {
            return super.affectedByCulling((ItemDisplayRenderer) ((Display) entity));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ AABB getBoundingBoxForCulling(final Entity entity, final float partialTicks) {
            return super.getBoundingBoxForCulling((ItemDisplayRenderer) ((Display) entity), partialTicks);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ int getBlockLightLevel(final Entity entity, final BlockPos blockPos) {
            return super.getBlockLightLevel((ItemDisplayRenderer) ((Display) entity), blockPos);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ int getSkyLightLevel(final Entity entity, final BlockPos blockPos) {
            return super.getSkyLightLevel((ItemDisplayRenderer) ((Display) entity), blockPos);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public ItemDisplayRenderer(final EntityRendererProvider.Context context) {
            super(context);
            this.itemModelResolver = context.getItemModelResolver();
        }

        @Override // net.minecraft.client.renderer.entity.EntityRenderer
        public ItemDisplayEntityRenderState createRenderState() {
            return new ItemDisplayEntityRenderState();
        }

        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        public void extractRenderState(final Display.ItemDisplay entity, final ItemDisplayEntityRenderState state, final float partialTicks) {
            super.extractRenderState((ItemDisplayRenderer) entity, (Display.ItemDisplay) state, partialTicks);
            Display.ItemDisplay.ItemRenderState itemRenderState = entity.itemRenderState();
            if (itemRenderState != null) {
                this.itemModelResolver.updateForNonLiving(state.item, itemRenderState.itemStack(), itemRenderState.itemTransform(), entity);
            } else {
                state.item.clear();
            }
        }

        @Override // net.minecraft.client.renderer.entity.DisplayRenderer
        public void submitInner(final ItemDisplayEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float interpolationProgress) {
            if (state.item.isEmpty()) {
                return;
            }
            poseStack.rotate(Axis.YP, 3.1415927f);
            state.item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/entity/DisplayRenderer$TextDisplayRenderer.class */
    public static class TextDisplayRenderer extends DisplayRenderer<Display.TextDisplay, Display.TextDisplay.TextRenderState, TextDisplayEntityRenderState> {
        private final Font font;

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ float getShadowStrength(final EntityRenderState state) {
            return super.getShadowStrength((TextDisplayRenderer) ((DisplayEntityRenderState) state));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ float getShadowRadius(final EntityRenderState state) {
            return super.getShadowRadius((TextDisplayRenderer) ((DisplayEntityRenderState) state));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        public /* bridge */ /* synthetic */ void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
            super.submit((TextDisplayRenderer) ((DisplayEntityRenderState) state), poseStack, submitNodeCollector, camera);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ boolean affectedByCulling(final Entity entity) {
            return super.affectedByCulling((TextDisplayRenderer) ((Display) entity));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ AABB getBoundingBoxForCulling(final Entity entity, final float partialTicks) {
            return super.getBoundingBoxForCulling((TextDisplayRenderer) ((Display) entity), partialTicks);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ int getBlockLightLevel(final Entity entity, final BlockPos blockPos) {
            return super.getBlockLightLevel((TextDisplayRenderer) ((Display) entity), blockPos);
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        protected /* bridge */ /* synthetic */ int getSkyLightLevel(final Entity entity, final BlockPos blockPos) {
            return super.getSkyLightLevel((TextDisplayRenderer) ((Display) entity), blockPos);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public TextDisplayRenderer(final EntityRendererProvider.Context context) {
            super(context);
            this.font = context.getFont();
        }

        @Override // net.minecraft.client.renderer.entity.EntityRenderer
        public TextDisplayEntityRenderState createRenderState() {
            return new TextDisplayEntityRenderState();
        }

        @Override // net.minecraft.client.renderer.entity.DisplayRenderer, net.minecraft.client.renderer.entity.EntityRenderer
        public void extractRenderState(final Display.TextDisplay entity, final TextDisplayEntityRenderState state, final float partialTicks) {
            super.extractRenderState((TextDisplayRenderer) entity, (Display.TextDisplay) state, partialTicks);
            state.textRenderState = entity.textRenderState();
            state.cachedInfo = entity.cacheDisplay(this::splitLines);
        }

        private Display.TextDisplay.CachedInfo splitLines(final Component input, final int width) {
            List<FormattedCharSequence> lines = this.font.split(input, width);
            List<Display.TextDisplay.CachedLine> result = new ArrayList<>(lines.size());
            int maxLineWidth = 0;
            for (FormattedCharSequence line : lines) {
                int lineWidth = this.font.width(line);
                maxLineWidth = Math.max(maxLineWidth, lineWidth);
                result.add(new Display.TextDisplay.CachedLine(line, lineWidth));
            }
            return new Display.TextDisplay.CachedInfo(result, maxLineWidth);
        }

        @Override // net.minecraft.client.renderer.entity.DisplayRenderer
        public void submitInner(final TextDisplayEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float interpolationProgress) {
            int backgroundColor;
            float width;
            Display.TextDisplay.TextRenderState renderState = state.textRenderState;
            byte flags = renderState.flags();
            boolean seeThrough = (flags & 2) != 0;
            Font.DisplayMode textDisplayMode = seeThrough ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET;
            boolean useDefaultBackground = (flags & 4) != 0;
            boolean shadow = (flags & 1) != 0;
            Display.TextDisplay.Align alignment = Display.TextDisplay.getAlign(flags);
            byte textOpacity = (byte) renderState.textOpacity().get(interpolationProgress);
            if (useDefaultBackground) {
                float backgroundAlpha = Minecraft.getInstance().gameRenderer.gameRenderState().optionsRenderState.getBackgroundOpacity(0.25f);
                backgroundColor = ((int) (backgroundAlpha * 255.0f)) << 24;
            } else {
                backgroundColor = renderState.backgroundColor().get(interpolationProgress);
            }
            float y = 0.0f;
            Matrix4f pose = poseStack.last().pose();
            pose.rotate(3.1415927f, 0.0f, 1.0f, 0.0f);
            pose.scale(-0.025f, -0.025f, -0.025f);
            Display.TextDisplay.CachedInfo cachedInfo = state.cachedInfo;
            Objects.requireNonNull(this.font);
            int lineHeight = 9 + 1;
            int width2 = cachedInfo.width();
            int height = (cachedInfo.lines().size() * lineHeight) - 1;
            pose.translate(1.0f - (width2 / 2.0f), -height, 0.0f);
            if (backgroundColor != 0) {
                submitNodeCollector.submitTextBackground(poseStack, -1.0f, -1.0f, width2, height, backgroundColor, textDisplayMode, lightCoords);
            }
            for (Display.TextDisplay.CachedLine line : cachedInfo.lines()) {
                switch (alignment) {
                    case LEFT:
                        width = 0.0f;
                        break;
                    case RIGHT:
                        width = width2 - line.width();
                        break;
                    case CENTER:
                        width = (width2 / 2.0f) - (line.width() / 2.0f);
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                float offset = width;
                submitNodeCollector.submitText(poseStack, offset, y, line.contents(), shadow, textDisplayMode, lightCoords, (textOpacity << 24) | 16777215, 0, 0);
                y += lineHeight;
            }
        }
    }
}
