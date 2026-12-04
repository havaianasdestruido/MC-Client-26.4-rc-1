package net.minecraft.world.level.pathfinder;

import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/PathType.class */
public enum PathType {
    BLOCKED(0, -1.0f),
    OPEN(1, 0.0f, BlockTags.PATHFINDING_OPEN),
    WALKABLE(2, 0.0f),
    WALKABLE_DOOR(3, 0.0f),
    DROP_DOWN(4, 0.0f, BlockTags.PATHFINDING_DROP_DOWN),
    POWDER_SNOW(5, -1.0f, BlockTags.PATHFINDING_POWDER_SNOW),
    ON_TOP_OF_POWDER_SNOW(6, 0.0f),
    FENCE(7, -1.0f),
    LAVA(8, -1.0f),
    WATER(9, 8.0f),
    WATER_BORDER(10, 8.0f),
    RAIL(11, 0.0f, BlockTags.PATHFINDING_RAILS),
    UNPASSABLE_RAIL(12, -1.0f),
    FIRE_IN_NEIGHBOR(13, 8.0f),
    FIRE(14, 16.0f),
    DAMAGING_IN_NEIGHBOR(15, 8.0f),
    DAMAGING(16, -1.0f, BlockTags.PATHFINDING_DAMAGING),
    DOOR_OPEN(17, 0.0f),
    DOOR_WOOD_CLOSED(18, -1.0f),
    DOOR_IRON_CLOSED(19, -1.0f),
    BREACH(20, 4.0f),
    LEAVES(21, -1.0f, BlockTags.PATHFINDING_LEAVES),
    STICKY(22, 8.0f, BlockTags.PATHFINDING_STICKY),
    AVOID_IN_AIR(23, 0.0f, BlockTags.PATHFINDING_AVOID_IN_AIR),
    DAMAGE_CAUTIOUS(24, 0.0f, BlockTags.PATHFINDING_DAMAGE_CAUTIOUS),
    ON_TOP_OF_DROP_DOWN(25, 0.0f),
    BIG_MOBS_CLOSE_TO_DANGER(26, 4.0f);
    
    public static final StreamCodec<ByteBuf, PathType> STREAM_CODEC = ByteBufCodecs.enumCodec(PathType.class, t -> {
        return t.id;
    });
    private final int id;
    private final float malus;
    private final Optional<TagKey<Block>> blockTag;

    PathType(final int id, final float defaultCost) {
        this(id, defaultCost, Optional.empty());
    }

    PathType(final int id, final float defaultCost, final TagKey blockTag) {
        this(id, defaultCost, Optional.of(blockTag));
    }

    PathType(final int id, final float defaultCost, final Optional blockTag) {
        this.id = id;
        this.malus = defaultCost;
        this.blockTag = blockTag;
    }

    public float getMalus() {
        return this.malus;
    }

    public boolean isForState(final BlockState blockState) {
        return this.blockTag.isPresent() && blockState.is((TagKey) this.blockTag.get());
    }
}
