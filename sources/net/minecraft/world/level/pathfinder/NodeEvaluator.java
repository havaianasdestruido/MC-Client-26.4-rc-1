package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/NodeEvaluator.class */
public abstract class NodeEvaluator {
    protected PathfindingContext currentContext;
    protected Mob mob;
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;
    protected boolean canOpenDoors;
    protected boolean canFloat;
    protected boolean canWalkOverFences;
    protected final Int2ObjectMap<Node> nodes = new Int2ObjectOpenHashMap();
    protected boolean canPassDoors = true;

    public abstract Node getStart();

    public abstract Target getTarget(double x, double y, double z);

    public abstract int getNeighbors(Node[] neighbors, Node pos);

    public abstract PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob);

    public abstract PathType getPathType(PathfindingContext context, int x, int y, int z);

    public void prepare(final PathNavigationRegion level, final Mob entity) {
        this.currentContext = new PathfindingContext(level, entity);
        this.mob = entity;
        this.nodes.clear();
        this.entityWidth = Mth.floor(entity.getBbWidth() + 1.0f);
        this.entityHeight = Mth.floor(entity.getBbHeight() + 1.0f);
        this.entityDepth = Mth.floor(entity.getBbWidth() + 1.0f);
    }

    public void done() {
        this.currentContext = null;
        this.mob = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Node getNode(final BlockPos pos) {
        return getNode(pos.getX(), pos.getY(), pos.getZ());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Node getNode(final int x, final int y, final int z) {
        return (Node) this.nodes.computeIfAbsent(Node.createHash(x, y, z), k -> {
            return new Node(x, y, z);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Target getTargetNodeAt(final double x, final double y, final double z) {
        return new Target(getNode(Mth.floor(x), Mth.floor(y), Mth.floor(z)));
    }

    public PathType getPathType(final Mob mob, final BlockPos pos) {
        return getPathType(new PathfindingContext(mob.level(), mob), pos.getX(), pos.getY(), pos.getZ());
    }

    public void setCanPassDoors(final boolean canPassDoors) {
        this.canPassDoors = canPassDoors;
    }

    public void setCanOpenDoors(final boolean canOpenDoors) {
        this.canOpenDoors = canOpenDoors;
    }

    public void setCanFloat(final boolean canFloat) {
        this.canFloat = canFloat;
    }

    public void setCanWalkOverFences(final boolean canWalkOverFences) {
        this.canWalkOverFences = canWalkOverFences;
    }

    public boolean canPassDoors() {
        return this.canPassDoors;
    }

    public boolean canOpenDoors() {
        return this.canOpenDoors;
    }

    public boolean canFloat() {
        return this.canFloat;
    }

    public boolean canWalkOverFences() {
        return this.canWalkOverFences;
    }

    public static boolean isBurningBlock(final BlockState blockState) {
        return blockState.is((TagKey) BlockTags.FIRE) || blockState.is((BlockState) Blocks.LAVA) || blockState.is((BlockState) Blocks.MAGMA_BLOCK) || CampfireBlock.isLitCampfire(blockState) || blockState.is((BlockState) Blocks.LAVA_CAULDRON);
    }
}
