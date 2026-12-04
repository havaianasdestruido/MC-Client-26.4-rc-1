package net.minecraft.client.renderer;

import java.util.Objects;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/client/renderer/Octree.class */
public class Octree {
    private final Branch root;
    private final BlockPos cameraSectionCenter;

    /* loaded from: client (1).jar:net/minecraft/client/renderer/Octree$Node.class */
    public interface Node {
        void visitNodes(OctreeVisitor visitor, boolean skipFrustumCheck, Frustum frustum, int depth, final int closeDistance, boolean isClose);

        SectionRenderDispatcher.RenderSection getSection();

        AABB getAABB();
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/Octree$OctreeVisitor.class */
    public interface OctreeVisitor {
        void visit(final Node node, final boolean fullyVisible, int depth, boolean isClose);
    }

    public Octree(final SectionPos cameraSection, final int renderDistance, final int sectionsPerChunk, final int minBlockY) {
        int visibleAreaDiameterInSections = (renderDistance * 2) + 1;
        int boundingBoxSizeInSections = Mth.smallestEncompassingPowerOfTwo(visibleAreaDiameterInSections);
        int distanceToBBEdgeInBlocks = renderDistance * 16;
        BlockPos cameraSectionOrigin = cameraSection.origin();
        this.cameraSectionCenter = cameraSection.center();
        int minX = cameraSectionOrigin.getX() - distanceToBBEdgeInBlocks;
        int maxX = (minX + (boundingBoxSizeInSections * 16)) - 1;
        int minY = boundingBoxSizeInSections >= sectionsPerChunk ? minBlockY : cameraSectionOrigin.getY() - distanceToBBEdgeInBlocks;
        int maxY = (minY + (boundingBoxSizeInSections * 16)) - 1;
        int minZ = cameraSectionOrigin.getZ() - distanceToBBEdgeInBlocks;
        int maxZ = (minZ + (boundingBoxSizeInSections * 16)) - 1;
        this.root = new Branch(this, new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ));
    }

    public boolean add(final SectionRenderDispatcher.RenderSection section) {
        return this.root.add(section);
    }

    public void visitNodes(final OctreeVisitor visitor, final Frustum frustum, final int closeDistance) {
        this.root.visitNodes(visitor, false, frustum, 0, closeDistance, true);
    }

    private boolean isClose(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ, final int closeDistance) {
        int cameraX = this.cameraSectionCenter.getX();
        int cameraY = this.cameraSectionCenter.getY();
        int cameraZ = this.cameraSectionCenter.getZ();
        return ((double) cameraX) > minX - ((double) closeDistance) && ((double) cameraX) < maxX + ((double) closeDistance) && ((double) cameraY) > minY - ((double) closeDistance) && ((double) cameraY) < maxY + ((double) closeDistance) && ((double) cameraZ) > minZ - ((double) closeDistance) && ((double) cameraZ) < maxZ + ((double) closeDistance);
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/Octree$Branch.class */
    private class Branch implements Node {
        private final Node[] nodes;
        private final BoundingBox boundingBox;
        private final int bbCenterX;
        private final int bbCenterY;
        private final int bbCenterZ;
        private final AxisSorting sorting;
        private final boolean cameraXDiffNegative;
        private final boolean cameraYDiffNegative;
        private final boolean cameraZDiffNegative;
        final /* synthetic */ Octree this$0;

        public Branch(final Octree this$0, final BoundingBox boundingBox) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.nodes = new Node[8];
            this.boundingBox = boundingBox;
            this.bbCenterX = this.boundingBox.minX() + (this.boundingBox.getXSpan() / 2);
            this.bbCenterY = this.boundingBox.minY() + (this.boundingBox.getYSpan() / 2);
            this.bbCenterZ = this.boundingBox.minZ() + (this.boundingBox.getZSpan() / 2);
            int cameraXDiff = this$0.cameraSectionCenter.getX() - this.bbCenterX;
            int cameraYDiff = this$0.cameraSectionCenter.getY() - this.bbCenterY;
            int cameraZDiff = this$0.cameraSectionCenter.getZ() - this.bbCenterZ;
            this.sorting = AxisSorting.getAxisSorting(Math.abs(cameraXDiff), Math.abs(cameraYDiff), Math.abs(cameraZDiff));
            this.cameraXDiffNegative = cameraXDiff < 0;
            this.cameraYDiffNegative = cameraYDiff < 0;
            this.cameraZDiffNegative = cameraZDiff < 0;
        }

        public boolean add(final SectionRenderDispatcher.RenderSection section) {
            long sectionNode = section.getSectionNode();
            boolean sectionXDiffNegative = SectionPos.sectionToBlockCoord(SectionPos.x(sectionNode)) - this.bbCenterX < 0;
            boolean sectionYDiffNegative = SectionPos.sectionToBlockCoord(SectionPos.y(sectionNode)) - this.bbCenterY < 0;
            boolean sectionZDiffNegative = SectionPos.sectionToBlockCoord(SectionPos.z(sectionNode)) - this.bbCenterZ < 0;
            boolean xDiffsOppositeSides = sectionXDiffNegative != this.cameraXDiffNegative;
            boolean yDiffsOppositeSides = sectionYDiffNegative != this.cameraYDiffNegative;
            boolean zDiffsOppositeSides = sectionZDiffNegative != this.cameraZDiffNegative;
            int nodeIndex = getNodeIndex(this.sorting, xDiffsOppositeSides, yDiffsOppositeSides, zDiffsOppositeSides);
            if (areChildrenLeaves()) {
                boolean alreadyExisted = this.nodes[nodeIndex] != null;
                this.nodes[nodeIndex] = new Leaf(this.this$0, section);
                return !alreadyExisted;
            } else if (this.nodes[nodeIndex] != null) {
                return ((Branch) this.nodes[nodeIndex]).add(section);
            } else {
                BoundingBox childBoundingBox = createChildBoundingBox(sectionXDiffNegative, sectionYDiffNegative, sectionZDiffNegative);
                Branch branch = new Branch(this.this$0, childBoundingBox);
                this.nodes[nodeIndex] = branch;
                return branch.add(section);
            }
        }

        private static int getNodeIndex(final AxisSorting sorting, final boolean xDiffsOppositeSides, final boolean yDiffsOppositeSides, final boolean zDiffsOppositeSides) {
            int index = 0;
            if (xDiffsOppositeSides) {
                index = 0 + sorting.xShift;
            }
            if (yDiffsOppositeSides) {
                index += sorting.yShift;
            }
            if (zDiffsOppositeSides) {
                index += sorting.zShift;
            }
            return index;
        }

        private boolean areChildrenLeaves() {
            return this.boundingBox.getXSpan() == 32;
        }

        private BoundingBox createChildBoundingBox(final boolean sectionXDiffNegative, final boolean sectionYDiffNegative, final boolean sectionZDiffNegative) {
            int minX;
            int maxX;
            int minY;
            int maxY;
            int minZ;
            int maxZ;
            if (sectionXDiffNegative) {
                minX = this.boundingBox.minX();
                maxX = this.bbCenterX - 1;
            } else {
                minX = this.bbCenterX;
                maxX = this.boundingBox.maxX();
            }
            if (sectionYDiffNegative) {
                minY = this.boundingBox.minY();
                maxY = this.bbCenterY - 1;
            } else {
                minY = this.bbCenterY;
                maxY = this.boundingBox.maxY();
            }
            if (sectionZDiffNegative) {
                minZ = this.boundingBox.minZ();
                maxZ = this.bbCenterZ - 1;
            } else {
                minZ = this.bbCenterZ;
                maxZ = this.boundingBox.maxZ();
            }
            return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        }

        @Override // net.minecraft.client.renderer.Octree.Node
        public void visitNodes(final OctreeVisitor visitor, boolean skipFrustumCheck, final Frustum frustum, final int depth, final int closeDistance, boolean isClose) {
            Node[] nodeArr;
            boolean isVisible = skipFrustumCheck;
            if (!skipFrustumCheck) {
                int checkResult = frustum.cubeInFrustum(this.boundingBox);
                skipFrustumCheck = checkResult == -2;
                isVisible = checkResult == -2 || checkResult == -1;
            }
            if (isVisible) {
                boolean isClose2 = isClose && this.this$0.isClose((double) this.boundingBox.minX(), (double) this.boundingBox.minY(), (double) this.boundingBox.minZ(), (double) this.boundingBox.maxX(), (double) this.boundingBox.maxY(), (double) this.boundingBox.maxZ(), closeDistance);
                visitor.visit(this, skipFrustumCheck, depth, isClose2);
                for (Node node : this.nodes) {
                    if (node != null) {
                        node.visitNodes(visitor, skipFrustumCheck, frustum, depth + 1, closeDistance, isClose2);
                    }
                }
            }
        }

        @Override // net.minecraft.client.renderer.Octree.Node
        public SectionRenderDispatcher.RenderSection getSection() {
            return null;
        }

        @Override // net.minecraft.client.renderer.Octree.Node
        public AABB getAABB() {
            return new AABB(this.boundingBox.minX(), this.boundingBox.minY(), this.boundingBox.minZ(), this.boundingBox.maxX() + 1, this.boundingBox.maxY() + 1, this.boundingBox.maxZ() + 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/Octree$Leaf.class */
    public final class Leaf implements Node {
        private final SectionRenderDispatcher.RenderSection section;
        final /* synthetic */ Octree this$0;

        private Leaf(final Octree this$0, final SectionRenderDispatcher.RenderSection section) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.section = section;
        }

        @Override // net.minecraft.client.renderer.Octree.Node
        public void visitNodes(final OctreeVisitor visitor, final boolean skipFrustumCheck, final Frustum frustum, final int depth, final int closeDistance, boolean isClose) {
            AABB boundingBox = this.section.getBoundingBox();
            if (skipFrustumCheck || frustum.isVisible(getSection().getBoundingBox())) {
                boolean isClose2 = isClose && this.this$0.isClose(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ, closeDistance);
                visitor.visit(this, skipFrustumCheck, depth, isClose2);
            }
        }

        @Override // net.minecraft.client.renderer.Octree.Node
        public SectionRenderDispatcher.RenderSection getSection() {
            return this.section;
        }

        @Override // net.minecraft.client.renderer.Octree.Node
        public AABB getAABB() {
            return this.section.getBoundingBox();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/Octree$AxisSorting.class */
    public enum AxisSorting {
        XYZ(4, 2, 1),
        XZY(4, 1, 2),
        YXZ(2, 4, 1),
        YZX(1, 4, 2),
        ZXY(2, 1, 4),
        ZYX(1, 2, 4);
        
        private final int xShift;
        private final int yShift;
        private final int zShift;

        AxisSorting(final int xShift, final int yShift, final int zShift) {
            this.xShift = xShift;
            this.yShift = yShift;
            this.zShift = zShift;
        }

        public static AxisSorting getAxisSorting(final int absXDiff, final int absYDiff, final int absZDiff) {
            if (absXDiff > absYDiff && absXDiff > absZDiff) {
                if (absYDiff > absZDiff) {
                    return XYZ;
                }
                return XZY;
            } else if (absYDiff > absXDiff && absYDiff > absZDiff) {
                if (absXDiff > absZDiff) {
                    return YXZ;
                }
                return YZX;
            } else if (absXDiff > absYDiff) {
                return ZXY;
            } else {
                return ZYX;
            }
        }
    }
}
