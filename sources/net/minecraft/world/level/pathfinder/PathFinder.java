package net.minecraft.world.level.pathfinder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/PathFinder.class */
public class PathFinder {
    private static final float FUDGING = 1.5f;
    private int maxVisitedNodes;
    private final NodeEvaluator nodeEvaluator;
    private final Node[] neighbors = new Node[32];
    private final BinaryHeap openSet = new BinaryHeap();
    private BooleanSupplier captureDebug = () -> {
        return false;
    };

    public PathFinder(final NodeEvaluator nodeEvaluator, final int maxVisitedNodes) {
        this.nodeEvaluator = nodeEvaluator;
        this.maxVisitedNodes = maxVisitedNodes;
    }

    public void setCaptureDebug(final BooleanSupplier captureDebug) {
        this.captureDebug = captureDebug;
    }

    public void setMaxVisitedNodes(final int maxVisitedNodes) {
        this.maxVisitedNodes = maxVisitedNodes;
    }

    public Path findPath(final PathNavigationRegion level, final Mob entity, final Set<BlockPos> targets, final float maxPathLength, final int reachRange, final float maxVisitedNodesMultiplier) {
        this.openSet.clear();
        this.nodeEvaluator.prepare(level, entity);
        Node from = this.nodeEvaluator.getStart();
        if (from == null) {
            return null;
        }
        Map<Target, BlockPos> tos = (Map) targets.stream().collect(Collectors.toMap(pos -> {
            return this.nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ());
        }, Function.identity()));
        Path path = findPath(from, tos, maxPathLength, reachRange, maxVisitedNodesMultiplier);
        this.nodeEvaluator.done();
        return path;
    }

    private Path findPath(final Node from, final Map<Target, BlockPos> targetMap, final float maxPathLength, final int reachRange, final float maxVisitedNodesMultiplier) {
        Optional min;
        ProfilerFiller profiler = Profiler.get();
        profiler.push("find_path");
        profiler.markForCharting(MetricCategory.PATH_FINDING);
        Set<Target> targets = targetMap.keySet();
        from.g = 0.0f;
        from.h = getBestH(from, targets);
        from.f = from.h;
        this.openSet.clear();
        this.openSet.insert(from);
        boolean captureDebug = this.captureDebug.getAsBoolean();
        Set<Node> closedSet = captureDebug ? new HashSet<>() : Set.of();
        int count = 0;
        Set<Target> reachedTargets = new HashSet<>(targets.size());
        int maxVisitedNodesAdjusted = (int) (this.maxVisitedNodes * maxVisitedNodesMultiplier);
        while (!this.openSet.isEmpty()) {
            count++;
            if (count >= maxVisitedNodesAdjusted) {
                break;
            }
            Node current = this.openSet.pop();
            current.closed = true;
            for (Target target : targets) {
                if (current.distanceManhattan(target) <= reachRange) {
                    target.setReached();
                    reachedTargets.add(target);
                }
            }
            if (!reachedTargets.isEmpty()) {
                break;
            }
            if (captureDebug) {
                closedSet.add(current);
            }
            if (current.distanceTo(from) < maxPathLength) {
                int neighborCount = this.nodeEvaluator.getNeighbors(this.neighbors, current);
                for (int i = 0; i < neighborCount; i++) {
                    Node neighbor = this.neighbors[i];
                    float distance = distance(current, neighbor);
                    neighbor.walkedDistance = current.walkedDistance + distance;
                    float tentativeGScore = current.g + distance + neighbor.costMalus;
                    if (neighbor.walkedDistance < maxPathLength && (!neighbor.inOpenSet() || tentativeGScore < neighbor.g)) {
                        neighbor.cameFrom = current;
                        neighbor.g = tentativeGScore;
                        neighbor.h = getBestH(neighbor, targets) * 1.5f;
                        if (neighbor.inOpenSet()) {
                            this.openSet.changeCost(neighbor, neighbor.g + neighbor.h);
                        } else {
                            neighbor.f = neighbor.g + neighbor.h;
                            this.openSet.insert(neighbor);
                        }
                    }
                }
            }
        }
        if (!reachedTargets.isEmpty()) {
            min = reachedTargets.stream().map(target2 -> {
                return reconstructPath(target2.getBestNode(), (BlockPos) targetMap.get(target2), true);
            }).min(Comparator.comparingInt((v0) -> {
                return v0.getNodeCount();
            }));
        } else {
            min = targets.stream().map(target3 -> {
                return reconstructPath(target3.getBestNode(), (BlockPos) targetMap.get(target3), false);
            }).min(Comparator.comparingDouble((v0) -> {
                return v0.getDistToTarget();
            }).thenComparingInt((v0) -> {
                return v0.getNodeCount();
            }));
        }
        Optional optional = min;
        profiler.pop();
        if (optional.isEmpty()) {
            return null;
        }
        Path path = (Path) optional.get();
        if (captureDebug) {
            path.setDebug(List.of((Object[]) this.openSet.getHeap()), List.copyOf(closedSet), targets);
        }
        return path;
    }

    protected float distance(final Node from, final Node to) {
        return from.distanceTo(to);
    }

    private float getBestH(final Node from, final Set<Target> targets) {
        float bestH = Float.MAX_VALUE;
        for (Target target : targets) {
            float h = from.distanceTo(target);
            target.updateBest(h, from);
            bestH = Math.min(h, bestH);
        }
        return bestH;
    }

    private Path reconstructPath(final Node closest, final BlockPos target, final boolean reached) {
        List<Node> nodes = new ArrayList<>();
        Node node = closest;
        nodes.add(0, node);
        while (node.cameFrom != null) {
            node = node.cameFrom;
            nodes.add(0, node);
        }
        return new Path(nodes, target, reached);
    }
}
