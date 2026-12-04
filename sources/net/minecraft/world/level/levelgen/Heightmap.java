package net.minecraft.world.level.levelgen;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Heightmap.class */
public class Heightmap {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Predicate<BlockState> NOT_AIR = input -> {
        return !input.isAir();
    };
    private static final Predicate<BlockState> MATERIAL_MOTION_BLOCKING = state -> {
        return state.is((TagKey) BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP);
    };
    private final BitStorage data;
    private final Predicate<BlockState> isOpaque;
    private final ChunkAccess chunk;

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Heightmap$Usage.class */
    public enum Usage {
        WORLDGEN,
        LIVE_WORLD,
        CLIENT
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Heightmap$Types.class */
    public enum Types implements StringRepresentable {
        WORLD_SURFACE_WG(0, "WORLD_SURFACE_WG", Usage.WORLDGEN, Heightmap.NOT_AIR),
        WORLD_SURFACE(1, "WORLD_SURFACE", Usage.CLIENT, Heightmap.NOT_AIR),
        OCEAN_FLOOR_WG(2, "OCEAN_FLOOR_WG", Usage.WORLDGEN, Heightmap.MATERIAL_MOTION_BLOCKING),
        OCEAN_FLOOR(3, "OCEAN_FLOOR", Usage.LIVE_WORLD, Heightmap.MATERIAL_MOTION_BLOCKING),
        MOTION_BLOCKING(4, "MOTION_BLOCKING", Usage.CLIENT, input -> {
            return input.is((TagKey) BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP) || !input.getFluidState().isEmpty();
        }),
        MOTION_BLOCKING_NO_LEAVES(5, "MOTION_BLOCKING_NO_LEAVES", Usage.CLIENT, input2 -> {
            return input2.is((TagKey) BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP_NO_LEAVES) || !input2.getFluidState().isEmpty();
        });
        
        public static final Codec<Types> CODEC = StringRepresentable.fromEnum(Types::values);
        public static final StreamCodec<ByteBuf, Types> STREAM_CODEC = ByteBufCodecs.enumCodec(Types.class, t -> {
            return t.id;
        });
        private final int id;
        private final String serializationKey;
        private final Usage usage;
        private final Predicate<BlockState> isOpaque;

        Types(final int id, final String serializationKey, final Usage usage, final Predicate isOpaque) {
            this.id = id;
            this.serializationKey = serializationKey;
            this.usage = usage;
            this.isOpaque = isOpaque;
        }

        public String getSerializationKey() {
            return this.serializationKey;
        }

        public boolean sendToClient() {
            return this.usage == Usage.CLIENT;
        }

        public boolean keepAfterWorldgen() {
            return this.usage != Usage.WORLDGEN;
        }

        public Predicate<BlockState> isOpaque() {
            return this.isOpaque;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.serializationKey;
        }
    }

    public Heightmap(final ChunkAccess chunk, final Types heightmapType) {
        this.isOpaque = heightmapType.isOpaque();
        this.chunk = chunk;
        int heightBits = Mth.ceillog2(chunk.getHeight() + 1);
        this.data = new SimpleBitStorage(heightBits, 256);
    }

    public static void copyHeightmap(final ChunkAccess chunk, final Types fromType, final Types toType) {
        Heightmap from = chunk.getOrCreateHeightmapUnprimed(fromType);
        chunk.setHeightmap(toType, from.getRawData());
    }

    public static void primeHeightmaps(final ChunkAccess chunk, final Set<Types> types) {
        if (types.isEmpty()) {
            return;
        }
        int size = types.size();
        ObjectArrayList objectArrayList = new ObjectArrayList(size);
        for (Types type : types) {
            objectArrayList.add(chunk.getOrCreateHeightmapUnprimed(type));
        }
        ObjectArrayList objectArrayList2 = new ObjectArrayList(size);
        int highestSectionPosition = chunk.getHighestSectionPosition() + 16;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                objectArrayList2.clear();
                objectArrayList2.addAll(objectArrayList);
                for (int y = highestSectionPosition - 1; y >= chunk.getMinY(); y--) {
                    pos.set(x, y, z);
                    BlockState state = chunk.getBlockState(pos);
                    if (!state.is((BlockState) Blocks.AIR)) {
                        int i = 0;
                        while (i < objectArrayList2.size()) {
                            Heightmap heightmap = (Heightmap) objectArrayList2.get(i);
                            if (heightmap.isOpaque.test(state)) {
                                heightmap.setHeight(x, z, y + 1);
                                objectArrayList2.remove(i);
                                i--;
                            }
                            i++;
                        }
                        if (objectArrayList2.isEmpty()) {
                            break;
                        }
                    }
                }
            }
        }
    }

    public boolean update(final int localX, final int localY, final int localZ, final BlockState state) {
        int firstAvailable = getFirstAvailable(localX, localZ);
        if (localY <= firstAvailable - 2) {
            return false;
        }
        if (this.isOpaque.test(state)) {
            if (localY >= firstAvailable) {
                setHeight(localX, localZ, localY + 1);
                return true;
            }
            return false;
        } else if (firstAvailable - 1 == localY) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int y = localY - 1; y >= this.chunk.getMinY(); y--) {
                pos.set(localX, y, localZ);
                if (this.isOpaque.test(this.chunk.getBlockState(pos))) {
                    setHeight(localX, localZ, y + 1);
                    return true;
                }
            }
            setHeight(localX, localZ, this.chunk.getMinY());
            return true;
        } else {
            return false;
        }
    }

    public int getFirstAvailable(final int x, final int z) {
        return getFirstAvailable(getIndex(x, z));
    }

    public int getHighestTaken(final int x, final int z) {
        return getFirstAvailable(getIndex(x, z)) - 1;
    }

    private int getFirstAvailable(final int index) {
        return this.data.get(index) + this.chunk.getMinY();
    }

    private void setHeight(final int x, final int z, final int height) {
        this.data.set(getIndex(x, z), height - this.chunk.getMinY());
    }

    public void setRawData(final ChunkAccess chunk, final Types type, final long[] data) {
        long[] rawData = this.data.getRaw();
        if (rawData.length == data.length) {
            System.arraycopy(data, 0, rawData, 0, data.length);
            return;
        }
        LOGGER.warn("Ignoring heightmap data for chunk {}, size does not match; expected: {}, got: {}", new Object[]{chunk.getPos(), Integer.valueOf(rawData.length), Integer.valueOf(data.length)});
        primeHeightmaps(chunk, EnumSet.of(type));
    }

    public long[] getRawData() {
        return this.data.getRaw();
    }

    private static int getIndex(final int x, final int z) {
        return x + (z * 16);
    }
}
