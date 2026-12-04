package net.minecraft.client.renderer.feature;

import com.mojang.renderpearl.api.commands.RenderPass;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/FeatureRenderDispatcher.class */
public class FeatureRenderDispatcher implements AutoCloseable {
    private final ModelManager modelManager;
    private final AtlasManager atlasManager;
    private final Font font;
    private final GameRenderState gameRenderState;
    private final StagedVertexBuffer stagedVertexBuffer;
    private final FeatureRendererMap featureRenderers = new FeatureRendererMap();
    private final PreparedFrame preparedFrame = new PreparedFrame(this);

    public FeatureRenderDispatcher(final RenderBuffers renderBuffers, final ModelManager modelManager, final AtlasManager atlasManager, final Font font, final GameRenderState gameRenderState) {
        this.modelManager = modelManager;
        this.atlasManager = atlasManager;
        this.font = font;
        this.gameRenderState = gameRenderState;
        this.stagedVertexBuffer = renderBuffers.stagedVertexBuffer();
        this.featureRenderers.put(ShadowFeatureRenderer.TYPE, new ShadowFeatureRenderer());
        this.featureRenderers.put(FlameFeatureRenderer.TYPE, new FlameFeatureRenderer());
        this.featureRenderers.put(ModelFeatureRenderer.TYPE, new ModelFeatureRenderer());
        this.featureRenderers.put(TextFeatureRenderer.TYPE, new TextFeatureRenderer());
        this.featureRenderers.put(LeashFeatureRenderer.TYPE, new LeashFeatureRenderer());
        this.featureRenderers.put(ItemFeatureRenderer.TYPE, new ItemFeatureRenderer());
        this.featureRenderers.put(CustomFeatureRenderer.TYPE, new CustomFeatureRenderer());
        this.featureRenderers.put(BlockModelFeatureRenderer.TYPE, new BlockModelFeatureRenderer());
        this.featureRenderers.put(MovingBlockFeatureRenderer.TYPE, new MovingBlockFeatureRenderer());
        this.featureRenderers.put(QuadParticleFeatureRenderer.TYPE, new QuadParticleFeatureRenderer());
        this.featureRenderers.put(ShapeOutlineFeatureRenderer.TYPE, new ShapeOutlineFeatureRenderer());
        this.featureRenderers.put(GizmoFeatureRenderer.TYPE, new GizmoFeatureRenderer());
    }

    public PreparedFrame prepareFrame(final SubmitNodeStorage submitNodeStorage) {
        Minecraft minecraft = Minecraft.getInstance();
        return prepareFrameWithContext(new FeatureFrameContext(this.gameRenderState.optionsRenderState, this.font, this.modelManager.getBlockStateModelSet(), minecraft.getBlockColors(), minecraft.getTextureManager(), this.atlasManager, minecraft.gameRenderer.lightmap(), this.stagedVertexBuffer), submitNodeStorage);
    }

    private PreparedFrame prepareFrameWithContext(final FeatureFrameContext context, final SubmitNodeStorage submitNodeStorage) {
        PreparedFrame frame = this.preparedFrame.begin(context, submitNodeStorage);
        ProfilerFiller profiler = Profiler.get();
        profiler.push("sort");
        submitNodeStorage.drainPhases(phase -> {
            phase.sortInto(new PhaseSubmitGrouper(frame, phase));
        });
        profiler.popPush("beginPrepare");
        for (FeatureRenderer<?> renderer : this.featureRenderers.values()) {
            renderer.beginPrepare(context);
        }
        profiler.popPush("prepare");
        for (Map.Entry<FeatureRendererType<?>, List<PreparedGroup<?>>> entry : frame.groupsByFeature.entrySet()) {
            profiler.push(entry.getKey().toString());
            for (PreparedGroup<?> group : entry.getValue()) {
                group.prepare(context, this.featureRenderers, frame.allSubmits);
            }
            profiler.pop();
        }
        profiler.popPush("finishPrepare");
        for (FeatureRenderer<?> renderer2 : this.featureRenderers.values()) {
            renderer2.finishPrepare(context);
        }
        profiler.popPush("uploadSharedVertexBuffer");
        this.stagedVertexBuffer.upload();
        profiler.pop();
        return frame;
    }

    public static void renderAllFeatures(final RenderPass renderPass, final PreparedFrame frame) {
        frame.executeSolid(renderPass);
        frame.executeTranslucent(renderPass);
        frame.executeTranslucentAfterTerrain(renderPass);
        frame.executeSeeThrough(renderPass);
        frame.executeAlwaysOnTop(renderPass);
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.featureRenderers.close();
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame.class */
    public class PreparedFrame implements AutoCloseable {
        private FeatureFrameContext context;
        private SubmitNodeStorage submitNodeStorage;
        private final List<SubmitNode> allSubmits;
        private final Map<FeatureRenderPhase<?>, List<PreparedGroup<?>>> groupsByPhase;
        private final Map<FeatureRendererType<?>, List<PreparedGroup<?>>> groupsByFeature;
        final /* synthetic */ FeatureRenderDispatcher this$0;

        public PreparedFrame(final FeatureRenderDispatcher this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.allSubmits = new ArrayList();
            this.groupsByPhase = new IdentityHashMap();
            this.groupsByFeature = new IdentityHashMap();
        }

        private PreparedFrame begin(final FeatureFrameContext context, final SubmitNodeStorage submitNodeStorage) {
            if (this.context != null) {
                throw new IllegalStateException("PreparedFrame already in use");
            }
            this.context = context;
            this.submitNodeStorage = submitNodeStorage;
            return this;
        }

        public void executeSolid(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.solid, context, renderPass);
            }
        }

        public void executeTranslucent(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.shadows, context, renderPass);
                executePhase(collection.translucentModels, context, renderPass);
                executePhase(collection.nameTags, context, renderPass);
                executePhase(collection.texts, context, renderPass);
                executePhase(collection.translucentCustomGeometry, context, renderPass);
            }
            ObjectIterator it2 = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it2.hasNext()) {
                SubmitNodeCollection collection2 = (SubmitNodeCollection) it2.next();
                executePhase(collection2.shapeOutlines, context, renderPass);
                executePhase(collection2.translucentGizmos, context, renderPass);
            }
            ObjectIterator it3 = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it3.hasNext()) {
                SubmitNodeCollection collection3 = (SubmitNodeCollection) it3.next();
                executePhase(collection3.translucentBlocksAndItems, context, renderPass);
                executePhase(collection3.breakingOverlay, context, renderPass);
            }
        }

        public void executeWaterMask(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.waterMask, context, renderPass);
            }
        }

        public void executeOit(final OitStage stage, final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.oitTranslucent, context, stage, renderPass);
            }
        }

        public void executeOutline(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.outline, context, renderPass);
            }
        }

        public void executeTranslucentAfterTerrain(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.afterTerrain, context, renderPass);
            }
        }

        public void executeSeeThrough(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            executePhase(submitNodeStorage.seeThrough(), context, renderPass);
        }

        public void executeAlwaysOnTop(final RenderPass renderPass) {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context);
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                executePhase(collection.alwaysOnTopGizmos, context, renderPass);
            }
        }

        private void executePhase(final FeatureRenderPhase<?> phase, final FeatureFrameContext context, final RenderPass renderPass) {
            executePhase(phase, context, null, renderPass);
        }

        private void executePhase(final FeatureRenderPhase<?> phase, final FeatureFrameContext context, final OitStage stage, final RenderPass renderPass) {
            ProfilerFiller profiler = Profiler.get();
            for (PreparedGroup<?> group : this.groupsByPhase.getOrDefault(phase, List.of())) {
                String featureTypeName = ((PreparedGroup) group).featureType.toString();
                profiler.push(featureTypeName);
                renderPass.pushDebugGroup(() -> {
                    return featureTypeName;
                });
                group.execute(context, stage, renderPass, this.this$0.featureRenderers, this.allSubmits);
                renderPass.popDebugGroup();
                profiler.pop();
            }
        }

        public boolean hasAnyOutline() {
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                if (!this.groupsByPhase.getOrDefault(collection.outline, List.of()).isEmpty()) {
                    return true;
                }
            }
            return false;
        }

        public boolean hasAnyWaterMask() {
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            ObjectIterator it = submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                if (!this.groupsByPhase.getOrDefault(collection.waterMask, List.of()).isEmpty()) {
                    return true;
                }
            }
            return false;
        }

        public boolean hasAnySeeThrough() {
            SubmitNodeStorage submitNodeStorage = (SubmitNodeStorage) Objects.requireNonNull(this.submitNodeStorage);
            return !this.groupsByPhase.getOrDefault(submitNodeStorage.seeThrough(), List.of()).isEmpty();
        }

        public boolean isEmpty() {
            return this.allSubmits.isEmpty();
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            FeatureFrameContext context = (FeatureFrameContext) Objects.requireNonNull(this.context, "Frame not in use");
            this.context = null;
            this.submitNodeStorage = null;
            for (FeatureRenderer<?> featureRenderer : this.this$0.featureRenderers.values()) {
                featureRenderer.finishExecute(context);
            }
            this.this$0.stagedVertexBuffer.endDraw();
            this.allSubmits.clear();
            clearGroups(this.groupsByPhase.values());
            clearGroups(this.groupsByFeature.values());
        }

        private static void clearGroups(final Collection<List<PreparedGroup<?>>> groupsSet) {
            groupsSet.removeIf(groups -> {
                if (groups.isEmpty()) {
                    return true;
                }
                groups.clear();
                return false;
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/FeatureRenderDispatcher$PhaseSubmitGrouper.class */
    public static class PhaseSubmitGrouper implements FeatureRenderPhase.Output {
        private final PreparedFrame frame;
        private final List<SubmitNode> allSubmits;
        private final List<PreparedGroup<?>> phaseGroups;
        private PreparedGroup<?> lastGroup;

        public PhaseSubmitGrouper(final PreparedFrame frame, final FeatureRenderPhase<?> phase) {
            this.frame = frame;
            this.allSubmits = frame.allSubmits;
            this.phaseGroups = frame.groupsByPhase.computeIfAbsent(phase, featureRenderPhase -> {
                return new ArrayList();
            });
        }

        @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase.Output
        public void accept(final SubmitNode submit, final boolean strictlyOrdered) {
            int index = this.allSubmits.size();
            this.allSubmits.add(submit);
            addOrExtendGroup(submit.featureType(), strictlyOrdered, index, index);
        }

        @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase.Output
        public <Submit extends SubmitNode> void acceptFeatureGroup(final FeatureRendererType<Submit> featureType, final Collection<Submit> submits, final boolean strictlyOrdered) {
            if (!submits.isEmpty()) {
                for (Submit submit : submits) {
                    if (submit.featureType() != featureType) {
                        throw new IllegalArgumentException(String.valueOf(submit) + " was not of feature type " + String.valueOf(featureType));
                    }
                }
                int fromInclusive = this.allSubmits.size();
                this.allSubmits.addAll(submits);
                int toInclusive = this.allSubmits.size() - 1;
                addOrExtendGroup(featureType, strictlyOrdered, fromInclusive, toInclusive);
            }
        }

        private <Submit extends SubmitNode> void addOrExtendGroup(final FeatureRendererType<Submit> featureType, final boolean strictlyOrdered, final int fromInclusive, final int toInclusive) {
            if (this.lastGroup != null && ((PreparedGroup) this.lastGroup).featureType == featureType && ((PreparedGroup) this.lastGroup).strictlyOrdered == strictlyOrdered) {
                ((PreparedGroup) this.lastGroup).toInclusive = toInclusive;
                return;
            }
            List<PreparedGroup<?>> featureGroups = this.frame.groupsByFeature.computeIfAbsent(featureType, featureRendererType -> {
                return new ArrayList();
            });
            PreparedGroup<?> preparedGroup = new PreparedGroup<>(featureGroups.size(), featureType, strictlyOrdered, fromInclusive, toInclusive);
            this.phaseGroups.add(preparedGroup);
            featureGroups.add(preparedGroup);
            this.lastGroup = preparedGroup;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedGroup.class */
    public static class PreparedGroup<Submit extends SubmitNode> {
        private final int featureGroupIndex;
        private final FeatureRendererType<Submit> featureType;
        private final boolean strictlyOrdered;
        private final int fromInclusive;
        private int toInclusive;

        public PreparedGroup(final int featureGroupIndex, final FeatureRendererType<Submit> featureType, final boolean strictlyOrdered, final int fromInclusive, final int toInclusive) {
            this.featureGroupIndex = featureGroupIndex;
            this.featureType = featureType;
            this.strictlyOrdered = strictlyOrdered;
            this.fromInclusive = fromInclusive;
            this.toInclusive = toInclusive;
        }

        public void prepare(final FeatureFrameContext context, final FeatureRendererMap featureRenderers, final List<SubmitNode> submits) {
            FeatureRenderer<Submit> featureRenderer = featureRenderers.getOrThrow(this.featureType);
            featureRenderer.prepareGroup(context, sliceUnchecked(submits), this.strictlyOrdered);
        }

        public void execute(final FeatureFrameContext context, final OitStage stage, final RenderPass renderPass, final FeatureRendererMap featureRenderers, final List<SubmitNode> submits) {
            FeatureRenderer<Submit> featureRenderer = featureRenderers.getOrThrow(this.featureType);
            featureRenderer.executeGroup(context, stage, renderPass, this.featureGroupIndex, sliceUnchecked(submits), this.strictlyOrdered);
        }

        private List<Submit> sliceUnchecked(final List<SubmitNode> submits) {
            return (List<Submit>) submits.subList(this.fromInclusive, this.toInclusive + 1);
        }
    }
}
