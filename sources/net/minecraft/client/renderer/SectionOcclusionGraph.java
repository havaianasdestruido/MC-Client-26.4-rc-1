package net.minecraft.client.renderer;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ChunkLoadingRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/SectionOcclusionGraph.class */
public class SectionOcclusionGraph {
    private static final int HALF_SECTION_SIZE = 8;
    private static final int MINIMUM_ADVANCED_CULLING_DISTANCE = 60;
    private Future<?> fullUpdateTask;
    private ViewArea viewArea;
    private volatile BlockingQueue<SectionRenderDispatcher.RenderSection> nextSectionsToPropagateFrom;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int MINIMUM_ADVANCED_CULLING_SECTION_DISTANCE = SectionPos.blockToSectionCoord(60);
    private static final double CEILED_SECTION_DIAGONAL = Math.ceil(Math.sqrt(3.0d) * 16.0d);
    private boolean needsFullUpdate = true;
    private final AtomicReference<GraphState> currentGraph = new AtomicReference<>();
    private final AtomicBoolean needsFrustumUpdate = new AtomicBoolean(false);
    private final LongOpenHashSet emptySections = new LongOpenHashSet();
    private final LongOpenHashSet loadedChunks = new LongOpenHashSet();
    private double prevCamX = Double.NaN;
    private double prevCamY = Double.NaN;
    private double prevCamZ = Double.NaN;
    private int prevFov = Integer.MAX_VALUE;
    private boolean lastSmartCull = true;

    public void waitAndReset(final ViewArea viewArea) {
        if (this.fullUpdateTask != null) {
            try {
                this.fullUpdateTask.get();
                this.fullUpdateTask = null;
            } catch (Exception e) {
                LOGGER.warn("Full update failed", e);
            }
        }
        this.viewArea = viewArea;
        if (viewArea != null) {
            this.currentGraph.set(new GraphState(viewArea));
            invalidate();
            return;
        }
        this.currentGraph.set(null);
        this.emptySections.clear();
        this.loadedChunks.clear();
    }

    public LongCollection expectedChunks() {
        GraphState graphState = this.currentGraph.get();
        return graphState != null ? graphState.storage.sectionsWaitingForChunkLoads.keySet() : LongSets.EMPTY_SET;
    }

    public void invalidate() {
        this.needsFullUpdate = true;
    }

    public void invalidateIfNeeded(final CameraRenderState camera, final int fov) {
        Vec3 cameraPos = camera.pos;
        double camX = Math.floor(cameraPos.x / 8.0d);
        double camY = Math.floor(cameraPos.y / 8.0d);
        double camZ = Math.floor(cameraPos.z / 8.0d);
        if (camX != this.prevCamX || camY != this.prevCamY || camZ != this.prevCamZ || this.prevFov != fov || this.lastSmartCull != camera.smartCull) {
            invalidate();
        }
        this.prevCamX = camX;
        this.prevCamY = camY;
        this.prevCamZ = camZ;
        this.prevFov = fov;
        this.lastSmartCull = camera.smartCull;
    }

    public void addSectionsInFrustum(final Frustum frustum, final List<SectionRenderDispatcher.RenderSection> visibleSections, final List<SectionRenderDispatcher.RenderSection> nearbyVisibleSection) {
        Frustum offsetFrustum = offsetFrustum(frustum);
        this.currentGraph.get().storage().sectionTree.visitNodes(node, fullyVisible, depth, isClose -> {
            SectionRenderDispatcher.RenderSection renderSection = node.getSection();
            if (renderSection != null) {
                visibleSections.add(renderSection);
                if (isClose) {
                    nearbyVisibleSection.add(renderSection);
                }
            }
        }, offsetFrustum, 32);
    }

    public boolean consumeFrustumUpdate() {
        return this.needsFrustumUpdate.compareAndSet(true, false);
    }

    public void schedulePropagationFrom(final SectionRenderDispatcher.RenderSection section) {
        BlockingQueue<SectionRenderDispatcher.RenderSection> nextSectionsToPropagateFrom = this.nextSectionsToPropagateFrom;
        if (nextSectionsToPropagateFrom != null) {
            nextSectionsToPropagateFrom.add(section);
        }
        BlockingQueue<SectionRenderDispatcher.RenderSection> sectionsToPropagateFrom = this.currentGraph.get().sectionsToPropagateFrom;
        if (sectionsToPropagateFrom != nextSectionsToPropagateFrom) {
            sectionsToPropagateFrom.add(section);
        }
        Minecraft.getInstance().levelRenderer.removeTransientBlocksInSection(section.getSectionNode(), section.getSectionMesh().getCompileTaskStartTime());
    }

    public void update(final CameraRenderState camera, final int fov, final ChunkLoadingRenderState chunkLoadingRenderState) {
        updateLoadedChunks(chunkLoadingRenderState.addedLoadedChunks, chunkLoadingRenderState.removedLoadedChunks);
        updateEmptySections(chunkLoadingRenderState.addedEmptySections, chunkLoadingRenderState.removedEmptySections);
        if (!camera.isFrustumCaptured) {
            invalidateIfNeeded(camera, fov);
            if (this.needsFullUpdate && (this.fullUpdateTask == null || this.fullUpdateTask.isDone())) {
                scheduleFullUpdate(camera);
            }
            runPartialUpdate(camera, chunkLoadingRenderState.loadedExpectedChunks);
        }
    }

    private void scheduleFullUpdate(final CameraRenderState camera) {
        this.needsFullUpdate = false;
        LongOpenHashSet clonedEmptySections = this.emptySections.clone();
        LongOpenHashSet clonedLoadedChunks = this.loadedChunks.clone();
        this.fullUpdateTask = CompletableFuture.runAsync(() -> {
            GraphState newState = new GraphState(this.viewArea);
            this.nextSectionsToPropagateFrom = newState.sectionsToPropagateFrom;
            Queue<Node> queue = new ArrayDeque<>();
            initializeQueueForFullUpdate(camera.blockPos, queue);
            queue.forEach(node -> {
                newState.storage.sectionToNodeMap.put(node.section, node);
            });
            runUpdates(newState.storage, camera.pos, queue, camera.smartCull, node2 -> {
            }, clonedEmptySections, clonedLoadedChunks);
            this.currentGraph.set(newState);
            this.nextSectionsToPropagateFrom = null;
            this.needsFrustumUpdate.set(true);
        }, Util.backgroundExecutor());
    }

    private void runPartialUpdate(final CameraRenderState camera, final LongSet loadedExpectedChunks) {
        GraphState state = this.currentGraph.get();
        loadedExpectedChunks.forEach(chunkNode -> {
            LongList waitingSections = (LongList) state.storage.sectionsWaitingForChunkLoads.remove(chunkNode);
            if (waitingSections != null) {
                waitingSections.forEach(sectionNode -> {
                    SectionRenderDispatcher.RenderSection section = this.viewArea.getRenderSection(sectionNode);
                    if (section != null) {
                        schedulePropagationFrom(section);
                    }
                });
            }
        });
        if (!state.sectionsToPropagateFrom.isEmpty()) {
            Queue<Node> queue = new ArrayDeque<>();
            while (!state.sectionsToPropagateFrom.isEmpty()) {
                SectionRenderDispatcher.RenderSection renderSection = state.sectionsToPropagateFrom.poll();
                Node node = state.storage.sectionToNodeMap.get(renderSection);
                if (node != null && node.section == renderSection) {
                    queue.add(node);
                }
            }
            Frustum offsetFrustum = offsetFrustum(camera.cullFrustum);
            Consumer<SectionRenderDispatcher.RenderSection> onSectionAdded = section -> {
                if (offsetFrustum.isVisible(section.getBoundingBox())) {
                    this.needsFrustumUpdate.set(true);
                }
            };
            runUpdates(state.storage, camera.pos, queue, camera.smartCull, onSectionAdded, this.emptySections, this.loadedChunks);
        }
    }

    private void initializeQueueForFullUpdate(final BlockPos cameraPosition, final Queue<Node> queue) {
        long cameraSectionNode = SectionPos.asLong(cameraPosition);
        int cameraSectionY = SectionPos.y(cameraSectionNode);
        SectionRenderDispatcher.RenderSection cameraSection = this.viewArea.getRenderSection(cameraSectionNode);
        if (cameraSection == null) {
            boolean isBelowTheWorld = cameraSectionY < this.viewArea.minSectionY();
            int sectionY = isBelowTheWorld ? this.viewArea.minSectionY() : this.viewArea.maxSectionY();
            int viewDistance = this.viewArea.getViewDistance();
            List<Node> toAdd = new ArrayList<>();
            int cameraSectionX = SectionPos.x(cameraSectionNode);
            int cameraSectionZ = SectionPos.z(cameraSectionNode);
            for (int sectionX = -viewDistance; sectionX <= viewDistance; sectionX++) {
                for (int sectionZ = -viewDistance; sectionZ <= viewDistance; sectionZ++) {
                    SectionRenderDispatcher.RenderSection renderSectionAt = this.viewArea.getRenderSection(SectionPos.asLong(sectionX + cameraSectionX, sectionY, sectionZ + cameraSectionZ));
                    if (renderSectionAt != null && isInViewDistance(cameraSectionNode, renderSectionAt.getSectionNode())) {
                        Direction sourceDirection = isBelowTheWorld ? Direction.UP : Direction.DOWN;
                        Node node = new Node(renderSectionAt, sourceDirection, 0);
                        node.setDirections(node.directions, sourceDirection);
                        if (sectionX > 0) {
                            node.setDirections(node.directions, Direction.EAST);
                        } else if (sectionX < 0) {
                            node.setDirections(node.directions, Direction.WEST);
                        }
                        if (sectionZ > 0) {
                            node.setDirections(node.directions, Direction.SOUTH);
                        } else if (sectionZ < 0) {
                            node.setDirections(node.directions, Direction.NORTH);
                        }
                        toAdd.add(node);
                    }
                }
            }
            toAdd.sort(Comparator.comparingDouble(c -> {
                return cameraPosition.distSqr(SectionPos.of(c.section.getSectionNode()).center());
            }));
            queue.addAll(toAdd);
            return;
        }
        queue.add(new Node(cameraSection, null, 0));
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x02b2  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void runUpdates(final net.minecraft.client.renderer.SectionOcclusionGraph.GraphStorage r10, final net.minecraft.world.phys.Vec3 r11, final java.util.Queue<net.minecraft.client.renderer.SectionOcclusionGraph.Node> r12, final boolean r13, final java.util.function.Consumer<net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection> r14, final it.unimi.dsi.fastutil.longs.LongOpenHashSet r15, final it.unimi.dsi.fastutil.longs.LongOpenHashSet r16) {
        /*
            Method dump skipped, instructions count: 884
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.SectionOcclusionGraph.runUpdates(net.minecraft.client.renderer.SectionOcclusionGraph$GraphStorage, net.minecraft.world.phys.Vec3, java.util.Queue, boolean, java.util.function.Consumer, it.unimi.dsi.fastutil.longs.LongOpenHashSet, it.unimi.dsi.fastutil.longs.LongOpenHashSet):void");
    }

    private static Frustum offsetFrustum(final Frustum frustum) {
        return new Frustum(frustum).offsetToFullyIncludeCameraCube(8);
    }

    private boolean isInViewDistance(final long cameraSectionNode, final long sectionNode) {
        return ChunkTrackingView.isInViewDistance(SectionPos.x(cameraSectionNode), SectionPos.z(cameraSectionNode), this.viewArea.getViewDistance(), SectionPos.x(sectionNode), SectionPos.z(sectionNode));
    }

    private SectionRenderDispatcher.RenderSection getRelativeFrom(final long cameraSectionNode, final SectionRenderDispatcher.RenderSection renderSection, final Direction direction) {
        long relative = renderSection.getNeighborSectionNode(direction);
        if (!isInViewDistance(cameraSectionNode, relative) || Mth.abs(SectionPos.y(cameraSectionNode) - SectionPos.y(relative)) > this.viewArea.getViewDistance()) {
            return null;
        }
        return this.viewArea.getRenderSection(relative);
    }

    @VisibleForDebug
    public Node getNode(final SectionRenderDispatcher.RenderSection section) {
        return this.currentGraph.get().storage.sectionToNodeMap.get(section);
    }

    public void updateEmptySections(final LongOpenHashSet added, final LongOpenHashSet removed) {
        SectionRenderDispatcher.RenderSection section;
        this.emptySections.addAll(added);
        LongIterator iter = removed.longIterator();
        while (iter.hasNext()) {
            long sectionNode = iter.nextLong();
            if (this.emptySections.remove(sectionNode) && (section = this.viewArea.getRenderSection(sectionNode)) != null) {
                schedulePropagationFrom(section);
            }
        }
    }

    public void updateLoadedChunks(final LongOpenHashSet added, final LongOpenHashSet removed) {
        this.loadedChunks.addAll(added);
        this.loadedChunks.removeAll(removed);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/SectionOcclusionGraph$GraphState.class */
    public static final class GraphState extends Record {
        private final GraphStorage storage;
        private final BlockingQueue<SectionRenderDispatcher.RenderSection> sectionsToPropagateFrom;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.SectionOcclusionGraph.GraphState.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.SectionOcclusionGraph.GraphState.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.SectionOcclusionGraph.GraphState.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.SectionOcclusionGraph.GraphState.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.SectionOcclusionGraph.GraphState.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.SectionOcclusionGraph.GraphState.equals(java.lang.Object):boolean");
        }

        private GraphState(GraphStorage storage, BlockingQueue<SectionRenderDispatcher.RenderSection> sectionsToPropagateFrom) {
            this.storage = storage;
            this.sectionsToPropagateFrom = sectionsToPropagateFrom;
        }

        public GraphStorage storage() {
            return this.storage;
        }

        public BlockingQueue<SectionRenderDispatcher.RenderSection> sectionsToPropagateFrom() {
            return this.sectionsToPropagateFrom;
        }

        private GraphState(final ViewArea viewArea) {
            this(new GraphStorage(viewArea), new LinkedBlockingQueue());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/SectionOcclusionGraph$GraphStorage.class */
    public static class GraphStorage {
        public final SectionToNodeMap sectionToNodeMap;
        public final Octree sectionTree;
        public final Long2ObjectMap<LongList> sectionsWaitingForChunkLoads = new Long2ObjectOpenHashMap();

        public GraphStorage(final ViewArea viewArea) {
            this.sectionToNodeMap = new SectionToNodeMap(viewArea.size());
            this.sectionTree = new Octree(viewArea.getCameraSectionPos(), viewArea.getViewDistance(), viewArea.sectionCount(), viewArea.minY());
        }
    }

    public Octree getOctree() {
        return this.currentGraph.get().storage.sectionTree;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/SectionOcclusionGraph$SectionToNodeMap.class */
    public static class SectionToNodeMap {
        private final Node[] nodes;

        private SectionToNodeMap(final int sectionCount) {
            this.nodes = new Node[sectionCount];
        }

        public void put(final SectionRenderDispatcher.RenderSection renderSection, final Node node) {
            this.nodes[renderSection.index] = node;
        }

        public Node get(final SectionRenderDispatcher.RenderSection renderSection) {
            int index = renderSection.index;
            if (index < 0 || index >= this.nodes.length) {
                return null;
            }
            return this.nodes[index];
        }
    }

    @VisibleForDebug
    /* loaded from: client (1).jar:net/minecraft/client/renderer/SectionOcclusionGraph$Node.class */
    public static class Node {
        @VisibleForDebug
        protected final SectionRenderDispatcher.RenderSection section;
        private byte sourceDirections;
        private byte directions;
        @VisibleForDebug
        public final int step;

        private Node(final SectionRenderDispatcher.RenderSection section, final Direction sourceDirection, final int step) {
            this.section = section;
            if (sourceDirection != null) {
                addSourceDirection(sourceDirection);
            }
            this.step = step;
        }

        private void setDirections(final byte oldDirections, final Direction direction) {
            this.directions = (byte) (this.directions | oldDirections | (1 << direction.ordinal()));
        }

        private boolean hasDirection(final Direction direction) {
            return (this.directions & (1 << direction.ordinal())) > 0;
        }

        private void addSourceDirection(final Direction direction) {
            this.sourceDirections = (byte) (this.sourceDirections | this.sourceDirections | (1 << direction.ordinal()));
        }

        @VisibleForDebug
        public boolean hasSourceDirection(final int directionOrdinal) {
            return (this.sourceDirections & (1 << directionOrdinal)) > 0;
        }

        private boolean hasSourceDirections() {
            return this.sourceDirections != 0;
        }

        public int hashCode() {
            return Long.hashCode(this.section.getSectionNode());
        }

        public boolean equals(final Object obj) {
            if (obj instanceof Node) {
                Node other = (Node) obj;
                return this.section.getSectionNode() == other.section.getSectionNode();
            }
            return false;
        }
    }
}
