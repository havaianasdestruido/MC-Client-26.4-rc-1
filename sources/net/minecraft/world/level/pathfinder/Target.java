package net.minecraft.world.level.pathfinder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/Target.class */
public class Target extends Node {
    public static final StreamCodec<ByteBuf, Target> DEBUG_STREAM_CODEC = createDebugStreamCodec((v1, v2, v3) -> {
        return new Target(v1, v2, v3);
    });
    private float bestHeuristic;
    private Node bestNode;
    private boolean reached;

    public Target(final Node node) {
        super(node.x, node.y, node.z);
        this.bestHeuristic = Float.MAX_VALUE;
    }

    public Target(final int x, final int y, final int z) {
        super(x, y, z);
        this.bestHeuristic = Float.MAX_VALUE;
    }

    public void updateBest(final float heuristic, final Node node) {
        if (heuristic < this.bestHeuristic) {
            this.bestHeuristic = heuristic;
            this.bestNode = node;
        }
    }

    public Node getBestNode() {
        return this.bestNode;
    }

    public void setReached() {
        this.reached = true;
    }

    public boolean isReached() {
        return this.reached;
    }
}
